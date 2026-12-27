package com.shoptest.pages;

import com.shoptest.reporting.Steps;

import java.util.List;

public final class CartPage extends ItemListPage {
    public CartPage() {
        super("cart-contents-container");
    }

    public CartPage remove(String... names) {
        for (String name : names) {
            click("remove-" + slug(name));
            wait.gone(test("remove-" + slug(name)));
        }
        return this;
    }

    public List<String> quantities() {
        return values("item-quantity");
    }

    public InventoryPage continueShopping() {
        click("continue-shopping");
        return new InventoryPage();
    }

    public CheckoutInformationPage checkout() {
        click("checkout");
        return new CheckoutInformationPage();
    }

    public CartPage refresh() {
        Steps.run("Refresh cart", () -> driver.navigate().refresh());
        return new CartPage();
    }
}
