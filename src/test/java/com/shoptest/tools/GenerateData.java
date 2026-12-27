package com.shoptest.tools;

import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Regenerate the three synthetic fixtures with Apache POI. Public sandbox credentials only. */
public final class GenerateData {
    private GenerateData() {}

    public static void main(String[] args) throws IOException {
        write("Login", new int[]{14, 26, 22, 75}, new Object[][]{
                {"ID", "Username", "Password", "Error"},
                {"L01", "standard_user", "secret_sauce", ""},
                {"L02", "shoptest_unknown", "secret_sauce", "Epic sadface: Username and password do not match any user in this service"},
                {"L03", "standard_user", "incorrect", "Epic sadface: Username and password do not match any user in this service"},
                {"L04", "shoptest_unknown", "incorrect", "Epic sadface: Username and password do not match any user in this service"},
                {"L05", "", "secret_sauce", "Epic sadface: Username is required"},
                {"L06", "standard_user", "", "Epic sadface: Password is required"},
                {"L07", "", "", "Epic sadface: Username is required"},
                {"L08", "locked_out_user", "secret_sauce", "Epic sadface: Sorry, this user has been locked out."}
        });
        write("Checkout", new int[]{14, 20, 20, 16, 44}, new Object[][]{
                {"ID", "First", "Last", "Postal", "Error"},
                {"K01", "Mae", "Tester", "00123", ""},
                {"K02", "", "Tester", "00123", "Error: First Name is required"},
                {"K03", "Mae", "", "00123", "Error: Last Name is required"},
                {"K04", "Mae", "Tester", "", "Error: Postal Code is required"},
                {"K05", "", "", "", "Error: First Name is required"},
                {"K06", "I", "Q", "0", ""}
        });
        write("Product", new int[]{18, 44, 14, 32}, new Object[][]{
                {"Key", "Name", "Price", "Description fragment"},
                {"backpack", "Sauce Labs Backpack", 29.99, "Sly Pack"},
                {"light", "Sauce Labs Bike Light", 9.99, "3 lighting modes"},
                {"bolt", "Sauce Labs Bolt T-Shirt", 15.99, "heather gray"},
                {"jacket", "Sauce Labs Fleece Jacket", 49.99, "quarter-zip"},
                {"onesie", "Sauce Labs Onesie", 7.99, "3-snap"},
                {"red", "Test.allTheThings() T-Shirt (Red)", 15.99, "Super-soft"}
        });
    }

    private static void write(String name, int[] widths, Object[][] values) throws IOException {
        var dir = Files.createDirectories(Path.of("src/test/resources/testdata"));
        try (var book = new XSSFWorkbook()) {
            var sheet = book.createSheet(name);
            sheet.createFreezePane(1, 1);
            var header = book.createCellStyle();
            var font = book.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.DARK_TEAL.getIndex());
            header.setFont(font);
            header.setFillForegroundColor(IndexedColors.LIGHT_TURQUOISE.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            var price = book.createCellStyle();
            price.setDataFormat(book.createDataFormat().getFormat("0.00"));
            for (int r = 0; r < values.length; r++) {
                var row = sheet.createRow(r);
                row.setHeightInPoints(r == 0 ? 26 : 21);
                for (int c = 0; c < widths.length; c++) {
                    var cell = row.createCell(c);
                    if (values[r][c] instanceof Double amount) {
                        cell.setCellValue(amount);
                        cell.setCellStyle(price);
                    } else {
                        cell.setCellValue((String) values[r][c]);
                    }
                    if (r == 0) {
                        cell.setCellStyle(header);
                        sheet.setColumnWidth(c, widths[c] * 256);
                    }
                }
            }
            sheet.setAutoFilter(new CellRangeAddress(0, values.length - 1, 0, widths.length - 1));
            try (var out = Files.newOutputStream(dir.resolve(name + "Data.xlsx"))) {
                book.write(out);
            }
        }
    }
}
