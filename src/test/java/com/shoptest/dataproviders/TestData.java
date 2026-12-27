package com.shoptest.dataproviders;

import com.shoptest.utilities.ExcelReader;
import org.testng.annotations.DataProvider;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;

public final class TestData {
    public record Login(String id, String username, String password, String error) {
        public String scenario() {
            if (username.isEmpty()) return password.isEmpty() ? "Leave both credentials empty" : "Omit username";
            if (password.isEmpty()) return "Omit password";
            if (username.equals("locked_out_user")) return "Reject the locked demo account";
            if (username.equals(STANDARD.username())) return "Reject an incorrect password";
            if (password.equals(STANDARD.password())) return "Reject an unknown username";
            return "Reject two invalid credentials";
        }

        @Override public String toString() { return id; }
    }

    public record Address(String id, String first, String last, String postal, String error) {
        public String scenario() {
            if (first.isEmpty() && last.isEmpty() && postal.isEmpty()) return "Leave all checkout fields blank";
            if (first.isEmpty()) return "Omit first name";
            if (last.isEmpty()) return "Omit last name";
            if (postal.isEmpty()) return "Omit postal code";
            if (first.length() == 1 && last.length() == 1 && postal.length() == 1) {
                return "Continue with one character in each delivery field";
            }
            return "Continue with complete delivery information";
        }

        @Override public String toString() { return id; }
    }

    public record Product(String key, String name, BigDecimal price, String fragment) {}

    private static final List<Login> LOGINS = ExcelReader.rows("/testdata/LoginData.xlsx", "Login",
            List.of("ID", "Username", "Password", "Error")).stream()
            .map(r -> new Login(r.get("ID"), r.get("Username"), r.get("Password"), r.get("Error"))).toList();

    private static final List<Address> ADDRESSES = ExcelReader.rows("/testdata/CheckoutData.xlsx", "Checkout",
            List.of("ID", "First", "Last", "Postal", "Error")).stream()
            .map(r -> new Address(r.get("ID"), r.get("First"), r.get("Last"), r.get("Postal"), r.get("Error"))).toList();

    public static final List<Product> PRODUCTS = ExcelReader.rows("/testdata/ProductData.xlsx", "Product",
            List.of("Key", "Name", "Price", "Description fragment")).stream()
            .map(r -> new Product(r.get("Key"), r.get("Name"), new BigDecimal(r.get("Price")),
                    r.get("Description fragment"))).toList();

    public static final Login STANDARD = LOGINS.stream().filter(l -> l.id().equals("L01")).findFirst().orElseThrow();
    public static final Address VALID = ADDRESSES.stream().filter(a -> a.id().equals("K01")).findFirst().orElseThrow();

    private TestData() {}

    public static String name(String key) {
        return PRODUCTS.stream().filter(p -> p.key().equals(key)).findFirst().orElseThrow().name();
    }

    public static List<String> names() {
        return PRODUCTS.stream().map(Product::name).toList();
    }

    private static <T> Object[][] matching(List<T> rows, Predicate<T> condition) {
        var data = rows.stream().filter(condition).map(row -> new Object[]{row}).toArray(Object[][]::new);
        if (data.length == 0) throw new IllegalArgumentException("No matching fixture rows");
        return data;
    }

    @DataProvider
    public static Object[][] rejectedLogins() {
        return matching(LOGINS, row -> !row.error().isBlank());
    }

    @DataProvider
    public static Object[][] rejectedAddresses() {
        return matching(ADDRESSES, row -> !row.error().isBlank());
    }

    @DataProvider
    public static Object[][] acceptedAddresses() {
        return matching(ADDRESSES, row -> row.error().isBlank());
    }
}
