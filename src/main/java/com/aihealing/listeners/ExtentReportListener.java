package com.aihealing.listeners;

import com.aihealing.ai.ClaudeHealingEngine;
import com.aihealing.utils.ConfigManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.*;

import java.util.List;

/**
 * ExtentReportListener — Automatically generates an HTML test report.
 *
 * HOW LISTENERS WORK IN TESTNG:
 * TestNG fires "events" at different points:
 *   - onStart (suite starts) → we create the report file
 *   - onTestSuccess → we log a green PASS
 *   - onTestFailure → we log a red FAIL with screenshot
 *   - onFinish (suite ends) → we write/flush the report to disk
 *
 * By implementing ITestListener, we "hook into" these events without
 * modifying any test code. Tests stay clean, reporting stays separate.
 * This is the LISTENER DESIGN PATTERN. ✅
 *
 * Registration: @Listeners(ExtentReportListener.class) on BaseTest
 */
public class ExtentReportListener implements ITestListener, ISuiteListener {

    // ExtentReports = the report engine
    private static ExtentReports extent;

    // ThreadLocal = each test thread gets its OWN ExtentTest node in the report
    private static final ThreadLocal<ExtentTest> testThreadLocal = new ThreadLocal<>();

    // ─────────────────────────────────────────────────────────────────────────
    // SUITE EVENTS (runs once for the whole test suite)
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void onStart(ISuite suite) {
        // Called when the entire test suite starts — create the report
        initExtentReport();
        System.out.println("📊 Extent Report initialized: " + ConfigManager.getReportPath());
    }

    @Override
    public void onFinish(ISuite suite) {
        // Called when all tests finish — write report to disk
        if (extent != null) {
            addHealingSummaryToReport();
            extent.flush(); // This writes the HTML file
            System.out.println("📊 Report saved to: " + ConfigManager.getReportPath());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TEST EVENTS (runs for each test method)
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        // Create a new test node in the report for this test method
        String testName = result.getMethod().getMethodName();
        String className = result.getTestClass().getName();

        ExtentTest test = extent.createTest(testName)
            .assignCategory(className) // Groups tests by class name
            .assignAuthor("AI Self-Healing Framework");

        testThreadLocal.set(test); // Store for this thread to use in pass/fail
        System.out.println("\n▶️  Starting: " + testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) {
            test.pass("✅ Test PASSED");
        }
        System.out.println("✅ PASSED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) {
            // Log the failure with full exception details
            test.fail("❌ Test FAILED: " + result.getThrowable().getMessage());
            test.fail(result.getThrowable()); // Full stack trace in report
        }
        System.out.println("❌ FAILED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) {
            test.skip("⏭️  Test SKIPPED: " + result.getThrowable().getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // REPORT SETUP
    // ─────────────────────────────────────────────────────────────────────────

    private void initExtentReport() {
        // ExtentSparkReporter = generates modern HTML report
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(ConfigManager.getReportPath());

        // Configure report appearance
        sparkReporter.config().setTheme(Theme.DARK); // Dark theme looks impressive!
        sparkReporter.config().setDocumentTitle("AI Self-Healing Test Report");
        sparkReporter.config().setReportName("🤖 AI-Powered Automation Results");
        sparkReporter.config().setEncoding("UTF-8");

        // Initialize ExtentReports and attach the reporter
        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // Add system/environment info (shows in report sidebar)
        extent.setSystemInfo("Framework", "AI Self-Healing Selenium");
        extent.setSystemInfo("Browser", ConfigManager.getBrowser());
        extent.setSystemInfo("Environment", "Staging");
        extent.setSystemInfo("AI Model", ConfigManager.getClaudeModel());
        extent.setSystemInfo("Base URL", ConfigManager.getBaseUrl());
    }

    /**
     * Adds an AI Healing Summary section at the top of the report.
     * Shows which elements were healed and what locator fixed them.
     * This is the IMPRESSIVE part of the report! 🌟
     */
    private void addHealingSummaryToReport() {
        List<ClaudeHealingEngine.HealingRecord> records = ClaudeHealingEngine.getHealingHistory();

        if (records.isEmpty()) {
            // No healing needed — all locators worked fine
            ExtentTest summaryTest = extent.createTest("🤖 AI Healing Summary");
            summaryTest.log(Status.PASS, "No healing was needed — all locators worked correctly!");
            return;
        }

        // Create a summary test node showing all healing events
        ExtentTest summaryTest = extent.createTest("🤖 AI Healing Summary — " + records.size() + " element(s) healed");

        for (ClaudeHealingEngine.HealingRecord record : records) {
            summaryTest.log(Status.WARNING,
                "<b>Element:</b> " + record.elementDescription() + "<br>" +
                "<b>Original Locator:</b> <code>" + record.originalLocator() + "</code><br>" +
                "<b>AI Healed With:</b> <code style='color:lime'>" + record.healedLocator() + "</code><br>" +
                "<b>Page:</b> " + record.pageUrl()
            );
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPER — Other tests can log to the current test's report node
    // ─────────────────────────────────────────────────────────────────────────

    public static void logInfo(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) test.info(message);
    }

    public static void logPass(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) test.pass(message);
    }

    public static void logFail(String message) {
        ExtentTest test = testThreadLocal.get();
        if (test != null) test.fail(message);
    }
}
