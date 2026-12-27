package com.shoptest.drivers;

import org.openqa.selenium.WebDriver;

import java.util.Objects;

public final class DriverFactory {
    private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();

    private DriverFactory() {}

    public static void start() {
        if (CURRENT.get() != null) throw new IllegalStateException("Browser already running on this thread");
        CURRENT.set(BrowserFactory.create());
    }

    public static WebDriver get() {
        return Objects.requireNonNull(CURRENT.get(), "No active browser on this thread");
    }

    public static boolean active() {
        return CURRENT.get() != null;
    }

    public static void quit() {
        try {
            if (active()) get().quit();
        } finally {
            CURRENT.remove();
        }
    }
}
