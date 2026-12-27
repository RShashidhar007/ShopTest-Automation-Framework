package com.shoptest.pages;

import com.shoptest.base.BasePage;
import com.shoptest.reporting.Steps;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public final class NavigationMenuPage extends BasePage {
    private static final By LOGOUT = test("logout-sidebar-link");

    NavigationMenuPage() {
        super("header-container");
    }

    NavigationMenuPage open() {
        Steps.run("Open navigation menu", () -> wait.click(By.id("react-burger-menu-btn")));
        wait.visible(LOGOUT);
        return this;
    }

    public boolean isOpen() {
        return driver.findElements(LOGOUT).stream().anyMatch(WebElement::isDisplayed);
    }

    public String resetLabel() {
        return text("reset-sidebar-link");
    }

    public void close() {
        Steps.run("Close navigation menu", () -> wait.click(By.id("react-burger-cross-btn")));
        wait.gone(LOGOUT);
    }

    public LoginPage logout() {
        click("logout-sidebar-link");
        return new LoginPage();
    }

    public InventoryPage allItems() {
        click("inventory-sidebar-link");
        return new InventoryPage();
    }

    public void reset() {
        click("reset-sidebar-link");
        wait.gone(test("shopping-cart-badge"));
    }
}
