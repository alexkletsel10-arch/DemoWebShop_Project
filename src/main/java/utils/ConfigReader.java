package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads environment settings from src/test/resources/config/{env}.properties.
 * The environment is chosen with -Denv=dev|staging|prod (default: dev).
 * Any key can be overridden with a system property of the same name, e.g. -Dbrowser=firefox.
 */
public final class ConfigReader {

    private static final String DEFAULT_ENV = "dev";
    private static final String ENV = System.getProperty("env", DEFAULT_ENV).trim().toLowerCase();
    private static final Properties PROPERTIES = load(ENV);

    private ConfigReader() {
    }

    private static Properties load(String env) {
        String path = "config/" + env + ".properties";
        Properties props = new Properties();
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Config file not found on classpath: " + path
                        + ". Use -Denv=dev|staging|prod");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config file: " + path, e);
        }
        return props;
    }

    public static String getEnv() {
        return ENV;
    }

    public static String get(String key) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing config key '" + key + "' for env '" + ENV + "'");
        }
        return value.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static String getBrowser() {
        return get("browser").toLowerCase();
    }
}
