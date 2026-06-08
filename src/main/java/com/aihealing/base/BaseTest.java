package com.aihealing.base;

import com.aihealing.listeners.ExtentReportListener;
import com.aihealing.utils.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;

/**
 * BaseTest — The parent class that ALL test classes extend.
 *
 * WHY EXTEND A BASE CLASS?
 * Every test needs the same setup: start browser, open URL, then after tests
 * close the browser. Instead of copying that code in every test class,
 * we put it here ONCE. Test classes just extend BaseTest and get it for free.
 *
 * PATTERN: This is called "Inheritance" — child classes inherit parent behavior.
 *
 * @Listeners tells TestNG to use ExtentReportListener for reporting.
 * The listener "listens" to test events (pass/fail/skip) and logs them.
 */
@Listeners(ExtentReportListener.class)
public class BaseTest {

    // Protected = accessible by child test classes, not from outside
    protected WebDriver driver;

    /**
     * @BeforeClass runs ONCE before all tests in the class.
     * Perfect for browser setup — we don't want a new browser for each test method.
     */
    @BeforeClass
    public void setUp() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  🚀 Setting up test environment...");
        System.out.println("=".repeat(60));

        // Initialize browser via DriverManager
        driver = DriverManager.initDriver();

        // Navigate to the base URL
        driver.get(ConfigManager.getBaseUrl());
        System.out.println("📍 Navigated to: " + ConfigManager.getBaseUrl());
    }

    /**
     * @AfterClass runs ONCE after all tests in the class finish.
     * Always close the browser here — even if tests fail.
     * alwaysRun=true ensures this runs even when tests throw exceptions.
     */
    @AfterClass(alwaysRun = true)
    public void tearDown() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  🔚 Tearing down test environment...");
        System.out.println("=".repeat(60));

        DriverManager.quitDriver();
    }
}
