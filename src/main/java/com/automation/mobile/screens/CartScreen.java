package com.automation.mobile.screens;

import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

import java.util.List;

/** "My Cart": the products the user added. */
public class CartScreen extends BaseScreen {

    @AndroidFindBy(id = "productTV")
    @iOSXCUITFindBy(accessibility = "Cart-screen")
    private WebElement title;

    @AndroidFindBy(id = "titleTV")
    private List<WebElement> productNames;

    @AndroidFindBy(accessibility = "Removes product from cart")
    private List<WebElement> removeButtons;

    /** Shown instead of the list when the cart is empty. */
    @AndroidFindBy(id = "noItemTitleTV")
    @iOSXCUITFindBy(accessibility = "No Items")
    private WebElement emptyCartTitle;

    @AndroidFindBy(id = "itemsTV")
    private WebElement itemCount;

    @AndroidFindBy(accessibility = "Confirms products for checkout")
    @iOSXCUITFindBy(accessibility = "ProceedToCheckout")
    private WebElement proceedToCheckoutButton;

    public String getTitle() {
        return textOf(title);
    }

    public List<String> getProductNames() {
        return textsOf(productNames);
    }

    /** The "N items" text at the bottom, e.g. "2 items". */
    public String getItemCountText() {
        return textOf(itemCount);
    }

    @Step("Remove the first product from the cart")
    public CartScreen removeFirstProduct() {
        // The list is looked up when used; right after opening the cart it can still be empty.
        wait.until(d -> !removeButtons.isEmpty());
        tap(removeButtons.get(0));
        return this;
    }

    public boolean isEmpty() {
        return waitForVisible(emptyCartTitle).isDisplayed();
    }

    @Step("Proceed to checkout")
    public void proceedToCheckout() {
        tap(proceedToCheckoutButton);
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(title) || isDisplayedNow(emptyCartTitle);
    }
}
