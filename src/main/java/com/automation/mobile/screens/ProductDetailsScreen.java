package com.automation.mobile.screens;

import com.automation.mobile.screens.components.HeaderComponent;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/** A single product, opened by tapping it in the catalog. */
public class ProductDetailsScreen extends BaseScreen {

    public final HeaderComponent header = new HeaderComponent();

    /** On this screen the title shows the product's name. */
    @AndroidFindBy(id = "productTV")
    private WebElement productName;

    @AndroidFindBy(id = "priceTV")
    private WebElement price;

    @AndroidFindBy(accessibility = "Increase item quantity")
    @iOSXCUITFindBy(accessibility = "AddPlus Icons")
    private WebElement increaseQuantityButton;

    @AndroidFindBy(id = "noTV")
    private WebElement quantity;

    @AndroidFindBy(accessibility = "Tap to add product to cart")
    @iOSXCUITFindBy(accessibility = "Add To Cart")
    private WebElement addToCartButton;

    /**
     * Waits until the screen has loaded. The catalog title and this screen's product name share
     * the id "productTV", so reading it during the transition would grab the catalog's title.
     */
    public ProductDetailsScreen() {
        waitForVisible(addToCartButton);
    }

    public String getProductName() {
        return textOf(productName);
    }

    public String getPrice() {
        return textOf(price);
    }

    @Step("Increase quantity")
    public ProductDetailsScreen increaseQuantity() {
        tap(increaseQuantityButton);
        return this;
    }

    public int getQuantity() {
        return Integer.parseInt(textOf(quantity).trim());
    }

    @Step("Add product to cart")
    public ProductDetailsScreen addToCart() {
        tap(addToCartButton);
        return this;
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(addToCartButton);
    }
}
