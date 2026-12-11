package com.demo.framework.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public final class ScreenshotUtils {
    private ScreenshotUtils() {
    }

    public static byte[] capture(WebDriver driver, String name) throws IOException {
        byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Path directory = Path.of("target", "screenshots");
        Files.createDirectories(directory);
        Path destination = directory.resolve(name + "-" + UUID.randomUUID() + ".png");
        Files.copy(new java.io.ByteArrayInputStream(image), destination, StandardCopyOption.REPLACE_EXISTING);
        return image;
    }
}