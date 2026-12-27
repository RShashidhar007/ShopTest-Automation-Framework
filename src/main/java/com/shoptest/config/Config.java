package com.shoptest.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = load();

    private Config() {}

    private static Properties load() {
        var values = new Properties();
        try (var input = Config.class.getResourceAsStream("/config/config.properties")) {
            values.load(Objects.requireNonNull(input, "Missing config/config.properties"));
            return values;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String get(String key) {
        String envKey = "SHOPTEST_" + key.toUpperCase(Locale.ROOT).replace('.', '_');
        String value = System.getProperty(key, System.getenv(envKey));
        return Objects.requireNonNullElseGet(value, () -> DEFAULTS.getProperty(key)).trim();
    }

    public static boolean flag(String key) {
        return switch (get(key).toLowerCase(Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(key + " must be true or false");
        };
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Integer.parseInt(get("timeout")));
    }
}
