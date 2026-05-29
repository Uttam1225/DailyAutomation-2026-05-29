package com.automation.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ConfigReader resolves configuration values using the following priority chain:
 *
 *   1. JVM system property    -Dkey=value          (highest — CLI / IDE run configs)
 *   2. Environment variable   KEY_NAME              (derived: dots → underscores, uppercase)
 *   3. Properties file        config[-env].properties  (with ${VAR:fallback} placeholder support)
 *   4. Supplied default value                       (lowest)
 *
 * ── Environment selection ──────────────────────────────────────────────────────
 *   mvn test                  → src/test/resources/config.properties
 *   mvn test -Denv=dev        → src/test/resources/config-dev.properties
 *   mvn test -Denv=staging    → src/test/resources/config-staging.properties
 *
 * ── Placeholder syntax ─────────────────────────────────────────────────────────
 *   ${ENV_VAR}             resolved from environment; blank → falls through to default
 *   ${ENV_VAR:fallback}    resolved from environment; if absent, uses "fallback"
 *
 * ── Secret handling ────────────────────────────────────────────────────────────
 *   Sensitive values (tokens, passwords) must NEVER be hardcoded.
 *   Reference them in config files as ${API_AUTH_TOKEN} and supply
 *   the real value via an environment variable or CI/CD secret.
 */
public class ConfigReader {

    /** Matches ${VAR} and ${VAR:fallback} */
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$\\{([^}:]+)(?::([^}]*))?\\}");

    private static final String BASE_RESOURCES = "src/test/resources/";
    private static Properties cachedProps;

    private ConfigReader() {}

    // ─── Public API ───────────────────────────────────────────────────────────

    public static String get(String key) {
        return resolve(key, null);
    }

    public static String get(String key, String defaultValue) {
        return resolve(key, defaultValue);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key);
        return val != null ? Boolean.parseBoolean(val.trim()) : defaultValue;
    }

    public static int getInt(String key, int defaultValue) {
        String val = get(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Returns raw (unresolved) Properties — prefer {@link #get} for individual keys. */
    public static synchronized Properties getProperties() {
        if (cachedProps == null) {
            cachedProps = loadPropertiesFile();
        }
        return cachedProps;
    }

    /** Clears the cache — useful when switching environments within the same JVM. */
    public static synchronized void reload() {
        cachedProps = null;
    }

    // ─── Resolution chain ─────────────────────────────────────────────────────

    private static String resolve(String key, String defaultValue) {

        // 1. JVM system property (-Dkey=value overrides everything)
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) return sys.trim();

        // 2. Derived environment variable  (api.base.url → API_BASE_URL)
        String env = System.getenv(toEnvVarName(key));
        if (env != null && !env.isBlank()) return env.trim();

        // 3. Properties file with placeholder resolution
        String raw = getProperties().getProperty(key);
        if (raw != null) {
            String resolved = resolvePlaceholders(raw);
            if (!resolved.isBlank()) return resolved;
        }

        // 4. Supplied default
        return defaultValue;
    }

    // ─── Placeholder resolution ───────────────────────────────────────────────

    /**
     * Resolves ${VAR} and ${VAR:fallback} placeholders.
     * Lookup order inside a placeholder: env var → JVM system property → inline fallback → "".
     */
    private static String resolvePlaceholders(String value) {
        Matcher matcher = PLACEHOLDER.matcher(value);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String varName  = matcher.group(1).trim();
            String fallback = matcher.group(2); // null when no colon present

            String resolved = System.getenv(varName);
            if (resolved == null || resolved.isBlank()) {
                resolved = System.getProperty(varName);
            }
            if (resolved == null || resolved.isBlank()) {
                resolved = (fallback != null) ? fallback : "";
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(resolved.trim()));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    // ─── File loading ─────────────────────────────────────────────────────────

    private static Properties loadPropertiesFile() {
        String env = System.getProperty("env");
        String filename = (env != null && !env.isBlank())
                ? "config-" + env.trim() + ".properties"
                : "config.properties";

        String path = BASE_RESOURCES + filename;

        Properties props = new Properties();
        try (InputStream is = new FileInputStream(path)) {
            props.load(is);
            System.out.println("[ConfigReader] Loaded: " + path
                    + (env != null ? "  (env=" + env + ")" : ""));
        } catch (IOException e) {
            throw new RuntimeException("[ConfigReader] Cannot load: " + path
                    + "\n  → create the file or set -Denv to an existing profile", e);
        }
        return props;
    }

    // ─── Utilities ────────────────────────────────────────────────────────────

    /**
     * Derives the environment-variable name from a properties key.
     * Examples:  api.base.url → API_BASE_URL   |   headless → HEADLESS
     */
    private static String toEnvVarName(String key) {
        return key.toUpperCase()
                  .replace('.', '_')
                  .replace('-', '_');
    }
}

