package com.automation.api;

import com.automation.utils.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * BaseAPI centralises RestAssured configuration.
 *
 * Usage:
 *   given().spec(BaseAPI.getSpec()).when().get("/users")
 *
 * Token handling priority: env var API_AUTH_TOKEN → config.properties → (no auth header)
 */
public class BaseAPI {

    private static RequestSpecification defaultSpec;

    private BaseAPI() {}

    /**
     * Returns the shared RequestSpecification, building it lazily on first call.
     * Thread-safe for read-only usage; call {@link #reset()} between test classes
     * if you need a fresh spec (e.g., different auth).
     */
    public static synchronized RequestSpecification getSpec() {
        if (defaultSpec == null) {
            defaultSpec = buildSpec(AuthManager.bearerHeader());
        }
        return defaultSpec;
    }

    /**
     * Returns a one-off spec authenticated with the provided Bearer token.
     * Does NOT replace the shared default spec.
     */
    public static RequestSpecification withToken(String token) {
        return buildSpec("Bearer " + token);
    }

    /**
     * Returns a one-off spec authenticated with Basic credentials.
     * Does NOT replace the shared default spec.
     */
    public static RequestSpecification withBasicAuth(String username, String password) {
        return buildSpec(AuthManager.basicHeader(username, password));
    }

    /**
     * Returns a one-off spec with no Authorization header (for public endpoints).
     */
    public static RequestSpecification withNoAuth() {
        return buildSpec(null);
    }

    /** Clears the cached default spec — call in @BeforeClass if tests need isolation. */
    public static synchronized void reset() {
        defaultSpec = null;
    }

    // ─── Internal ─────────────────────────────────────────────────────────────

    private static RequestSpecification buildSpec(String authorizationHeader) {
        String baseUrl = ConfigReader.get("api.base.url", "https://jsonplaceholder.typicode.com");
        boolean logging = ConfigReader.getBoolean("api.logging.enabled", true);

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured()); // attaches req/resp to Allure report

        if (logging) {
            builder.addFilter(new RequestLoggingFilter())
                   .addFilter(new ResponseLoggingFilter());
        }

        if (authorizationHeader != null && !authorizationHeader.isBlank()) {
            builder.addHeader("Authorization", authorizationHeader);
        }

        return builder.build();
    }
}
