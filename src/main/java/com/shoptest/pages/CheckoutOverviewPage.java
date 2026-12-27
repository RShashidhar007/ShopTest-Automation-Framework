package com.shoptest.pages;

import com.shoptest.utilities.Money;

import java.math.BigDecimal;

public final class CheckoutOverviewPage extends ItemListPage {
    public CheckoutOverviewPage() {
        super("checkout-summary-container");
    }

    public BigDecimal subtotal() {
        return Money.read(text("subtotal-label"));
    }

    public BigDecimal tax() {
        return Money.read(text("tax-label"));
    }

    public BigDecimal total() {
        return Money.read(text("total-label"));
    }

    public String payment() {
        return text("payment-info-value");
    }

    public String shipping() {
        return text("shipping-info-value");
    }

    public InventoryPage cancel() {
        click("cancel");
        return new InventoryPage();
    }

    public CheckoutCompletePage finish() {
        click("finish");
        return new CheckoutCompletePage();
    }
}
