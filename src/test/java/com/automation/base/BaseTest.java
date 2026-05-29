package com.automation.base;

import com.automation.factory.PlaywrightFactory;
import com.automation.utils.ConfigReader;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;

/**
 * BaseTest is the parent class for all test classes.
 * Handles browser setup, teardown, and screenshot-on-failure attachment to Allure.
 */
public class BaseTest {

    protected Page page;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        page = PlaywrightFactory.initBrowser();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE
                && ConfigReader.getBoolean("screenshot.on.failure", true)) {
            attachScreenshot(result.getName());
        }
        PlaywrightFactory.tearDown();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    /**
     * Captures a full-page screenshot and attaches it directly to the Allure report.
     */
    @Attachment(value = "Failure Screenshot: {testName}", type = "image/png", fileExtension = "png")
    private byte[] attachScreenshot(String testName) {
        if (page == null) return new byte[0];
        byte[] screenshot = page.screenshot(
                new Page.ScreenshotOptions().setFullPage(true));
        Allure.addAttachment(testName + " - failure screenshot",
                "image/png", new ByteArrayInputStream(screenshot), "png");
        return screenshot;
    }
}
