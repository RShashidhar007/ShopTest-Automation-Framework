package com.shoptest.tests;

import com.shoptest.base.BaseTest;
import com.shoptest.dataproviders.TestData;
import com.shoptest.utilities.Checks;
import java.util.List;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public final class E2ETests extends BaseTest {
    @Test(description = "E01 Sign in and buy the backpack from its details page",
            groups = {"e2e", "regression", "functional", "positive", "smoke", "integration"})
    public void singlePurchase() {
        var details = shop().details(BAG);
        assertEquals(details.name(), BAG);
        var review = review(details.add().cart().checkout());
        Checks.amount(review.total(), "32.39");
        assertEquals(review.finish().message(), "Thank you for your order!");
    }

    @Test(description = "E02 Combine two shopping visits in one order",
            groups = {"e2e", "regression", "functional", "positive", "integration"})
    public void multiPurchase() {
        var cart = cart(LIGHT).continueShopping().add(BAG).cart();
        var review = review(cart.checkout());
        Checks.sameItems(review.names(), List.of(LIGHT, BAG));
        Checks.amount(review.total(), "43.18");
        assertFalse(review.finish().home().hasBadge());
    }

    @Test(description = "E03 Exclude a removed item from the order and amount charged",
            groups = {"e2e", "regression", "functional", "positive", "integration"})
    public void removeThenPurchase() {
        var cart = cart(JACKET, ONESIE).remove(JACKET);
        var review = review(cart.checkout());
        assertEquals(review.names(), List.of(ONESIE));
        Checks.amount(review.total(), "8.63");
        assertEquals(review.finish().message(), "Thank you for your order!");
    }

    @Test(description = "E04 Sort by price and purchase the cheapest product",
            groups = {"e2e", "regression", "functional", "positive", "integration"})
    public void buyCheapest() {
        var list = shop().sort("lohi");
        String first = list.names().getFirst();
        assertEquals(first, ONESIE);
        var review = review(list.add(first).cart().checkout());
        assertEquals(review.names(), List.of(first));
        Checks.amount(review.subtotal(), "7.99");
        assertEquals(review.finish().title(), "Checkout: Complete!");
    }

    @Test(description = "E05 Log out after buying and sign back in to an empty basket",
            groups = {"e2e", "regression", "functional", "positive", "integration"})
    public void logoutAfterPurchase() {
        var done = overview(BOLT).finish();
        assertEquals(done.message(), "Thank you for your order!");
        var form = done.home().menu().logout();
        assertEquals(form.path(), "/");
        var account = TestData.STANDARD;
        assertTrue(form.login(account.username(), account.password()).cart().names().isEmpty());
    }
}
