package com.shoptest.utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Screenshots {
    private Screenshots() {}

    public static byte[] save(WebDriver driver, String name) throws IOException {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Path folder = Files.createDirectories(Path.of("screenshots"));
        Files.write(Files.createTempFile(folder, name + "-", ".png"), png);
        return png;
    }
}
