package com.automation.api;

import com.automation.utils.ConfigReader;

/**
 * AuthManager builds Authorization header values.
 *
 * Token resolution delegates entirely to ConfigReader, which already applies
 * the full priority chain:
 *   -Dapi.auth.token=...  →  API_AUTH_TOKEN env var  →  config file  →  ""
 *
 * For CI/CD pipelines: export API_AUTH_TOKEN=<secret> — never commit real tokens.
 */
public class AuthManager {

    private AuthManager() {}

    /**
     * Returns the resolved Bearer token, or empty string if none is configured.
     * ConfigReader handles env var lookup automatically.
     */
    public static String getBearerToken() {
        return ConfigReader.get("api.auth.token", "");
    }

    /**
     * Returns "Bearer <token>" or null if no token is set.
     * Returning null means the Authorization header is simply omitted.
     */
    public static String bearerHeader() {
        String token = getBearerToken();
        return (token == null || token.isBlank()) ? null : "Bearer " + token;
    }

    /**
     * Builds a Basic auth header from username and password.
     * Supply credentials via env vars — never hardcode:
     *   API_USERNAME / API_PASSWORD
     */
    public static String basicHeader(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + java.util.Base64.getEncoder()
                .encodeToString(credentials.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /**
     * Convenience: builds Basic auth header from config keys.
     * Reads api.username and api.password (resolved via ConfigReader priority chain).
     */
    public static String basicHeaderFromConfig() {
        String user = ConfigReader.get("api.username", "");
        String pass = ConfigReader.get("api.password", "");
        if (user.isBlank() || pass.isBlank()) return null;
        return basicHeader(user, pass);
    }
}
