package com.shoptest.pages;

import com.shoptest.reporting.Steps;

public final class CheckoutInformationPage extends StorePage {
    public CheckoutInformationPage() {
        super("checkout-info-container");
    }

    public CheckoutInformationPage submit(String first, String last, String postal) {
        Steps.run("Enter synthetic delivery information", () -> {
            fill("firstName", first);
            fill("lastName", last);
            fill("postalCode", postal);
        });
        click("continue");
        return this;
    }

    public CheckoutOverviewPage proceed(String first, String last, String postal) {
        submit(first, last, postal);
        return new CheckoutOverviewPage();
    }

    public String error() {
        return text("error");
    }

    public void dismissError() {
        click("error-button");
        wait.gone(test("error"));
    }

    public String firstName() {
        return wait.visible(test("firstName")).getDomProperty("value");
    }

    public CartPage cancel() {
        click("cancel");
        return new CartPage();
    }
}
