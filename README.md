# Appium Mobile Test Automation Framework

[![Mobile tests](https://github.com/razvan-popa-qa/appium-mobile-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/razvan-popa-qa/appium-mobile-framework/actions/workflows/tests.yml)
[![Allure report](https://img.shields.io/badge/Allure-report-orange)](https://razvan-popa-qa.github.io/appium-mobile-framework/)

A mobile UI test automation framework built with **Java 21**, **Appium**, **TestNG** and **Maven**, testing the Sauce Labs [My Demo App](https://github.com/saucelabs/my-demo-app-android) on Android. The structure is ready for iOS too.

It is a learning and portfolio project showing how a real-world mobile framework is put together: Screen Object Model, one driver factory for Android and iOS, layered configuration, test data separated from tests, TestNG groups, and **Allure** reporting with screenshots on failure.

## What's inside

| Path | What it holds |
| --- | --- |
| `src/main/java/.../config` | `ConfigReader` (settings with overrides) and the `Platform` enum |
| `src/main/java/.../driver` | `DriverFactory` (builds the Android or iOS session) and `DriverManager` (one driver per thread) |
| `src/main/java/.../screens` | Screen objects, one class per app screen, plus `components/` for the header and menu |
| `src/main/java/.../data` | Data types the screens accept (`Address`, `PaymentCard`) |
| `src/test/java/.../base` | `BaseTest`: starts the app before each test, collects evidence on failure, closes the app |
| `src/test/java/.../tests` | The tests, one class per feature |
| `src/test/java/.../data` | `TestData`: users, products, expected messages, address and card |
| `src/test/resources` | `config.properties`, `android.properties`, `ios.properties`, Allure and logging settings |
| `apps/` | The app files to install (downloaded locally, not committed) |
| `docs/` | How the framework works and how to extend it |

## Test coverage

| Feature | Tests |
| --- | --- |
| Catalog | product list shows `smoke`, product details show name and price |
| Cart | added product appears in cart `smoke`, quantity is added, removing empties the cart |
| Login | valid login `smoke`, locked-out user error, username required |
| Checkout | full order from cart to confirmation `smoke` |

## Requirements

- JDK 21 and Maven 3.9+
- Node.js and Appium 2 or newer with the UiAutomator2 driver: `npm i -g appium` and `appium driver install uiautomator2`
- Android SDK (Android Studio) with `ANDROID_HOME` set, and an emulator (or a phone with USB debugging)
- Allure CLI 2 (optional, for `allure serve`); `mvn allure:serve` works without it

Check the Android setup with `appium driver doctor uiautomator2`.

## Get the demo app

Download the APK of the latest release from [saucelabs/my-demo-app-android releases](https://github.com/saucelabs/my-demo-app-android/releases) and save it as:

```
apps/my-demo-app-android.apk
```

## Running tests

1. Start an Android emulator (Android Studio, Device Manager, press play). `adb devices` should list it.
2. Start the Appium server in its own terminal and leave it running:
   ```bash
   appium
   ```
   Open this terminal after `ANDROID_HOME` is set, or Appium won't find the Android SDK.
3. Run the tests from the project folder:

| Command | What it runs |
| --- | --- |
| `mvn test` | All tests (the `regression` group) |
| `mvn test -Dgroups=smoke` | Only the most important flows |
| `mvn test -Dtest=LoginTest` | One test class |
| `mvn test -Dtest=LoginTest#usernameIsRequired` | One test method |
| `mvn test -Dudid=emulator-5556` | A specific device, when several are connected |

Any setting in the `.properties` files can be overridden the same way, e.g. `-Dappium.server.url=http://127.0.0.1:4725`.

## Reports

**Live Allure report from CI** (latest run on `main`): https://razvan-popa-qa.github.io/appium-mobile-framework/

Each run writes raw results to `target/allure-results`. They add up across runs, so start with a clean folder (`mvn clean test`) when you want a report of one run only. To view them:

```bash
mvn allure:serve        # build a temporary report and open it in the browser
mvn allure:report       # or write it to target/site/allure-maven-plugin/index.html
# or, with the Allure CLI installed:
allure serve target/allure-results
```

Failed tests include a screenshot and the screen's XML (page source) as attachments. Every screen action shows as a step.

## Running on iOS (prepared, not active yet)

The framework is ready for iOS, but running it needs a Mac with Xcode (simulator) or a cloud device service:
1. Put the simulator build in `apps/my-demo-app-ios.zip` and check `src/test/resources/ios.properties`.
2. Install the driver: `appium driver install xcuitest`.
3. Run `mvn test -Dplatform=ios`.

iOS locators in the screen classes are starting points taken from the iOS demo app's own UI tests and still need checking on a device. Screens without an `@iOSXCUITFindBy` need one added (see `docs/HOW-TO.md`).

## Documentation

- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md): how the pieces fit together and why
- [docs/HOW-TO.md](docs/HOW-TO.md): adding a screen, a test, a locator; debugging failures
- [docs/CI.md](docs/CI.md): the GitHub Actions workflow, the CI emulator and the published report

## Tech stack

Java 21 · Maven · Appium java-client · Selenium support · TestNG · Allure Report · AspectJ (for Allure steps) · GitHub Actions · GitHub Pages
