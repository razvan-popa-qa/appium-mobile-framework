# How-to guide

Practical recipes for working with the framework.

## Add a test

1. Pick the class for the feature in `src/test/java/com/automation/mobile/tests/`, or create a new one that `extends BaseTest`.
2. Write the test with screen objects and assertions:

   ```java
   @Test(groups = "regression", description = "Bike light shows its price")
   public void bikeLightShowsPrice() {
       ProductDetailsScreen details = new CatalogScreen().openProduct(Products.BIKE_LIGHT);

       assertEquals(details.getPrice(), "$ 9.99");
   }
   ```
3. Run just that test: `mvn test -Dtest=CatalogTest#bikeLightShowsPrice`.

Add `"smoke"` to `groups` only for the few flows that must always work.

## Add a screen

1. Create `src/main/java/com/automation/mobile/screens/MyScreen.java`:

   ```java
   public class MyScreen extends BaseScreen {

       @AndroidFindBy(id = "titleTV")
       @iOSXCUITFindBy(accessibility = "My-screen")
       private WebElement title;

       @AndroidFindBy(accessibility = "Save")
       private WebElement saveButton;

       @Step("Save")
       public void save() {
           tap(saveButton);
       }

       @Override
       public boolean isOpen() {
           return isDisplayedNow(title);
       }
   }
   ```
2. Use it in a test: `new MyScreen().save();`

## Find a locator with Appium Inspector

1. Start the emulator and `appium`.
2. Open [Appium Inspector](https://github.com/appium/appium-inspector/releases), set the server to `http://127.0.0.1:4723`, and these capabilities:
   ```json
   {
     "platformName": "Android",
     "appium:automationName": "UiAutomator2",
     "appium:app": "C:\\Automation_playground\\appium-mobile-framework\\apps\\my-demo-app-android.apk"
   }
   ```
3. Start the session and click an element. Use, in this order: **accessibility id** (`content-desc`), then **id** (`resource-id`, the part after `:id/`). Avoid XPath.

You can also open the `Page source on failure` attachment of a failed test in Allure: it is the same element tree.

## Add iOS locators

For each field used on iOS, add an `@iOSXCUITFindBy` next to the `@AndroidFindBy`, usually `@iOSXCUITFindBy(accessibility = "...")`. Find the values with Appium Inspector on an iOS simulator. Fields without an iOS annotation can't be found on iOS.

## Change a setting for one run

Pass it with `-D`: `mvn test -DdeviceName=Pixel_8 -Dtimeout.explicit.seconds=30`. Or set an environment variable: `APPIUM_SERVER_URL=http://127.0.0.1:4725`. See `ConfigReader` for the lookup order.

## Run on a real phone

Enable Developer options and USB debugging on the phone, connect it, accept the prompt, and check it appears in `adb devices`. If an emulator is also running, pass the phone's id: `mvn test -Dudid=<id from adb devices>`.

## Debug a failing test

1. **Read the error** in the Maven output: it names the failed assertion or the element that never appeared.
2. **Open the Allure report** (`mvn allure:serve`): the failed test has a screenshot and the page source from the moment it failed.
3. **Element not found?** Compare the locator with the page source attachment, or inspect the screen with Appium Inspector.
4. **Session not created?** Check that `appium` is running, the emulator shows in `adb devices`, and `apps/my-demo-app-android.apk` exists. Appium's own terminal shows the detailed reason.
5. **Debug in IntelliJ**: right-click a test method and choose Debug (with Appium and the emulator running), then step through it.
