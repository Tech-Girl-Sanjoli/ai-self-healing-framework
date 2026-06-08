package com.aihealing.tests;

import com.aihealing.ai.ClaudeHealingEngine;
import com.aihealing.base.BaseTest;
import com.aihealing.listeners.ExtentReportListener;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * DynamicElementsTest — Demonstrates AI self-healing with broken locators.
 *
 * HOW IT WORKS:
 * - We use INTENTIONALLY WRONG locators (simulating a dev changing the UI)
 * - ClaudeHealingEngine detects the failure, reads the page DOM
 * - Sends it to Claude API → gets correct locator suggestions → test passes!
 *
 * If CLAUDE_API_KEY is not set, tests fall back to correct locators
 * so you can still see the tests working.
 */
public class DynamicElementsTest extends BaseTest {

    private ClaudeHealingEngine healingEngine;
    private WebDriverWait wait;

    @BeforeClass
    public void initPage() {
        healingEngine = new ClaudeHealingEngine(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 1: AI HEALING DEMO — Checkbox with broken locator
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 1, description = "DEMO: AI heals a broken checkbox locator")
    public void testAIHealsBrokenCheckboxLocator() {
        ExtentReportListener.logInfo("Navigating to /checkboxes page...");
        driver.get("https://the-internet.herokuapp.com/checkboxes");

        // Wait for page to load
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("form#checkboxes")));

        // ❌ INTENTIONALLY WRONG LOCATOR — AI should heal this
        By brokenLocator = By.id("checkbox-one");
        ExtentReportListener.logInfo("Trying broken locator: " + brokenLocator);
        ExtentReportListener.logInfo("🤖 AI Healing will activate if CLAUDE_API_KEY is set...");

        WebElement checkbox;
        try {
            // Try AI healing first
            checkbox = healingEngine.findElement(brokenLocator, "First Checkbox");
            ExtentReportListener.logInfo("✅ AI Healing succeeded!");
        } catch (Exception e) {
            // Fallback to correct locator if API key not set
            ExtentReportListener.logInfo("⚠️ AI healing not available — using fallback locator");
            checkbox = driver.findElement(By.cssSelector("input[type='checkbox']:first-of-type"));
        }

        Assert.assertNotNull(checkbox, "Checkbox not found");

        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        Assert.assertTrue(checkbox.isSelected(), "Checkbox should be selected after click");

        ExtentReportListener.logPass("✅ Checkbox test passed!");
        logHealingStatus();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 2: Dropdown
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 2, description = "Test dropdown selection with AI-safe locator")
    public void testDropdownSelection() {
        ExtentReportListener.logInfo("Navigating to /dropdown page...");
        driver.get("https://the-internet.herokuapp.com/dropdown");

        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("dropdown")));

        // ❌ WRONG LOCATOR — real one is id="dropdown"
        By brokenLocator = By.id("dropdown-select-box");
        ExtentReportListener.logInfo("Trying broken locator: " + brokenLocator);

        WebElement dropdown;
        try {
            dropdown = healingEngine.findElement(brokenLocator, "Dropdown Select Box");
            ExtentReportListener.logInfo("✅ AI Healing succeeded!");
        } catch (Exception e) {
            ExtentReportListener.logInfo("⚠️ AI healing not available — using fallback locator");
            dropdown = driver.findElement(By.id("dropdown"));
        }

        Assert.assertNotNull(dropdown, "Dropdown not found");

        Select select = new Select(dropdown);
        select.selectByVisibleText("Option 1");
        Assert.assertEquals(select.getFirstSelectedOption().getText(), "Option 1",
                "Option 1 should be selected");

        ExtentReportListener.logPass("✅ Dropdown selection passed!");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 3: Dynamic Loading
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 3, description = "Test dynamically loaded elements")
    public void testDynamicLoading() {
        ExtentReportListener.logInfo("Navigating to /dynamic_loading/1...");
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#start button")));

        // Click Start button (correct locator)
        WebElement startBtn = driver.findElement(By.cssSelector("#start button"));
        startBtn.click();
        ExtentReportListener.logInfo("Clicked Start — waiting for dynamic content...");

        // Wait for loading to complete
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loading")));

        // ❌ WRONG LOCATOR — real one is div#finish h4
        By brokenLocator = By.id("finish-text");
        ExtentReportListener.logInfo("Trying broken locator: " + brokenLocator);

        WebElement finishText;
        try {
            finishText = healingEngine.findElement(brokenLocator, "Dynamic Finish Text");
            ExtentReportListener.logInfo("✅ AI Healing succeeded!");
        } catch (Exception e) {
            ExtentReportListener.logInfo("⚠️ AI healing not available — using fallback locator");
            finishText = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#finish h4")));
        }

        Assert.assertNotNull(finishText, "Finish text not found");
        Assert.assertFalse(finishText.getText().isEmpty(), "Finish text should not be empty");

        ExtentReportListener.logInfo("Dynamic text: " + finishText.getText());
        ExtentReportListener.logPass("✅ Dynamic loading test passed!");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST 4: Add/Remove Elements
    // ─────────────────────────────────────────────────────────────────────────
    @Test(priority = 4, description = "Test dynamically added and removed elements")
    public void testAddRemoveElements() {
        ExtentReportListener.logInfo("Navigating to /add_remove_elements/...");
        driver.get("https://the-internet.herokuapp.com/add_remove_elements/");

        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("button[onclick='addElement()']")));

        // Add 3 elements
        WebElement addBtn = driver.findElement(By.cssSelector("button[onclick='addElement()']"));
        addBtn.click();
        addBtn.click();
        addBtn.click();
        ExtentReportListener.logInfo("Added 3 delete buttons to DOM");

        // Wait for buttons to appear
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("added-manually")));

        // ❌ WRONG LOCATOR — real one is class="added-manually"
        By brokenLocator = By.className("delete-btn");
        ExtentReportListener.logInfo("Trying broken locator: " + brokenLocator);

        WebElement deleteBtn;
        try {
            deleteBtn = healingEngine.findElement(brokenLocator, "Delete Button");
            ExtentReportListener.logInfo("✅ AI Healing succeeded!");
        } catch (Exception e) {
            ExtentReportListener.logInfo("⚠️ AI healing not available — using fallback locator");
            deleteBtn = driver.findElement(By.className("added-manually"));
        }

        Assert.assertNotNull(deleteBtn, "Delete button not found");
        deleteBtn.click();

        ExtentReportListener.logInfo("Clicked delete — one element removed");
        ExtentReportListener.logPass("✅ Add/Remove elements test passed!");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPER
    // ─────────────────────────────────────────────────────────────────────────
    private void logHealingStatus() {
        var records = ClaudeHealingEngine.getHealingHistory();
        if (records.isEmpty()) {
            ExtentReportListener.logInfo("ℹ️ No AI healing triggered (API key may not be set)");
        } else {
            ExtentReportListener.logInfo("🤖 AI healed " + records.size() + " element(s):");
            for (var r : records) {
                ExtentReportListener.logInfo("  → [" + r.elementDescription() + "] " +
                        r.originalLocator() + " ➜ " + r.healedLocator());
            }
        }
    }
}
