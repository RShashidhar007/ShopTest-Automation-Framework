package com.shoptest.pages;

import com.shoptest.reporting.Steps;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public final class InventoryPage extends ItemListPage {
    private static final By SORT = test("product-sort-container");
    private static final By IMAGES = By.cssSelector("[data-test='inventory-item'] img");

    public InventoryPage() {
        super("inventory-list");
        wait.visible(test("inventory-item-name"));
    }

    public InventoryPage add(String... names) {
        for (String name : names) {
            click("add-to-cart-" + slug(name));
            wait.visible(test("remove-" + slug(name)));
        }
        return this;
    }

    public InventoryPage remove(String name) {
        click("remove-" + slug(name));
        wait.visible(test("add-to-cart-" + slug(name)));
        return this;
    }

    public String action(String name) {
        return item(name).findElement(By.tagName("button")).getText();
    }

    public InventoryPage sort(String order) {
        Steps.run("Sort products by " + order, () -> new Select(wait.visible(SORT)).selectByValue(order));
        wait.until("Sort selection " + order, d -> order.equals(d.findElement(SORT).getDomProperty("value")));
        return this;
    }

    public String selectedSort() {
        return new Select(wait.visible(SORT)).getFirstSelectedOption().getText();
    }

    public List<String> loadedImageSources() {
        wait.until("Wait for visible product images to decode", d -> d.findElements(IMAGES).stream()
                .allMatch(img -> img.isDisplayed() && Integer.parseInt(img.getDomProperty("naturalWidth")) > 0));
        return driver.findElements(IMAGES).stream().map(img -> img.getDomProperty("src")).toList();
    }

    public ProductDetailsPage openImage(String name) {
        Steps.run("Open image for " + name, () -> item(name).findElement(By.tagName("img")).click());
        return new ProductDetailsPage();
    }

    public InventoryPage refresh() {
        Steps.run("Refresh inventory", () -> driver.navigate().refresh());
        return new InventoryPage();
    }
}
