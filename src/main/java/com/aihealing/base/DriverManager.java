package com.aihealing.base;

import com.aihealing.utils.ConfigManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * DriverManager — Manages WebDriver instances safely across tests.
 *
 * KEY CONCEPT — ThreadLocal:
 * When tests run in parallel (multiple tests at same time), each test runs
 * in its own "thread". If we used a regular variable like `WebDriver driver`,
 * all threads would SHARE the same browser — chaos!
 *
 * ThreadLocal<WebDriver> gives each thread its OWN separate WebDriver instance.
 * Thread 1 → gets its own Chrome window
 * Thread 2 → gets its own Chrome window
 * No interference! ✅
 */
public class DriverManager {

    // ThreadLocal wraps WebDriver so each parallel test gets its own browser
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    /**
     * Creates and returns a WebDriver based on config.
     * Called once per test class in @BeforeClass.
     */
    public static WebDriver initDriver() {
        String browser = ConfigManager.getBrowser().toLowerCase();
        boolean headless = ConfigManager.isHeadless();

        WebDriver driver;

        switch (browser) {
            case "firefox" -> {
                // WebDriverManager auto-downloads the right GeckoDriver version
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) {
                    firefoxOptions.addArguments("--headless");
                }
                driver = new FirefoxDriver(firefoxOptions);
            }
            default -> {
                // Default: Chrome
                // WebDriverManager auto-downloads ChromeDriver — no manual setup needed!
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();

                if (headless) {
                    // Headless = no visible browser window (needed for Jenkins CI)
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                    chromeOptions.addArguments("--window-size=1920,1080");
                }

                // Extra stability options
                chromeOptions.addArguments("--disable-gpu");
                chromeOptions.addArguments("--remote-allow-origins=*");

                // Disable Chrome password manager popups
                // Prevents "Change your password" dialog blocking tests
                chromeOptions.addArguments("--disable-save-password-bubble");
                chromeOptions.addArguments("--password-store=basic");

                java.util.Map<String, Object> prefs = new java.util.HashMap<>();
                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);
                prefs.put("profile.password_manager_leak_detection", false);
                chromeOptions.setExperimentalOption("prefs", prefs);

                driver = new ChromeDriver(chromeOptions);
            }
        }

        // Maximize window for consistent element visibility
        driver.manage().window().maximize();

        // Store in ThreadLocal so this thread can retrieve it anytime
        driverThreadLocal.set(driver);

        System.out.println("✅ Browser started: " + browser + " | Headless: " + headless);
        return driver;
    }

    /**
     * Get the current thread's WebDriver.
     * Call this anywhere you need the browser — no need to pass driver around!
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new RuntimeException("❌ Driver not initialized! Call initDriver() first.");
        }
        return driver;
    }

    /**
     * Quit browser and clean up ThreadLocal.
     * IMPORTANT: Always call this in @AfterClass to prevent memory leaks.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove(); // Remove from ThreadLocal to free memory
            System.out.println("✅ Browser closed and driver cleaned up.");
        }
    }
}
