package com.shoptest.pages;

import com.shoptest.base.BasePage;
import com.shoptest.reporting.Steps;
import org.openqa.selenium.Keys;

public final class LoginPage extends BasePage {
    public LoginPage() {
        super("login-button");
    }

    public LoginPage enter(String username, String password) {
        Steps.run("Enter demo credentials", () -> {
            fill("username", username);
            fill("password", password);
        });
        return this;
    }

    public LoginPage submit() {
        click("login-button");
        return this;
    }

    public InventoryPage login(String username, String password) {
        enter(username, password).submit();
        return new InventoryPage();
    }

    public InventoryPage pressEnter() {
        Steps.run("Submit with Enter", () -> wait.visible(test("password")).sendKeys(Keys.ENTER));
        return new InventoryPage();
    }

    public String username() {
        return wait.visible(test("username")).getDomProperty("value");
    }

    public String passwordType() {
        return wait.visible(test("password")).getDomProperty("type");
    }

    public String error() {
        return text("error");
    }

    public boolean hasError() {
        return !driver.findElements(test("error")).isEmpty();
    }

    public void dismissError() {
        click("error-button");
        wait.gone(test("error"));
    }
}
