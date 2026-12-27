package com.shoptest.drivers;

import com.shoptest.config.Config;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;

public final class BrowserFactory {
    private BrowserFactory() {}

    public static WebDriver create() {
        boolean headless = Config.flag("headless");
        String binary = Config.get("binary");
        var prefs = Map.of("credentials_enable_service", false,
                "profile.password_manager_enabled", false, "profile.password_manager_leak_detection", false);
        WebDriver driver = switch (Config.get("browser").toLowerCase(Locale.ROOT)) {
            case "chrome" -> {
                var options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                if (!binary.isBlank()) options.setBinary(binary);
                options.setExperimentalOption("prefs", prefs);
                yield new ChromeDriver(options);
            }
            case "edge" -> {
                var options = new EdgeOptions();
                if (headless) options.addArguments("--headless=new");
                if (!binary.isBlank()) options.setBinary(binary);
                options.setExperimentalOption("prefs", prefs);
                yield new EdgeDriver(options);
            }
            case "firefox" -> {
                var options = new FirefoxOptions();
                if (headless) options.addArguments("-headless");
                if (!binary.isBlank()) options.setBinary(binary);
                yield new FirefoxDriver(options);
            }
            default -> throw new IllegalArgumentException("Use chrome, edge or firefox");
        };
        try {
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(40));
            driver.manage().window().setSize(new Dimension(1440, 1000));
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }
}
