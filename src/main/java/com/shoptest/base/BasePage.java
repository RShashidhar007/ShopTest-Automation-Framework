package com.shoptest.base;

import com.shoptest.drivers.DriverFactory;
import com.shoptest.reporting.Steps;
import com.shoptest.utilities.Waits;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.net.URI;

public abstract class BasePage {
    protected final WebDriver driver = DriverFactory.get();
    protected final Waits wait = new Waits(driver);

    protected BasePage(String marker) {
        wait.visible(test(marker));
    }

    protected static By test(String key) {
        return By.cssSelector("[data-test='" + key + "']");
    }

    protected String text(String key) {
        return wait.visible(test(key)).getText();
    }

    protected void click(String key) {
        Steps.run("Click " + key.replace('-', ' '), () -> wait.click(test(key)));
    }

    protected void fill(String key, String value) {
        var field = wait.visible(test(key));
        field.clear();
        if (!value.isEmpty()) field.sendKeys(value);
    }

    public String path() {
        return URI.create(driver.getCurrentUrl()).getPath();
    }
}
