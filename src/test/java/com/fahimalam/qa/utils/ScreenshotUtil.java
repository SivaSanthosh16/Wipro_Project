package com.fahimalam.qa.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    public static Path capture(WebDriver driver, String name) throws IOException {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return null;
        }
        byte[] image = screenshotDriver.getScreenshotAs(OutputType.BYTES);
        Path directory = Path.of("target", "screenshots");
        Files.createDirectories(directory);
        Path screenshot = directory.resolve(sanitize(name) + "-" + System.currentTimeMillis() + ".png");
        return Files.write(screenshot, image);
    }

    private static String sanitize(String name) {
        return name.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}