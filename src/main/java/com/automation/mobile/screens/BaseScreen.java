package com.automation.mobile.screens;

import com.automation.mobile.config.ConfigReader;
import com.automation.mobile.driver.DriverManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.HidesKeyboard;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.List;

/**
 * Parent class of every screen object (the mobile version of a page object).
 *
 * What it does for its subclasses:
 *  - Initialises the @AndroidFindBy / @iOSXCUITFindBy fields. Appium's PageFactory
 *    reads the annotation for the platform this run uses, so one screen class
 *    serves both Android and iOS.
 *  - Offers small helpers that always wait before acting (tap, type, read text),
 *    so screens never need Thread.sleep().
 */
public abstract class BaseScreen {

    protected final AppiumDriver driver;
    protected final WebDriverWait wait;

    protected BaseScreen() {
        this.driver = DriverManager.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout.explicit.seconds")));
        initElements();
    }

    /**
     * Fills every @AndroidFindBy / @iOSXCUITFindBy field with a "proxy": a stand-in object
     * that finds the real element on screen each time it is used. Because the lookup
     * happens at use time, a field never holds an out-of-date element.
     *
     * (This is what Selenium's PageFactory.initElements does; Appium's java-client 11
     * ships the decorator but not that helper, so it is written out here.)
     */
    private void initElements() {
        // Duration.ZERO: elements are looked up immediately; waiting is done explicitly by the helpers below.
        AppiumFieldDecorator decorator = new AppiumFieldDecorator(driver, Duration.ZERO);
        // Walk up from the concrete screen class to BaseScreen, decorating each class's own fields.
        for (Class<?> type = getClass(); type != BaseScreen.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                Object proxy = decorator.decorate(getClass().getClassLoader(), field);
                if (proxy != null) {
                    try {
                        field.setAccessible(true);
                        field.set(this, proxy);
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException("Could not initialise field " + field.getName(), e);
                    }
                }
            }
        }
    }

    /** Waits until the element is on screen and visible, then returns it. */
    protected WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected void tap(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    /** Clears a text field, types the text, and hides the keyboard so it can't cover buttons. */
    protected void type(WebElement element, String text) {
        WebElement field = waitForVisible(element);
        field.clear();
        field.sendKeys(text);
        hideKeyboard();
    }

    protected String textOf(WebElement element) {
        return waitForVisible(element).getText();
    }

    /** True if the element is visible right now. Does not wait, so it's safe for "is NOT shown" checks. */
    protected boolean isDisplayedNow(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (org.openqa.selenium.NoSuchElementException | org.openqa.selenium.StaleElementReferenceException e) {
            return false;
        }
    }

    /** Waits until at least one element of a list is visible, then returns the texts of all of them. */
    protected List<String> textsOf(List<WebElement> elements) {
        wait.until(d -> !elements.isEmpty() && elements.get(0).isDisplayed());
        return elements.stream().map(WebElement::getText).toList();
    }

    protected void hideKeyboard() {
        if (driver instanceof HidesKeyboard keyboardDriver) {
            try {
                keyboardDriver.hideKeyboard();
            } catch (RuntimeException ignored) {
                // The keyboard was not open; nothing to hide.
            }
        }
    }

    /**
     * Each screen says how to recognise that it is open (usually its title).
     * Tests use this to check navigation worked.
     */
    public abstract boolean isOpen();
}
