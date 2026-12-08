package com.automation.mobile.data;

/** Card details for the demo app's checkout. Use fake test data only. */
public record PaymentCard(String holderName, String number, String expirationDate, String securityCode) {
}
