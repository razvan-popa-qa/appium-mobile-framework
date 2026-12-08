package com.automation.mobile.driver;

import io.appium.java_client.AppiumDriver;

/**
 * Holds the driver of the test that is currently running.
 *
 * It uses a ThreadLocal: each thread gets its own separate copy. If tests ever run
 * in parallel (each on its own device), every thread sees only its own driver, so
 * tests never steal each other's session.
 */
public final class DriverManager {

    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static AppiumDriver getDriver() {
        AppiumDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No driver for this thread. Was it started in BaseTest?");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void setDriver(AppiumDriver driver) {
        DRIVER.set(driver);
    }

    /** Ends the Appium session (closes the app) and forgets the driver. */
    public static void quitDriver() {
        AppiumDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
