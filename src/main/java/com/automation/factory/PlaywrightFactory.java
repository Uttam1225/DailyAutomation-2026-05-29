package com.automation.factory;

import com.automation.utils.ConfigReader;
import com.microsoft.playwright.*;

/**
 * PlaywrightFactory manages Playwright, Browser, BrowserContext, and Page lifecycle.
 * Uses ThreadLocal to support parallel test execution safely.
 *
 * All configuration is read through ConfigReader which applies the full
 * priority chain: JVM property → env var → config file → default.
 *
 * Environment variable equivalents:
 *   browser  → BROWSER    (chromium | firefox | webkit)
 *   headless → HEADLESS   (true | false)
 *   timeout  → TIMEOUT    (milliseconds)
 */
public class PlaywrightFactory {

    private static final ThreadLocal<Playwright> playwrightThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Browser> browserThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> browserContextThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Page> pageThreadLocal = new ThreadLocal<>();

    private PlaywrightFactory() {}

    /**
     * Initialises a new browser session and returns a ready-to-use Page.
     * All settings are resolved through ConfigReader — no hardcoded values.
     */
    public static Page initBrowser() {
        String browserName = ConfigReader.get("browser", "chromium").toLowerCase().trim();
        boolean headless   = ConfigReader.getBoolean("headless", false);
        int     timeout    = ConfigReader.getInt("timeout", 30000);

        Playwright playwright = Playwright.create();
        playwrightThreadLocal.set(playwright);

        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(headless);

        Browser browser;
        switch (browserName) {
            case "firefox":
                browser = playwright.firefox().launch(launchOptions);
                break;
            case "webkit":
            case "safari":
                browser = playwright.webkit().launch(launchOptions);
                break;
            case "chromium":
            default:
                browser = playwright.chromium().launch(launchOptions);
                break;
        }
        browserThreadLocal.set(browser);

        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions().setViewportSize(1920, 1080));
        browserContextThreadLocal.set(context);

        Page page = context.newPage();
        page.setDefaultTimeout(timeout);
        pageThreadLocal.set(page);

        return page;
    }

    /** Returns the Page bound to the current thread. */
    public static Page getPage() {
        return pageThreadLocal.get();
    }

    /** Returns the Browser bound to the current thread. */
    public static Browser getBrowser() {
        return browserThreadLocal.get();
    }

    /** Closes and cleans up all Playwright resources for the current thread. */
    public static void tearDown() {
        if (pageThreadLocal.get() != null) {
            pageThreadLocal.get().close();
            pageThreadLocal.remove();
        }
        if (browserContextThreadLocal.get() != null) {
            browserContextThreadLocal.get().close();
            browserContextThreadLocal.remove();
        }
        if (browserThreadLocal.get() != null) {
            browserThreadLocal.get().close();
            browserThreadLocal.remove();
        }
        if (playwrightThreadLocal.get() != null) {
            playwrightThreadLocal.get().close();
            playwrightThreadLocal.remove();
        }
    }
}
