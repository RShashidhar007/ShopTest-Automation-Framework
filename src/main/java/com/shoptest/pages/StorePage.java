package com.shoptest.pages;

import com.shoptest.base.BasePage;

public abstract class StorePage extends BasePage {
    protected StorePage(String marker) {
        super(marker);
    }

    public String title() {
        return text("title");
    }

    public int badge() {
        return hasBadge() ? Integer.parseInt(text("shopping-cart-badge")) : 0;
    }

    public boolean hasBadge() {
        return !driver.findElements(test("shopping-cart-badge")).isEmpty();
    }

    public CartPage cart() {
        click("shopping-cart-link");
        return new CartPage();
    }

    public NavigationMenuPage menu() {
        return new NavigationMenuPage().open();
    }
}
