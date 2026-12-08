package com.automation.mobile.config;

/**
 * The mobile platforms the framework can run on.
 * The active one is chosen with the "platform" setting (see ConfigReader).
 */
public enum Platform {
    ANDROID,
    IOS;

    /** Turns "android" / "ANDROID" / " ios " into the matching enum value. */
    public static Platform from(String value) {
        try {
            return Platform.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalStateException("Unknown platform '" + value + "'. Use 'android' or 'ios'.", e);
        }
    }
}
