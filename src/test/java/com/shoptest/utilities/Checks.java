package com.shoptest.utilities;

import org.testng.Assert;

import java.math.BigDecimal;
import java.util.List;

public final class Checks {
    private Checks() {}

    public static void sameItems(List<String> actual, List<String> expected) {
        Assert.assertEquals(actual.stream().sorted().toList(), expected.stream().sorted().toList(),
                "Product names including multiplicity");
    }

    public static void amount(BigDecimal actual, String expected) {
        Assert.assertEquals(actual, new BigDecimal(expected), "USD amount including cents");
    }
}
