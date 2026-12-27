package com.shoptest.utilities;

import com.shoptest.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

public final class Waits {
    private final WebDriverWait wait;

    public Waits(WebDriver driver) {
        wait = new WebDriverWait(driver, Config.timeout(), Duration.ofMillis(100));
        wait.ignoring(StaleElementReferenceException.class);
    }

    public WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public void gone(By by) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    public void click(By by) {
        // A menu can be visible while it is still sliding into the viewport.
        wait.withMessage("Cannot click " + by).until(driver -> {
            WebElement element = ExpectedConditions.elementToBeClickable(by).apply(driver);
            if (element == null) return false;
            try {
                element.click();
                return true;
            } catch (ElementClickInterceptedException moving) {
                return false;
            }
        });
    }

    public void until(String description, Function<WebDriver, Boolean> condition) {
        wait.withMessage(description).until(condition);
    }
}
