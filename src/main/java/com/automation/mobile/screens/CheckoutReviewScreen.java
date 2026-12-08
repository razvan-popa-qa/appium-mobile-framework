package com.automation.mobile.screens;

import io.appium.java_client.pagefactory.AndroidFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Checkout step 3 of 4: review the order and place it. */
public class CheckoutReviewScreen extends BaseScreen {

    @AndroidFindBy(id = "enterShippingAddressTV")
    private WebElement title;

    @AndroidFindBy(id = "titleTV")
    private List<WebElement> productNames;

    @AndroidFindBy(accessibility = "Completes the process of checkout")
    private WebElement placeOrderButton;

    public String getTitle() {
        return textOf(title);
    }

    public List<String> getProductNames() {
        return textsOf(productNames);
    }

    @Step("Place the order")
    public void placeOrder() {
        tap(placeOrderButton);
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(placeOrderButton);
    }
}
