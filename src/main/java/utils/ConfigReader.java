package utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader loads key/value pairs from {@code config.properties} found on
 * the classpath.  Values can be overridden at runtime by passing JVM system
 * properties (e.g. {@code -Dbrowser=firefox}).
 *
 * <pre>
 *   String url     = ConfigReader.get("base.url");
 *   String browser = ConfigReader.get("browser", "chrome");
 * </pre>
 */
public class ConfigReader {

    private static final Logger log = LoggerFactory.getLogger(ConfigReader.class);
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    private ConfigReader() {
        // Utility class — prevent instantiation
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Returns the value for the given key.  JVM system properties take
     * precedence over {@code config.properties}.
     *
     * @param key property key
     * @return property value
     * @throws RuntimeException if the key is absent from both sources
     */
    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            log.debug("Key '{}' resolved from JVM system property: '{}'", key, systemValue);
            return systemValue;
        }

        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException(
                "Required property '" + key + "' not found in " + CONFIG_FILE
                    + " and was not set as a JVM system property.");
        }
        log.debug("Key '{}' resolved from config file: '{}'", key, value);
        return value;
    }

    /**
     * Returns the value for the given key, or {@code defaultValue} if not found.
     *
     * @param key          property key
     * @param defaultValue fallback value
     * @return property value or defaultValue
     */
    public static String get(String key, String defaultValue) {
        try {
            return get(key);
        } catch (RuntimeException e) {
            log.debug("Key '{}' not found; using default: '{}'", key, defaultValue);
            return defaultValue;
        }
    }

    /**
     * Convenience method: returns a property parsed as a boolean.
     *
     * @param key property key
     * @return boolean value
     */
    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /**
     * Convenience method: returns a property parsed as a boolean with fallback.
     *
     * @param key          property key
     * @param defaultValue fallback value
     * @return boolean value
     */
    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    /**
     * Convenience method: returns a property parsed as an integer.
     *
     * @param key property key
     * @return integer value
     */
    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static void loadProperties() {
        try (InputStream is = ConfigReader.class.getClassLoader()
                                               .getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new RuntimeException(
                    CONFIG_FILE + " not found on the classpath. "
                        + "Ensure it exists under src/main/resources/.");
            }
            properties.load(is);
            log.info("Configuration loaded from '{}'.", CONFIG_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + CONFIG_FILE, e);
        }
    }
}
