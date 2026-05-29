package com.automation.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.qameta.allure.Step;

import java.nio.file.Paths;

/**
 * BasePage is the parent of all Page Object classes.
 * Provides reusable wrappers around common Playwright actions.
 * Methods are annotated with @Step so every action appears in the Allure report timeline.
 */
public class BasePage {

    protected final Page page;

    public BasePage(Page page) {
        this.page = page;
    }

    // ─── Navigation ──────────────────────────────────────────────────────────

    @Step("Navigate to URL: {url}")
    public void navigateTo(String url) {
        page.navigate(url);
    }

    @Step("Get page title")
    public String getPageTitle() {
        return page.title();
    }

    @Step("Get current URL")
    public String getCurrentUrl() {
        return page.url();
    }

    // ─── Interactions ─────────────────────────────────────────────────────────

    @Step("Click element: {selector}")
    public void click(String selector) {
        page.locator(selector).click();
    }

    @Step("Fill '{text}' into: {selector}")
    public void fill(String selector, String text) {
        page.locator(selector).fill(text);
    }

    @Step("Press key: {key}")
    public void pressKey(String key) {
        page.keyboard().press(key);
    }

    @Step("Clear and fill '{text}' into: {selector}")
    public void clearAndFill(String selector, String text) {
        Locator locator = page.locator(selector);
        locator.clear();
        locator.fill(text);
    }

    @Step("Select '{value}' from dropdown: {selector}")
    public void selectDropdown(String selector, String value) {
        page.locator(selector).selectOption(value);
    }

    // ─── Assertions / State ───────────────────────────────────────────────────

    @Step("Get text from: {selector}")
    public String getText(String selector) {
        return page.locator(selector).textContent().trim();
    }

    @Step("Get attribute '{attribute}' from: {selector}")
    public String getAttribute(String selector, String attribute) {
        return page.locator(selector).getAttribute(attribute);
    }

    @Step("Check element is visible: {selector}")
    public boolean isVisible(String selector) {
        return page.locator(selector).isVisible();
    }

    @Step("Check element is enabled: {selector}")
    public boolean isEnabled(String selector) {
        return page.locator(selector).isEnabled();
    }

    // ─── Waits ────────────────────────────────────────────────────────────────

    @Step("Wait for element to be visible: {selector}")
    public void waitForVisible(String selector) {
        page.locator(selector).waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
    }

    @Step("Wait for element to be hidden: {selector}")
    public void waitForHidden(String selector) {
        page.locator(selector).waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    @Step("Wait for page to load")
    public void waitForPageLoad() {
        page.waitForLoadState();
    }

    // ─── Screenshot ───────────────────────────────────────────────────────────

    @Step("Take screenshot: {filePath}")
    public void takeScreenshot(String filePath) {
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(Paths.get(filePath))
                .setFullPage(true));
    }
}
