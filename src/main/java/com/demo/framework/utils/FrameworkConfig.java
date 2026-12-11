package com.demo.framework.utils;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Locale;
import java.util.Properties;

public final class FrameworkConfig {
    private static final Properties PROPERTIES = loadProperties();

    private FrameworkConfig() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = FrameworkConfig.class.getClassLoader().getResourceAsStream("framework.properties")) {
            if (input == null) {
                throw new IllegalStateException("framework.properties was not found on the classpath");
            }
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    public static String getEnvironment() {
        return firstValue("test.env", "TEST_ENV", "environment").toUpperCase(Locale.ROOT);
    }

    public static String getEnvironmentValue(String name) {
        String value = getOptionalEnvironmentValue(name);
        if (value.isBlank()) {
            throw new IllegalStateException("Missing configuration value: "
                    + getEnvironment().toLowerCase(Locale.ROOT) + "." + name);
        }
        return value;
    }

    public static String getOptionalEnvironmentValue(String name) {
        String key = getEnvironment().toLowerCase(Locale.ROOT) + "." + name;
        String envName = (getEnvironment() + "_" + toEnvironmentKey(name)).toUpperCase(Locale.ROOT);
        return firstValue(key, envName, key);
    }

    public static String getSetting(String name) {
        return firstValue(name, toEnvironmentKey(name).toUpperCase(Locale.ROOT), name);
    }

    public static boolean getBooleanSetting(String name) {
        return Boolean.parseBoolean(getSetting(name));
    }

    public static int getIntSetting(String name) {
        return Integer.parseInt(getSetting(name));
    }

    public static Duration getImplicitWait() {
        return Duration.ofSeconds(getIntSetting("wait.implicit.seconds"));
    }

    public static Duration getExplicitWait() {
        return Duration.ofSeconds(getIntSetting("wait.explicit.seconds"));
    }

    public static Duration getFluentWait() {
        return Duration.ofSeconds(getIntSetting("wait.fluent.seconds"));
    }

    public static Duration getPollingInterval() {
        return Duration.ofMillis(getIntSetting("wait.polling.milliseconds"));
    }

    private static String firstValue(String systemProperty, String environmentVariable, String propertyFileKey) {
        String value = System.getProperty(systemProperty);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentVariable);
        }
        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty(propertyFileKey, "");
        }
        return value.trim();
    }

    private static String toEnvironmentKey(String name) {
        return name.replaceAll("([a-z])([A-Z])", "$1_$2").replace('.', '_');
    }
}