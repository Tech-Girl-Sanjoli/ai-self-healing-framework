package com.aihealing.pages;

import com.aihealing.ai.ClaudeHealingEngine;
import com.aihealing.listeners.ExtentReportListener;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * LoginPage — Page Object Model (POM) for the Login page.
 *
 * WHAT IS PAGE OBJECT MODEL (POM)?
 * Instead of writing driver.findElement(By.id("username")) directly in tests,
 * we create a class that REPRESENTS the page. All locators and actions for
 * that page live in this class.
 *
 * BENEFITS:
 * ✅ If a locator changes, you fix it in ONE place (not in 20 test files)
 * ✅ Tests become readable: loginPage.enterUsername("admin")
 * ✅ Separation of concerns: tests describe WHAT, pages describe HOW
 *
 * AI HEALING INTEGRATION:
 * Instead of regular driver.findElement(), we use healingEngine.findElement()
 * which will auto-heal if the locator breaks. The page class handles this
 * transparently — test code stays the same!
 */
public class LoginPage {

    private final WebDriver driver;
    private final ClaudeHealingEngine healingEngine;
    private final WebDriverWait wait;

    // ─── LOCATORS ─────────────────────────────────────────────────────────────
    /*
     * WHY STORE LOCATORS AS FIELDS?
     * If a locator changes, update it here — tests don't need to change.
     * These are the locators for: https://the-internet.herokuapp.com/login
     */
    private final By usernameField = By.id("username");
    private final By passwordField = By.id("password");
    private final By loginButton   = By.cssSelector("button[type='submit']");
    private final By flashMessage  = By.id("flash");
    private final By logoutButton  = By.cssSelector("a[href='/logout']");

    // ─── CONSTRUCTOR ──────────────────────────────────────────────────────────

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.healingEngine = new ClaudeHealingEngine(driver); // AI healing engine
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ─── ACTIONS ──────────────────────────────────────────────────────────────

    /**
     * Navigate to the login page.
     */
    public LoginPage navigateTo() {
        driver.get("https://the-internet.herokuapp.com/login");
        ExtentReportListener.logInfo("Navigated to Login page");
        return this; // Return this for method chaining: loginPage.navigateTo().enterUsername()
    }

    /**
     * Enter username using AI-powered element finder.
     * If By.id("username") ever breaks, Claude will suggest an alternative.
     */
    public LoginPage enterUsername(String username) {
        // healingEngine.findElement() = safe find with AI fallback
        WebElement field = healingEngine.findElement(usernameField, "Username Input Field");
        field.clear();
        field.sendKeys(username);
        ExtentReportListener.logInfo("Entered username: " + username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        WebElement field = healingEngine.findElement(passwordField, "Password Input Field");
        field.clear();
        field.sendKeys(password);
        ExtentReportListener.logInfo("Entered password: [hidden]");
        return this;
    }

    public LoginPage clickLoginButton() {
        WebElement button = healingEngine.findElement(loginButton, "Login Submit Button");
        button.click();
        ExtentReportListener.logInfo("Clicked login button");
        return this;
    }

    // ─── VERIFICATIONS ────────────────────────────────────────────────────────

    public String getFlashMessage() {
        try {
            // Wait for flash message to appear (it's dynamic)
            WebElement flash = wait.until(ExpectedConditions.visibilityOfElementLocated(flashMessage));
            return flash.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isLoginSuccessful() {
        // After successful login, URL changes to /secure
        return driver.getCurrentUrl().contains("/secure");
    }

    public boolean isLogoutButtonVisible() {
        try {
            return healingEngine.findElement(logoutButton, "Logout Button").isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ─── COMBINED ACTIONS ─────────────────────────────────────────────────────

    /**
     * Convenience method: do the full login in one call.
     * Uses method chaining (each method returns 'this').
     */
    public LoginPage loginWith(String username, String password) {
        return navigateTo()
            .enterUsername(username)
            .enterPassword(password)
            .clickLoginButton();
    }
}
