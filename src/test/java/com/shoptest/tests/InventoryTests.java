package com.shoptest.tests;

import com.shoptest.base.BaseTest;
import com.shoptest.dataproviders.TestData;
import com.shoptest.utilities.Checks;
import java.math.BigDecimal;
import java.util.Comparator;
import org.testng.annotations.Test;

import static com.shoptest.dataproviders.TestData.PRODUCTS;
import static org.testng.Assert.*;

public final class InventoryTests extends BaseTest {
    @Test(description = "I01 Show all six catalog names exactly once",
            groups = {"inventory", "regression", "functional", "positive", "smoke", "sanity"})
    public void catalogContents() {
        var names = shop().names();
        assertEquals(names.size(), 6);
        Checks.sameItems(names, TestData.names());
    }

    @Test(description = "I02 Match each price to its product in the workbook",
            groups = {"inventory", "regression", "functional", "positive", "data-driven"})
    public void catalogPrices() {
        var inventory = shop();
        for (var product : PRODUCTS) {
            assertEquals(inventory.price(product.name()), product.price(), product.name());
        }
    }

    @Test(description = "I03 Associate the correct description with every item",
            groups = {"inventory", "regression", "functional", "positive", "data-driven"})
    public void catalogDescriptions() {
        var inventory = shop();
        for (var product : PRODUCTS) {
            assertTrue(inventory.description(product.name()).contains(product.fragment()), product.name());
        }
    }

    @Test(description = "I04 Load a distinct visible image for each product",
            groups = {"inventory", "regression", "functional", "positive"})
    public void catalogImages() {
        var sources = shop().loadedImageSources();
        assertEquals(sources.size(), PRODUCTS.size());
        assertEquals(sources.stream().distinct().count(), (long) PRODUCTS.size());
    }

    @Test(description = "I05 Preserve name, description and price on the details page",
            groups = {"inventory", "regression", "functional", "positive", "sanity", "integration"})
    public void titleOpensDetails() {
        var inventory = shop();
        String description = inventory.description(BAG);
        var price = inventory.price(BAG);
        var details = inventory.details(BAG);
        assertEquals(details.path(), "/inventory-item.html");
        assertEquals(details.name(), BAG);
        assertEquals(details.price(), price);
        assertEquals(details.description(), description);
    }

    @Test(description = "I06 Return from a detail page to the full list",
            groups = {"inventory", "regression", "functional", "positive"})
    public void backToList() {
        var inventory = shop().details(JACKET).back();
        assertEquals(inventory.title(), "Products");
        Checks.sameItems(inventory.names(), TestData.names());
    }

    @Test(description = "I07 Restore ascending names after reversing the list",
            groups = {"inventory", "regression", "functional", "positive"})
    public void ascendingNames() {
        var inventory = shop().sort("za").sort("az");
        var expected = TestData.names().stream().sorted().toList();
        assertEquals(inventory.names(), expected);
        assertEquals(inventory.selectedSort(), "Name (A to Z)");
    }

    @Test(description = "I08 Order all names from Z to A",
            groups = {"inventory", "regression", "functional", "positive"})
    public void descendingNames() {
        var inventory = shop().sort("za");
        var expected = TestData.names().stream().sorted(Comparator.reverseOrder()).toList();
        assertEquals(inventory.names(), expected);
        assertEquals(inventory.selectedSort(), "Name (Z to A)");
    }

    @Test(description = "I09 Sort numeric prices lowest first",
            groups = {"inventory", "regression", "functional", "positive", "sanity"})
    public void ascendingPrices() {
        var inventory = shop().sort("lohi");
        var expected = PRODUCTS.stream().map(TestData.Product::price).sorted().toList();
        assertEquals(inventory.prices(), expected);
        assertEquals(inventory.selectedSort(), "Price (low to high)");
    }

    @Test(description = "I10 Sort numeric prices highest first",
            groups = {"inventory", "regression", "functional", "positive"})
    public void descendingPrices() {
        var inventory = shop().sort("hilo");
        var expected = PRODUCTS.stream().map(TestData.Product::price).sorted(Comparator.reverseOrder()).toList();
        assertEquals(inventory.prices(), expected);
        assertEquals(inventory.selectedSort(), "Price (high to low)");
    }

    @Test(description = "I11 Open the correct product using its thumbnail",
            groups = {"inventory", "regression", "functional", "positive"})
    public void imageOpensDetails() {
        var details = shop().openImage(LIGHT);
        assertEquals(details.name(), LIGHT);
        Checks.amount(details.price(), "9.99");
    }

    @Test(description = "I12 Keep the two different shirts when prices tie",
            groups = {"inventory", "regression", "functional", "positive"})
    public void equalPrices() {
        var inventory = shop().sort("lohi");
        assertEquals(inventory.price(RED), new BigDecimal("15.99"));
        assertEquals(inventory.price(BOLT), inventory.price(RED));
        assertNotEquals(inventory.description(RED), inventory.description(BOLT));
    }

    @Test(description = "I13 Preserve the selected product through a sort change",
            groups = {"inventory", "regression", "functional", "positive", "integration"})
    public void selectionSurvivesSort() {
        var inventory = shop().add(ONESIE).sort("hilo");
        assertEquals(inventory.action(ONESIE), "Remove");
        assertEquals(inventory.action(JACKET), "Add to cart");
        assertEquals(inventory.badge(), 1);
    }
}
