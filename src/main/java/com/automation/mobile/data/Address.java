package com.automation.mobile.data;

/**
 * A shipping address. A Java "record" is a compact class that just holds values:
 * Java writes the constructor and the getters (fullName(), city()...) for us.
 */
public record Address(String fullName, String addressLine1, String city, String zip, String country) {
}
