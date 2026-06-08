package com.aihealing.utils;

import com.aihealing.base.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtil — Takes and saves screenshots.
 *
 * HOW SELENIUM TAKES SCREENSHOTS:
 * WebDriver implements TakesScreenshot interface.
 * We cast driver to TakesScreenshot, call getScreenshotAs(OutputType.FILE)
 * which returns a temp file, then we copy it to our screenshots folder.
 *
 * TWO FORMATS:
 * 1. File — saved to disk (screenshots/TestName_timestamp.png)
 * 2. Base64 — embedded directly in HTML report (no external file needed)
 *
 * We use Base64 for Extent Reports because it embeds the image
 * directly in the HTML — report stays self-contained, no broken image links!
 */
public class ScreenshotUtil {

    // Screenshots folder path
    private static final String SCREENSHOT_DIR =
            System.getProperty("user.dir") + "/screenshots/";

    /**
     * Takes screenshot and returns as Base64 string.
     * Base64 = image encoded as text — can be embedded directly in HTML.
     *
     * USED FOR: Embedding in Extent Report
     */
    public static String takeScreenshotAsBase64() {
        try {
            WebDriver driver = DriverManager.getDriver();
            TakesScreenshot ts = (TakesScreenshot) driver;
            // OutputType.BASE64 = returns image as base64 encoded string
            return ts.getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            System.err.println("❌ Failed to take screenshot (Base64): " + e.getMessage());
            return null;
        }
    }

    /**
     * Takes screenshot and saves to disk as PNG file.
     * Returns the file path so it can be referenced in reports.
     *
     * USED FOR: Saving evidence to screenshots/ folder
     */
    public static String takeScreenshotAsFile(String testName) {
        try {
            WebDriver driver = DriverManager.getDriver();
            TakesScreenshot ts = (TakesScreenshot) driver;

            // Get screenshot as temp file
            File screenshot = ts.getScreenshotAs(OutputType.FILE);

            // Create screenshots directory if it doesn't exist
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));

            // Build unique filename: TestName_2024-01-15_14-30-25.png
            String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
            String fileName = testName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            // Copy temp file to our screenshots folder
            Files.copy(screenshot.toPath(), Path.of(filePath));

            System.out.println("📸 Screenshot saved: " + filePath);
            return filePath;

        } catch (IOException e) {
            System.err.println("❌ Failed to save screenshot: " + e.getMessage());
            return null;
        }
    }
}
