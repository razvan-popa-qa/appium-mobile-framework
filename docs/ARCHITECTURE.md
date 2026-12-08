# Architecture

How the framework is put together, layer by layer, and why each layer exists.

## The big picture

```
 tests/*Test.java          WHAT to check     "after placing an order, the confirmation shows"
        │ extends
 base/BaseTest.java        LIFECYCLE         start the app before each test, clean up after
        │ uses
 screens/*Screen.java      HOW to interact   "to log in, type username, type password, tap Login"
        │ uses
 driver/DriverManager      THE SESSION       the Appium driver of the running test
        │ created by
 driver/DriverFactory      SETUP             Android or iOS session, from config
        │ reads
 config/ConfigReader       SETTINGS          .properties files, overridable from the command line
```

Each layer only talks to the one below it. Tests contain no locators; screen objects contain no assertions. When the app changes, you fix one screen class; when expected behaviour changes, you fix one test.

## How a test run works

1. `mvn test` compiles the code, and the Surefire plugin starts TestNG with the tests in the `regression` group (or the group given with `-Dgroups=`).
2. The AspectJ agent (configured in `pom.xml`) is loaded, so methods annotated with Allure's `@Step` are recorded as report steps.
3. For each test, `BaseTest.startApp()` asks `DriverFactory` for a driver. The factory reads the platform and its settings, builds the capabilities, and opens a session on the Appium server. Appium installs the app (if needed), clears its data and launches it.
4. The test creates screen objects and calls their methods. Each screen action waits for its element before acting.
5. `BaseTest.stopApp()` attaches a screenshot and page source if the test failed, then ends the session.
6. `allure-testng` writes one result file per test into `target/allure-results`.

## 1. Configuration (`config/`, `src/test/resources/*.properties`)

`ConfigReader` looks each setting up in this order and uses the first it finds:

1. JVM system property, e.g. `mvn test -Dplatform=ios`
2. Environment variable, e.g. `APPIUM_SERVER_URL` for `appium.server.url` (useful in CI)
3. The platform's file, `android.properties` or `ios.properties`
4. The shared file, `config.properties`

So defaults live in files, and any value can be changed for one run without editing them. Missing required settings fail immediately with a clear message.

## 2. Drivers (`driver/`)

**`DriverFactory`** is the only class that knows Android and iOS sessions differ. It builds `UiAutomator2Options` (Android) or `XCUITestOptions` (iOS):

- `app`, `appPackage`, `appActivity` / `bundleId`: which app to install and start
- `noReset=false`: app data is cleared for every session, so each test starts logged out with an empty cart
- `autoGrantPermissions` / `autoAcceptAlerts`: no permission pop-ups getting in the way
- `udid`, `platformVersion`: optional, to pick a specific device

Everything above the factory uses the common `AppiumDriver` type, so adding iOS is a configuration change, not a rewrite.

**`DriverManager`** stores the driver in a `ThreadLocal`, which gives every thread its own driver. Tests run one at a time today; the `ThreadLocal` means they can later run in parallel on several devices without sharing a session.

## 3. Screen objects (`screens/`)

The mobile version of page objects: one class per app screen.

- **Locators** are fields with annotations:
  ```java
  @AndroidFindBy(accessibility = "Tap to add product to cart")
  @iOSXCUITFindBy(accessibility = "Add To Cart")
  private WebElement addToCartButton;
  ```
  Appium reads the annotation that matches the platform of the run. `BaseScreen.initElements()` fills each field with a proxy that finds the element on screen whenever it is used, so fields never go stale.
- **Actions** are methods annotated with Allure's `@Step`, so the report reads like a script: *Open product "Sauce Labs Backpack"*, *Add product to cart*.
- **Read methods** return what tests need to check, like `getTitle()` or `getProductNames()`.
- **`isOpen()`**: each screen says how to recognise it.

`BaseScreen` is the parent of all screens. Its helpers (`tap`, `type`, `textOf`, `waitForVisible`) always wait explicitly (`WebDriverWait`, timeout from `timeout.explicit.seconds`), so there is no `Thread.sleep` anywhere. `type` also hides the keyboard so it can't cover the next button.

`components/HeaderComponent` and `components/MenuComponent` are parts shown on several screens; screens that show the header hold one (`details.header.openCart()`).

### Locator strategy

In order of preference:
1. **accessibility id** (`content-desc` on Android, accessibility identifier on iOS): designed for assistive tools, stable, and works on both platforms.
2. **resource-id** (`id = "cartTV"`, Android): Appium adds the app package in front.
3. **UiAutomator selector** (`AppiumBy.androidUIAutomator(...)`): for locators built at runtime. `CatalogScreen.openProduct` finds the card whose text is the product name, then its image with `fromParent(...)`, because in the demo app only the image is tappable.

XPath is avoided: it is slow on mobile and breaks when the layout changes.

## 4. Tests (`src/test/java/.../tests`)

One class per feature, each extending `BaseTest`. Every test:
- follows **Arrange, Act, Assert**,
- uses TestNG assertions (`assertEquals`, `assertTrue`) with a message where the reason isn't obvious,
- belongs to groups: `regression` (everything) and `smoke` (the most important flows),
- carries Allure labels: `@Feature` for grouping, `@Severity` for importance, and a readable `description`.

`LoginTest` adds its own `@BeforeMethod` that opens the login screen. TestNG runs the parent's `@BeforeMethod` (start the app) first.

## 5. Test data (`TestData`, `data/`)

Users, product names, expected messages, the shipping address and the test card all live in `TestData`. `Address` and `PaymentCard` are Java records: small immutable value holders. Keeping data out of tests avoids typos and puts every change in one place.

## 6. Reporting

`allure-testng` hooks into TestNG automatically and writes results to `target/allure-results`. The report shows:
- tests grouped by feature (Behaviors tab), suite and package,
- each test's steps from `@Step` methods,
- severity, platform label and description,
- for failures: the error, a screenshot and the page source.

## 7. Build (`pom.xml`)

- **Dependencies**: Appium java-client, Selenium support (waits), Allure, SLF4J logging; TestNG and allure-testng for tests only.
- **Surefire 3.5.x** runs TestNG, selecting tests by group. It is kept on 3.5.x on purpose (3.6 moved TestNG onto the JUnit Platform, which duplicated results in Allure).
- **AspectJ agent** on the test JVM, required for `@Step`.
- **allure-maven** plugin for `mvn allure:serve`.
