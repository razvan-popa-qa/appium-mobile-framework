package com.automation.mobile.screens;

import com.automation.mobile.screens.components.HeaderComponent;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** The product list: the first screen after the app starts. */
public class CatalogScreen extends BaseScreen {

    public final HeaderComponent header = new HeaderComponent();

    @AndroidFindBy(id = "productTV")
    @iOSXCUITFindBy(accessibility = "Catalog-screen")
    private WebElement title;

    /** A list field: PageFactory fills it with every matching element (one per product). */
    @AndroidFindBy(id = "titleTV")
    private List<WebElement> productNames;

    @AndroidFindBy(id = "priceTV")
    private List<WebElement> productPrices;

    public String getTitle() {
        return textOf(title);
    }

    /** Names of the products currently visible on screen. */
    public List<String> getVisibleProductNames() {
        return textsOf(productNames);
    }

    /** Prices of the products currently visible on screen, e.g. "$ 29.99". */
    public List<String> getVisibleProductPrices() {
        return textsOf(productPrices);
    }

    @Step("Open product \"{productName}\"")
    public ProductDetailsScreen openProduct(String productName) {
        // A locator built at runtime, because the product name is only known when the test runs.
        // In a product card only the image is clickable (the name text is not), so UiSelector finds
        // the text that matches exactly, then fromParent() picks the image in that same card.
        // wait.until(...) retries the search until the catalog has loaded, instead of failing at once.
        By productImage = AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + productName + "\")"
                        + ".fromParent(new UiSelector().resourceId(\"com.saucelabs.mydemoapp.android:id/productIV\"))");
        WebElement product = wait.until(ExpectedConditions.visibilityOfElementLocated(productImage));
        tap(product);
        return new ProductDetailsScreen();
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(title);
    }
}
