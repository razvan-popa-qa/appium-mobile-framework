package com.automation.mobile.tests;

import com.automation.mobile.base.BaseTest;
import com.automation.mobile.data.TestData;
import com.automation.mobile.data.TestData.Messages;
import com.automation.mobile.data.TestData.Products;
import com.automation.mobile.data.TestData.Users;
import com.automation.mobile.screens.CartScreen;
import com.automation.mobile.screens.CatalogScreen;
import com.automation.mobile.screens.CheckoutAddressScreen;
import com.automation.mobile.screens.CheckoutCompleteScreen;
import com.automation.mobile.screens.CheckoutPaymentScreen;
import com.automation.mobile.screens.CheckoutReviewScreen;
import com.automation.mobile.screens.LoginScreen;
import com.automation.mobile.screens.ProductDetailsScreen;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

@Feature("Checkout")
public class CheckoutTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "A logged-out user can buy a product end to end")
    @Severity(SeverityLevel.BLOCKER)
    public void userCanCompleteAnOrder() {
        // Add a product and go to the cart.
        ProductDetailsScreen details = new CatalogScreen().openProduct(Products.BACKPACK);
        details.addToCart();
        details.header.openCart();
        new CartScreen().proceedToCheckout();

        // Not logged in yet, so the app asks to log in first.
        new LoginScreen().login(Users.STANDARD, Users.PASSWORD);

        new CheckoutAddressScreen().enterAddress(TestData.ADDRESS).continueToPayment();
        new CheckoutPaymentScreen().enterCard(TestData.CARD).reviewOrder();

        CheckoutReviewScreen review = new CheckoutReviewScreen();
        assertEquals(review.getTitle(), Messages.REVIEW_TITLE);
        assertEquals(review.getProductNames(), List.of(Products.BACKPACK));
        review.placeOrder();

        assertEquals(new CheckoutCompleteScreen().getTitle(), Messages.CHECKOUT_COMPLETE);
    }
}
