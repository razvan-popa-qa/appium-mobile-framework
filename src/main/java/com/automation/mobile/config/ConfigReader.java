package com.automation.mobile.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads framework settings.
 *
 * Settings are looked up in this order; the first one found wins:
 *  1. A JVM system property:   mvn test -Dplatform=android -DdeviceName=Pixel_8
 *  2. An environment variable: the key in upper case with dots as underscores,
 *                              e.g. APPIUM_SERVER_URL for "appium.server.url" (handy in CI)
 *  3. The platform's file:     src/test/resources/android.properties or ios.properties
 *  4. The shared file:         src/test/resources/config.properties
 *
 * So the files hold sensible defaults, and anything can be overridden for one run
 * without editing them.
 */
public final class ConfigReader {

    private static final Properties PROPERTIES = load();

    private ConfigReader() {
        // Utility class: only static methods, never instantiated.
    }

    private static Properties load() {
        Properties props = new Properties();
        loadFile(props, "config.properties", true);
        // The platform file is loaded on top, so its values replace shared ones with the same key.
        String platform = lookup(props, "platform");
        loadFile(props, Platform.from(platform).name().toLowerCase() + ".properties", true);
        return props;
    }

    private static void loadFile(Properties props, String fileName, boolean required) {
        // Files in src/test/resources end up on the classpath, so they are read from there.
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in == null) {
                if (required) {
                    throw new IllegalStateException("Config file not found on the classpath: " + fileName);
                }
                return;
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config file " + fileName, e);
        }
    }

    private static String lookup(Properties props, String key) {
        String fromSystem = System.getProperty(key);
        if (notBlank(fromSystem)) {
            return fromSystem.trim();
        }
        String fromEnv = System.getenv(key.toUpperCase().replace('.', '_'));
        if (notBlank(fromEnv)) {
            return fromEnv.trim();
        }
        String fromFile = props.getProperty(key);
        return notBlank(fromFile) ? fromFile.trim() : null;
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    /** A setting that must exist. Fails fast with a clear message if it is missing. */
    public static String get(String key) {
        String value = lookup(PROPERTIES, key);
        if (value == null) {
            throw new IllegalStateException("Missing required setting '" + key + "'");
        }
        return value;
    }

    /** A setting that may be empty, e.g. a device UDID that is only needed with several devices. */
    public static String getOptional(String key) {
        return lookup(PROPERTIES, key);
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    /** The platform for this run. */
    public static Platform platform() {
        return Platform.from(get("platform"));
    }
}
