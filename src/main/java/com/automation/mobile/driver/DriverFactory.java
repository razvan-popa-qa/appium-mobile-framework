package com.automation.mobile.driver;

import com.automation.mobile.config.ConfigReader;
import com.automation.mobile.config.Platform;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Creates the right Appium driver for the configured platform.
 *
 * This is the only class that knows the difference between Android and iOS
 * sessions. Everything else (screens, tests) works with the common AppiumDriver,
 * which is what makes adding iOS later a configuration change, not a rewrite.
 *
 * The "capabilities" (options) tell the Appium server which device, which app,
 * and which automation engine to use.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static AppiumDriver createDriver() {
        Platform platform = ConfigReader.platform();
        URL serverUrl = appiumServerUrl();
        return switch (platform) {
            case ANDROID -> new AndroidDriver(serverUrl, androidOptions());
            case IOS -> new IOSDriver(serverUrl, iosOptions());
        };
    }

    private static UiAutomator2Options androidOptions() {
        UiAutomator2Options options = new UiAutomator2Options()
                // UiAutomator2 is Google's automation engine; Appium drives Android apps through it.
                .setDeviceName(ConfigReader.get("deviceName"))
                .setApp(appPath())
                .setAppPackage(ConfigReader.get("appPackage"))
                .setAppActivity(ConfigReader.get("appActivity"))
                // The app shows a splash screen first, then MainActivity. Accept any of its screens as "started".
                .setAppWaitActivity(ConfigReader.get("appPackage") + ".*")
                // Clear app data before each session, so every test starts logged out with an empty cart.
                .setNoReset(false)
                .setFullReset(false)
                // Accept Android permission pop-ups (location, camera...) automatically.
                .setAutoGrantPermissions(true)
                // End the session if no command arrives for this long (e.g. a test crashed mid-way).
                .setNewCommandTimeout(Duration.ofSeconds(120));

        // Optional: only needed when several devices/emulators are connected at once.
        String udid = ConfigReader.getOptional("udid");
        if (udid != null) {
            options.setUdid(udid);
        }
        String platformVersion = ConfigReader.getOptional("platformVersion");
        if (platformVersion != null) {
            options.setPlatformVersion(platformVersion);
        }
        return options;
    }

    private static XCUITestOptions iosOptions() {
        // Ready for later: needs a Mac (simulator) or a cloud device provider.
        XCUITestOptions options = new XCUITestOptions()
                .setDeviceName(ConfigReader.get("deviceName"))
                .setPlatformVersion(ConfigReader.get("platformVersion"))
                .setApp(appPath())
                .setBundleId(ConfigReader.get("bundleId"))
                .setNoReset(false)
                .setAutoAcceptAlerts(true)
                .setNewCommandTimeout(Duration.ofSeconds(120));

        String udid = ConfigReader.getOptional("udid");
        if (udid != null) {
            options.setUdid(udid);
        }
        return options;
    }

    /**
     * The app file as an absolute path. The config holds a path relative to the
     * project folder (e.g. apps/my-demo-app-android.apk) so it works on any machine.
     */
    private static String appPath() {
        Path app = Path.of(ConfigReader.get("app")).toAbsolutePath().normalize();
        if (!Files.exists(app)) {
            throw new IllegalStateException("App file not found: " + app
                    + ". Download it as described in README.md (\"Get the demo app\").");
        }
        return app.toString();
    }

    private static URL appiumServerUrl() {
        String url = ConfigReader.get("appium.server.url");
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("Invalid appium.server.url: " + url, e);
        }
    }
}
