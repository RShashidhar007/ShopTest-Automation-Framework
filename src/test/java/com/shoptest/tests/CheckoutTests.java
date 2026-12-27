package com.shoptest.tests;

import com.shoptest.base.BaseTest;
import com.shoptest.dataproviders.TestData;
import com.shoptest.utilities.Checks;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public final class CheckoutTests extends BaseTest {
    @Test(description = "K01/K06 Accept complete delivery fields including the one-character boundary",
            groups = {"checkout", "regression", "functional", "positive", "boundary", "sanity", "data-driven"},
            dataProvider = "acceptedAddresses", dataProviderClass = TestData.class)
    public void acceptedDetails(TestData.Address row) {
        var overview = information(BAG).proceed(row.first(), row.last(), row.postal());
        assertEquals(overview.title(), "Checkout: Overview");
        assertEquals(overview.names(), List.of(BAG));
    }

    @Test(description = "K02-K05 Reject missing delivery fields in validation order",
            groups = {"checkout", "regression", "functional", "negative", "boundary", "data-driven"},
            dataProvider = "rejectedAddresses", dataProviderClass = TestData.class)
    public void requiredFields(TestData.Address row) {
        var form = information(BAG).submit(row.first(), row.last(), row.postal());
        assertEquals(form.error(), row.error(), row.id());
        assertEquals(form.path(), "/checkout-step-one.html");
        assertEquals(form.badge(), 1);
    }

    @Test(description = "K07 Return to a populated cart from the information form",
            groups = {"checkout", "regression", "functional", "positive", "sanity"})
    public void cancelInformation() {
        var cart = information(BOLT).cancel();
        assertEquals(cart.path(), "/cart.html");
        assertEquals(cart.names(), List.of(BOLT));
    }

    @Test(description = "K08 Return to the catalog with all selections after cancelling review",
            groups = {"checkout", "regression", "functional", "positive", "integration"})
    public void cancelReview() {
        var inventory = overview(LIGHT, BAG).cancel();
        assertEquals(inventory.path(), "/inventory.html");
        Checks.sameItems(inventory.cart().names(), List.of(LIGHT, BAG));
    }

    @Test(description = "K09 Sum the displayed line prices for a mixed basket",
            groups = {"checkout", "regression", "functional", "positive", "sanity"})
    public void lineSubtotal() {
        var overview = overview(BAG, LIGHT, RED);
        assertEquals(overview.prices().size(), 3);
        var sum = overview.prices().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(overview.subtotal(), sum);
        Checks.amount(sum, "55.97");
    }

    @Test(description = "K10 Calculate eight percent on the basket rounded to cents",
            groups = {"checkout", "regression", "functional", "positive", "smoke"})
    public void taxOnBasket() {
        var overview = overview(BAG, LIGHT);
        Checks.amount(overview.subtotal(), "39.98");
        var tax = overview.subtotal().multiply(new BigDecimal("0.08")).setScale(2, RoundingMode.HALF_UP);
        assertEquals(overview.tax(), tax);
    }

    @Test(description = "K11 Show subtotal, tax and total to the cent for jacket and onesie",
            groups = {"checkout", "regression", "functional", "positive"})
    public void grandTotal() {
        var overview = overview(JACKET, ONESIE);
        Checks.amount(overview.total(), "62.62");
        Checks.amount(overview.tax(), "4.64");
        Checks.amount(overview.subtotal(), "57.98");
        assertEquals(overview.total(), overview.subtotal().add(overview.tax()));
    }

    @Test(description = "K12 Show the order completion screen and dispatch message",
            groups = {"checkout", "regression", "functional", "positive", "smoke", "sanity"})
    public void orderConfirmation() {
        var confirmation = overview(BAG).finish();
        assertEquals(confirmation.title(), "Checkout: Complete!");
        assertEquals(confirmation.message(), "Thank you for your order!");
        assertEquals(confirmation.dispatch(), "Your order has been dispatched, and will arrive just as fast as the pony can get there!");
    }

    @Test(description = "K13 Return to a usable catalog after finishing checkout",
            groups = {"checkout", "regression", "functional", "positive"})
    public void backHome() {
        var page = overview(JACKET).finish().home();
        assertEquals(page.title(), "Products");
        assertEquals(page.action(JACKET), "Add to cart");
        Checks.sameItems(page.names(), TestData.names());
    }

    @Test(description = "K14 Clear every line and the badge after a successful order",
            groups = {"checkout", "regression", "functional", "positive", "integration"})
    public void resetCart() {
        var page = overview(BOLT, ONESIE).finish();
        assertFalse(page.hasBadge());
        assertTrue(page.home().cart().names().isEmpty());
    }

    @Test(description = "K15 Show the demo card and shipping method on review",
            groups = {"checkout", "regression", "functional", "positive"})
    public void deliveryAndPayment() {
        var overview = overview(RED);
        assertEquals(overview.payment(), "SauceCard #31337");
        assertEquals(overview.shipping(), "Free Pony Express Delivery!");
    }

    @Test(description = "K16 Dismiss validation and recover without losing the selection",
            groups = {"checkout", "regression", "functional", "positive", "sanity"})
    public void correctPostalCode() {
        var form = information(ONESIE).submit("Mae", "Tester", "");
        assertEquals(form.error(), "Error: Postal Code is required");
        form.dismissError();
        assertEquals(form.firstName(), "Mae");
        assertEquals(review(form).names(), List.of(ONESIE));
    }

    @Test(description = "K17 Review both shirts independently even though their prices match",
            groups = {"checkout", "regression", "functional", "positive"})
    public void samePriceLines() {
        var overview = overview(RED, BOLT);
        Checks.sameItems(overview.names(), List.of(BOLT, RED));
        Checks.amount(overview.subtotal(), "31.98");
    }

    @Test(description = "K18 Recalculate charges after cancelling and changing the cart",
            groups = {"checkout", "regression", "functional", "positive", "integration"})
    public void changeBeforePurchase() {
        var previous = overview(LIGHT, BAG);
        Checks.amount(previous.total(), "43.18");
        var updated = review(previous.cancel().cart().remove(LIGHT).checkout());
        Checks.amount(updated.subtotal(), "29.99");
        Checks.amount(updated.tax(), "2.40");
        Checks.amount(updated.total(), "32.39");
    }
}
