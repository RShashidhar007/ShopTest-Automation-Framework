package com.shoptest.utilities;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class ExcelReader {
    private ExcelReader() {}

    public static List<Map<String, String>> rows(String resource, String sheetName, List<String> columns) {
        try (var input = ExcelReader.class.getResourceAsStream(resource);
             var book = new XSSFWorkbook(Objects.requireNonNull(input, "Missing " + resource))) {
            var sheet = Objects.requireNonNull(book.getSheet(sheetName), "Missing sheet " + sheetName);
            var format = new DataFormatter(Locale.US);
            var header = sheet.getRow(0);
            for (int i = 0; i < columns.size(); i++) {
                if (!columns.get(i).equals(format.formatCellValue(header.getCell(i)))) {
                    throw new IllegalArgumentException(resource + " expected column " + columns.get(i));
                }
            }
            var ids = new HashSet<String>();
            var result = new ArrayList<Map<String, String>>();
            for (int n = 1; n <= sheet.getLastRowNum(); n++) {
                var row = sheet.getRow(n);
                if (row == null) continue;
                var values = new LinkedHashMap<String, String>();
                for (int i = 0; i < columns.size(); i++) {
                    values.put(columns.get(i), format.formatCellValue(row.getCell(i)));
                }
                String id = values.get(columns.getFirst());
                if (id.isBlank() || !ids.add(id)) {
                    throw new IllegalArgumentException(resource + " missing or duplicate key in row " + (n + 1));
                }
                result.add(Map.copyOf(values));
            }
            if (result.isEmpty()) throw new IllegalArgumentException("Empty dataset " + resource);
            return List.copyOf(result);
        } catch (IOException e) {
            throw new UncheckedIOException(resource, e);
        }
    }
}
