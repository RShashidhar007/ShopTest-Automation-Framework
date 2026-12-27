package com.shoptest.pages;

import com.shoptest.utilities.Money;

import java.math.BigDecimal;

public final class ProductDetailsPage extends StorePage {
    public ProductDetailsPage() {
        super("back-to-products");
        wait.visible(test("inventory-item-name"));
    }

    public String name() {
        return text("inventory-item-name");
    }

    public String description() {
        return text("inventory-item-desc");
    }

    public BigDecimal price() {
        return Money.read(text("inventory-item-price"));
    }

    public ProductDetailsPage add() {
        click("add-to-cart");
        wait.visible(test("remove"));
        return this;
    }

    public ProductDetailsPage remove() {
        click("remove");
        wait.visible(test("add-to-cart"));
        return this;
    }

    public InventoryPage back() {
        click("back-to-products");
        return new InventoryPage();
    }
}
