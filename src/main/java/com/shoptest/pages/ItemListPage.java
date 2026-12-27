package com.shoptest.pages;

import com.shoptest.reporting.Steps;
import com.shoptest.utilities.Money;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public abstract class ItemListPage extends StorePage {
    protected ItemListPage(String marker) {
        super(marker);
    }

    protected static String slug(String name) {
        return name.toLowerCase(Locale.ROOT).replace(' ', '-');
    }

    protected WebElement item(String name) {
        return driver.findElements(test("inventory-item")).stream()
                .filter(row -> row.findElement(test("inventory-item-name")).getText().equals(name))
                .findFirst().orElseThrow(() -> new IllegalStateException("No item named " + name));
    }

    protected List<String> values(String key) {
        return driver.findElements(test(key)).stream().map(WebElement::getText).toList();
    }

    public List<String> names() {
        return values("inventory-item-name");
    }

    public List<BigDecimal> prices() {
        return values("inventory-item-price").stream().map(Money::read).toList();
    }

    public BigDecimal price(String name) {
        return Money.read(item(name).findElement(test("inventory-item-price")).getText());
    }

    public String description(String name) {
        return item(name).findElement(test("inventory-item-desc")).getText();
    }

    public ProductDetailsPage details(String name) {
        Steps.run("Open " + name,
                () -> item(name).findElement(test("inventory-item-name")).click());
        return new ProductDetailsPage();
    }
}
