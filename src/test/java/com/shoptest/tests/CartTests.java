package com.shoptest.tests;

import com.shoptest.base.BaseTest;
import com.shoptest.dataproviders.TestData;
import com.shoptest.utilities.Checks;
import java.util.List;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public final class CartTests extends BaseTest {
    @Test(description = "C01 Add one product with quantity one",
            groups = {"cart", "regression", "functional", "positive", "smoke", "sanity"})
    public void singleItem() {
        var cart = cart(BAG);
        assertEquals(cart.names(), List.of(BAG));
        assertEquals(cart.quantities(), List.of("1"));
        assertEquals(cart.title(), "Your Cart");
    }

    @Test(description = "C02 Add three different products as separate lines",
            groups = {"cart", "regression", "functional", "positive"})
    public void multipleItems() {
        var cart = cart(BAG, JACKET, LIGHT);
        Checks.sameItems(cart.names(), List.of(BAG, JACKET, LIGHT));
        assertEquals(cart.quantities(), List.of("1", "1", "1"));
    }

    @Test(description = "C03 Remove one line without changing the other",
            groups = {"cart", "regression", "functional", "positive", "sanity"})
    public void removeOne() {
        var cart = cart(LIGHT, BAG).remove(LIGHT);
        assertEquals(cart.names(), List.of(BAG));
        assertEquals(cart.badge(), 1);
    }

    @Test(description = "C04 Remove two nonadjacent selections in succession",
            groups = {"cart", "regression", "functional", "positive"})
    public void removeSeveral() {
        var cart = cart(BOLT, RED, ONESIE).remove(BOLT, ONESIE);
        assertEquals(cart.names(), List.of(RED));
        Checks.amount(cart.price(RED), "15.99");
    }

    @Test(description = "C05 Update the badge for each catalog selection and removal",
            groups = {"cart", "regression", "functional", "positive", "sanity"})
    public void badgeTracksChanges() {
        var page = shop();
        assertFalse(page.hasBadge());
        assertEquals(page.add(BOLT).badge(), 1);
        assertEquals(page.add(RED).badge(), 2);
        assertEquals(page.remove(BOLT).badge(), 1);
    }

    @Test(description = "C06 Hide the badge and empty the cart after the final removal",
            groups = {"cart", "regression", "functional", "positive", "boundary"})
    public void lastRemoval() {
        var cart = cart(LIGHT).remove(LIGHT);
        assertTrue(cart.names().isEmpty());
        assertFalse(cart.hasBadge());
    }

    @Test(description = "C07 Keep the catalog price on the cart line",
            groups = {"cart", "regression", "functional", "positive", "integration"})
    public void preservePrice() {
        var inventory = shop();
        var price = inventory.price(JACKET);
        assertEquals(inventory.add(JACKET).cart().price(JACKET), price);
    }

    @Test(description = "C08 Carry the exact product name and description into the cart",
            groups = {"cart", "regression", "functional", "positive", "integration"})
    public void preserveDescription() {
        var inventory = shop();
        String description = inventory.description(RED);
        var cart = inventory.add(RED).cart();
        assertEquals(cart.names(), List.of(RED));
        assertEquals(cart.description(RED), description);
    }

    @Test(description = "C09 Return to products and add a second item",
            groups = {"cart", "regression", "functional", "positive"})
    public void continueShopping() {
        var inventory = cart(ONESIE).continueShopping();
        assertEquals(inventory.title(), "Products");
        Checks.sameItems(inventory.add(BOLT).cart().names(), List.of(ONESIE, BOLT));
    }

    @Test(description = "C10 Keep cart contents and count on refresh",
            groups = {"cart", "regression", "functional", "positive", "sanity"})
    public void cartRefresh() {
        var cart = cart(BAG, RED).refresh();
        Checks.sameItems(cart.names(), List.of(BAG, RED));
        assertEquals(cart.badge(), 2);
    }

    @Test(description = "C11 Keep an existing item while inspecting a different product",
            groups = {"cart", "regression", "functional", "positive"})
    public void cartNavigation() {
        var details = cart(BOLT).continueShopping().details(RED);
        assertEquals(details.badge(), 1);
        assertEquals(details.back().cart().names(), List.of(BOLT));
    }

    @Test(description = "C12 Add all six products exactly once",
            groups = {"cart", "regression", "functional", "positive", "boundary"})
    public void fullCatalog() {
        var cart = cart(TestData.names().toArray(String[]::new));
        assertEquals(cart.badge(), 6);
        Checks.sameItems(cart.names(), TestData.names());
    }

    @Test(description = "C13 Add directly from a detail page",
            groups = {"cart", "regression", "functional", "positive", "integration"})
    public void addFromDetails() {
        var details = shop().details(ONESIE).add();
        assertEquals(details.badge(), 1);
        assertEquals(details.cart().names(), List.of(ONESIE));
    }

    @Test(description = "C14 Remove a catalog selection from its detail page",
            groups = {"cart", "regression", "functional", "positive"})
    public void removeFromDetails() {
        var inventory = shop().add(LIGHT).details(LIGHT).remove().back();
        assertEquals(inventory.action(LIGHT), "Add to cart");
        assertTrue(inventory.cart().names().isEmpty());
    }

    @Test(description = "C15 Open matching details from a cart line",
            groups = {"cart", "regression", "functional", "positive"})
    public void cartDetails() {
        var details = cart(BAG, JACKET).details(JACKET);
        assertEquals(details.name(), JACKET);
        assertEquals(details.badge(), 2);
    }

    @Test(description = "C16 Restore a removed item without duplicate lines",
            groups = {"cart", "regression", "functional", "positive"})
    public void reAdd() {
        var cart = cart(BAG).remove(BAG).continueShopping().add(BAG).cart();
        assertEquals(cart.names(), List.of(BAG));
        assertEquals(cart.quantities(), List.of("1"));
    }
}
