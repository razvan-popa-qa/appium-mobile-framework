package com.automation.mobile.screens;

import io.appium.java_client.pagefactory.AndroidFindBy;
import org.openqa.selenium.WebElement;

/** Checkout step 4 of 4: the confirmation shown after placing an order. */
public class CheckoutCompleteScreen extends BaseScreen {

    @AndroidFindBy(id = "completeTV")
    private WebElement title;

    @AndroidFindBy(accessibility = "Tap to open catalog")
    private WebElement continueShoppingButton;

    public String getTitle() {
        return textOf(title);
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(continueShoppingButton);
    }
}
