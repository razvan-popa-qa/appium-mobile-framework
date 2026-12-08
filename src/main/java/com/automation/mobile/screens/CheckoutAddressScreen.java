package com.automation.mobile.screens;

import com.automation.mobile.data.Address;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/**
 * Checkout step 1 of 4: shipping address.
 * Order of checkout screens: Address -> Payment -> Review -> Complete.
 */
public class CheckoutAddressScreen extends BaseScreen {

    @AndroidFindBy(id = "enterShippingAddressTV")
    private WebElement title;

    @AndroidFindBy(id = "fullNameET")
    private WebElement fullNameField;

    @AndroidFindBy(id = "address1ET")
    private WebElement addressLine1Field;

    @AndroidFindBy(id = "cityET")
    private WebElement cityField;

    @AndroidFindBy(id = "zipET")
    private WebElement zipField;

    @AndroidFindBy(id = "countryET")
    private WebElement countryField;

    @AndroidFindBy(accessibility = "Saves user info for checkout")
    private WebElement toPaymentButton;

    @Step("Enter shipping address for {address.fullName}")
    public CheckoutAddressScreen enterAddress(Address address) {
        type(fullNameField, address.fullName());
        type(addressLine1Field, address.addressLine1());
        type(cityField, address.city());
        type(zipField, address.zip());
        type(countryField, address.country());
        return this;
    }

    @Step("Continue to payment")
    public void continueToPayment() {
        tap(toPaymentButton);
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(title);
    }
}
