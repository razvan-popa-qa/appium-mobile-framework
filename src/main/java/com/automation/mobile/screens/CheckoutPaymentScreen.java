package com.automation.mobile.screens;

import com.automation.mobile.data.PaymentCard;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.qameta.allure.Step;
import org.openqa.selenium.WebElement;

/** Checkout step 2 of 4: card details. The demo app accepts any well-formed test card. */
public class CheckoutPaymentScreen extends BaseScreen {

    @AndroidFindBy(id = "enterPaymentMethodTV")
    private WebElement title;

    @AndroidFindBy(id = "nameET")
    private WebElement cardHolderField;

    @AndroidFindBy(id = "cardNumberET")
    private WebElement cardNumberField;

    @AndroidFindBy(id = "expirationDateET")
    private WebElement expirationDateField;

    @AndroidFindBy(id = "securityCodeET")
    private WebElement securityCodeField;

    @AndroidFindBy(id = "paymentBtn")
    private WebElement reviewOrderButton;

    @Step("Enter payment card for {card.holderName}")
    public CheckoutPaymentScreen enterCard(PaymentCard card) {
        type(cardHolderField, card.holderName());
        type(cardNumberField, card.number());
        type(expirationDateField, card.expirationDate());
        type(securityCodeField, card.securityCode());
        return this;
    }

    @Step("Continue to order review")
    public void reviewOrder() {
        tap(reviewOrderButton);
    }

    @Override
    public boolean isOpen() {
        return isDisplayedNow(title);
    }
}
