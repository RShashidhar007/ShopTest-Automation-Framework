package com.shoptest.utilities;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class Money {
    private static final Pattern USD = Pattern.compile("\\$(\\d+\\.\\d{2})$");

    private Money() {}

    public static BigDecimal read(String value) {
        var match = USD.matcher(value);
        if (!match.find()) throw new AssertionError("Expected USD with two decimal places, got " + value);
        return new BigDecimal(match.group(1));
    }
}
