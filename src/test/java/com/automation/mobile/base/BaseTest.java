package com.automation.mobile.base;

import com.automation.mobile.config.ConfigReader;
import com.automation.mobile.driver.DriverFactory;
import com.automation.mobile.driver.DriverManager;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.OutputType;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.ByteArrayInputStream;

/**
 * Parent class of every test class. It handles the lifecycle around each test:
 *
 *   @BeforeMethod  start a fresh Appium session: the app launches with cleared data
 *   (the test runs)
 *   @AfterMethod   if the test failed, attach a screenshot and the screen's XML to Allure;
 *                  then end the session
 *
 * A fresh session per test is slower than sharing one, but every test starts from the
 * same clean state, so tests never depend on each other.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startApp() {
        Allure.label("platform", ConfigReader.platform().name().toLowerCase());
        DriverManager.setDriver(DriverFactory.createDriver());
    }

    @AfterMethod(alwaysRun = true)
    public void stopApp(ITestResult result) {
        try {
            if (!result.isSuccess() && DriverManager.hasDriver()) {
                attachFailureEvidence();
            }
        } finally {
            DriverManager.quitDriver();
        }
    }

    private void attachFailureEvidence() {
        try {
            byte[] screenshot = DriverManager.getDriver().getScreenshotAs(OutputType.BYTES);
            Allure.attachment("Screenshot on failure", "image/png", new ByteArrayInputStream(screenshot),
                    AttachmentOptions.withFileExtension("png"));
            // The screen's element tree: shows which locators were available when the test failed.
            Allure.attachment("Page source on failure", "text/xml", DriverManager.getDriver().getPageSource(),
                    AttachmentOptions.withFileExtension("xml"));
        } catch (RuntimeException e) {
            // Never hide the real test failure because evidence could not be collected.
            System.err.println("Could not collect failure evidence: " + e.getMessage());
        }
    }
}
