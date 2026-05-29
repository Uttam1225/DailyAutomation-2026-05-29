package com.automation.factory;

import com.automation.base.BasePage;
import com.microsoft.playwright.Page;

import java.lang.reflect.Constructor;

/**
 * PageObjectFactory provides Selenium-style PageFactory.initElements() behaviour for Playwright.
 * Use {@code PageObjectFactory.createPage(SomePage.class, page)} to instantiate any page object.
 */
public class PageObjectFactory {

    private PageObjectFactory() {}

    /**
     * Creates an instance of the given page-object class and injects the Playwright Page.
     *
     * @param pageClass the page-object class (must extend BasePage)
     * @param page      the Playwright Page to inject
     * @param <T>       type that extends BasePage
     * @return initialised page-object instance
     */
    public static <T extends BasePage> T createPage(Class<T> pageClass, Page page) {
        try {
            Constructor<T> constructor = pageClass.getDeclaredConstructor(Page.class);
            constructor.setAccessible(true);
            return constructor.newInstance(page);
        } catch (Exception e) {
            throw new RuntimeException(
                    "PageObjectFactory could not create page object: " + pageClass.getSimpleName(), e);
        }
    }
}
