package com.automation.base;

import com.automation.api.BaseAPI;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * ApiBaseTest is the parent class for all API test classes.
 * Resets the shared RequestSpec before each class and provides
 * reusable assertion helpers that appear as @Step in Allure.
 */
public class ApiBaseTest {

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        // Reset cached spec so each test class starts with a fresh build
        BaseAPI.reset();
    }

    // ─── Assertion Helpers ────────────────────────────────────────────────────

    @Step("Assert response status code is {expectedCode}")
    protected void assertStatusCode(Response response, int expectedCode) {
        response.then().statusCode(expectedCode);
    }

    @Step("Assert response body field '{field}' equals '{expectedValue}'")
    protected void assertField(Response response, String field, Object expectedValue) {
        assertThat(response.jsonPath().get(field), equalTo(expectedValue));
    }

    @Step("Assert response body field '{field}' is not null")
    protected void assertFieldNotNull(Response response, String field) {
        assertThat(response.jsonPath().get(field), notNullValue());
    }

    @Step("Assert response time is under {maxMs} ms")
    protected void assertResponseTime(Response response, long maxMs) {
        assertThat(response.time(), lessThan(maxMs));
    }

    @Step("Assert response body is a non-empty list")
    protected void assertNonEmptyList(Response response) {
        assertThat(response.jsonPath().getList("$"), not(empty()));
    }
}
