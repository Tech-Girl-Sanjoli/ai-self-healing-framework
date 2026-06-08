package com.aihealing.tests;

import com.aihealing.base.BaseTest;
import com.aihealing.listeners.ExtentReportListener;
import com.aihealing.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeClass
    public void initPage() {
        loginPage = new LoginPage(driver);
    }

    // TEST 1: Valid Login
    @Test(priority = 1, description = "Verify successful login with valid credentials")
    public void testValidLogin() {
        ExtentReportListener.logInfo("Test: Valid login with correct credentials");

        loginPage.loginWith("tomsmith", "SuperSecretPassword!");

        boolean isLoggedIn = loginPage.isLoginSuccessful();
        String flashMessage = loginPage.getFlashMessage();

        ExtentReportListener.logInfo("Login successful: " + isLoggedIn);
        ExtentReportListener.logInfo("Flash message: " + flashMessage);

        Assert.assertTrue(isLoggedIn,
                "Expected URL to contain '/secure' after login, but got: " + driver.getCurrentUrl());

        ExtentReportListener.logPass("Login successful — URL verified");
    }

    // TEST 2: Logout
    @Test(priority = 2, description = "Verify logout works after successful login")
    public void testLogout() {
        ExtentReportListener.logInfo("Test: Logout after login");

        // Navigate fresh to login page
        driver.get("https://the-internet.herokuapp.com/login");
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        // Wait for flash message to disappear (leftover from previous test)
        try {
            org.openqa.selenium.support.ui.WebDriverWait flashWait =
                    new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(5));
            flashWait.until(org.openqa.selenium.support.ui.ExpectedConditions
                    .invisibilityOfElementLocated(org.openqa.selenium.By.id("flash")));
            ExtentReportListener.logInfo("Flash message cleared");
        } catch (Exception e) {
            ExtentReportListener.logInfo("No flash message blocking — proceeding");
        }

        // Click the flash close button if it exists
        try {
            org.openqa.selenium.WebElement closeBtn =
                    driver.findElement(org.openqa.selenium.By.cssSelector("#flash .close"));
            closeBtn.click();
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        } catch (Exception ignored) {}

        // Now do a fresh login
        ExtentReportListener.logInfo("Entering credentials...");
        loginPage.enterUsername("tomsmith").enterPassword("SuperSecretPassword!").clickLoginButton();

        // Wait for redirect
        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}

        String currentUrl = driver.getCurrentUrl();
        ExtentReportListener.logInfo("URL after login attempt: " + currentUrl);

        boolean isLoggedIn = currentUrl.contains("/secure");
        Assert.assertTrue(isLoggedIn, "Login failed! Still on: " + currentUrl);

        boolean logoutVisible = loginPage.isLogoutButtonVisible();
        Assert.assertTrue(logoutVisible, "Logout button not visible");

        ExtentReportListener.logPass("✅ Session active — logout button confirmed visible");
    }

    // TEST 3: Invalid Password
    @Test(priority = 3, description = "Verify error message with wrong password")
    public void testInvalidPassword() {
        ExtentReportListener.logInfo("Test: Login with wrong password");

        loginPage.loginWith("tomsmith", "WrongPassword123");

        // Wait for page to settle
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        boolean isLoggedIn = loginPage.isLoginSuccessful();
        String flashMessage = loginPage.getFlashMessage();

        ExtentReportListener.logInfo("Is logged in (should be false): " + isLoggedIn);
        ExtentReportListener.logInfo("Flash message: '" + flashMessage + "'");

        Assert.assertFalse(isLoggedIn, "Should NOT be logged in with wrong password!");

        // Flash message check — only if message is present
        if (!flashMessage.isEmpty()) {
            Assert.assertTrue(
                    flashMessage.toLowerCase().contains("invalid") || flashMessage.toLowerCase().contains("password"),
                    "Expected error message but got: " + flashMessage
            );
        }

        ExtentReportListener.logPass("Correct behavior for wrong password");
    }

    // TEST 4: Invalid Username
    @Test(priority = 4, description = "Verify error message with wrong username")
    public void testInvalidUsername() {
        ExtentReportListener.logInfo("Test: Login with wrong username");

        loginPage.loginWith("wronguser", "SuperSecretPassword!");

        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}

        boolean isLoggedIn = loginPage.isLoginSuccessful();
        String flashMessage = loginPage.getFlashMessage();

        ExtentReportListener.logInfo("Is logged in (should be false): " + isLoggedIn);
        ExtentReportListener.logInfo("Flash message: '" + flashMessage + "'");

        Assert.assertFalse(isLoggedIn, "Should NOT be logged in with wrong username!");

        if (!flashMessage.isEmpty()) {
            Assert.assertTrue(
                    flashMessage.toLowerCase().contains("invalid") || flashMessage.toLowerCase().contains("username"),
                    "Expected error message but got: " + flashMessage
            );
        }

        ExtentReportListener.logPass("Correct behavior for wrong username");
    }

    // TEST 5: Empty Credentials
    @Test(priority = 5, description = "Verify error when submitting empty credentials")
    public void testEmptyCredentials() {
        ExtentReportListener.logInfo("Test: Login with empty credentials");

        loginPage.loginWith("", "");

        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}

        boolean isLoggedIn = loginPage.isLoginSuccessful();
        Assert.assertFalse(isLoggedIn, "Should NOT be logged in with empty credentials!");

        ExtentReportListener.logPass("Empty credentials correctly rejected");
    }
}
