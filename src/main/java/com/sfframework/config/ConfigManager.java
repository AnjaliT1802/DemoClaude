package com.sfframework.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static Properties properties = new Properties();

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("config.properties not found on classpath");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static void reload() {
        loadProperties();
    }

    public static String getProperty(String key, String defaultValue) {
        // Priority: System property > ENV variable > properties file
        String value = System.getProperty(key);
        if (value != null) return value;

        value = System.getenv(key.replace(".", "_").toUpperCase());
        if (value != null) return value;

        return properties.getProperty(key, defaultValue);
    }

    public static String getRequiredProperty(String key) {
        String value = getProperty(key, null);
        if (value == null || value.isEmpty()) {
            throw new RuntimeException("Required property not configured: " + key);
        }
        return value;
    }

    public static String getBaseUrl() {
        return getRequiredProperty("sf.base.url");
    }

    public static String getSfLoginUrl() {
        return getRequiredProperty("sf.login.url");
    }

    public static String getSfUsername() {
        return getRequiredProperty("sf.username");
    }

    public static String getSfPassword() {
        // Never log this value
        return getRequiredProperty("sf.password");
    }

    public static String getSfSecurityToken() {
        // Never log this value
        return getRequiredProperty("sf.security.token");
    }

    public static String getSfApiVersion() {
        return getProperty("sf.api.version", "v59.0");
    }

    public static String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public static String getEnvironment() {
        return getProperty("env", "qa");
    }

    public static int getLightningWait() {
        return Integer.parseInt(getProperty("sf.lightning.wait", "5"));
    }

    public static int getToastWait() {
        return Integer.parseInt(getProperty("sf.toast.wait", "10"));
    }

    public static int getExplicitWait() {
        return Integer.parseInt(getProperty("explicit.wait", "30"));
    }

    public static int getPageLoadTimeout() {
        return Integer.parseInt(getProperty("page.load.timeout", "60"));
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless", "false"));
    }

    public static String getScreenshotDir() {
        return getProperty("screenshot.dir", "target/screenshots");
    }
}
