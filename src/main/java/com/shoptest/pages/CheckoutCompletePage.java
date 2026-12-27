package com.shoptest.pages;

public final class CheckoutCompletePage extends StorePage {
    public CheckoutCompletePage() {
        super("checkout-complete-container");
    }

    public String message() {
        return text("complete-header");
    }

    public String dispatch() {
        return text("complete-text");
    }

    public InventoryPage home() {
        click("back-to-products");
        return new InventoryPage();
    }
}
