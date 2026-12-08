package com.automation.mobile.data;

/**
 * Values the tests use, kept out of the tests themselves.
 * The users and the card are the demo app's own published test data.
 */
public final class TestData {

    private TestData() {
    }

    public static final class Users {
        /** The app accepts any password for a valid username. */
        public static final String STANDARD = "bod@example.com";
        public static final String LOCKED_OUT = "alice@example.com";
        public static final String PASSWORD = "10203040";
    }

    public static final class Products {
        public static final String BACKPACK = "Sauce Labs Backpack";
        public static final String BIKE_LIGHT = "Sauce Labs Bike Light";
        public static final String BACKPACK_PRICE = "$ 29.99";
    }

    public static final class Messages {
        public static final String CATALOG_TITLE = "Products";
        public static final String CART_TITLE = "My Cart";
        public static final String USERNAME_REQUIRED = "Username is required";
        public static final String LOCKED_OUT = "Sorry this user has been locked out.";
        public static final String REVIEW_TITLE = "Review your order";
        public static final String CHECKOUT_COMPLETE = "Checkout Complete";
    }

    public static final Address ADDRESS =
            new Address("Rebecca Winter", "Mandorley 112", "Truro", "89750", "United Kingdom");

    public static final PaymentCard CARD =
            new PaymentCard("Rebecca Winter", "3258125675687891", "0325", "123");
}
