package com.aihealing.utils;

/**
 * ConfigManager — Central place for all configuration values.
 *
 * WHY THIS CLASS?
 * Instead of hardcoding values like URLs or API keys scattered across files,
 * we keep them here. To change a value, you change it in ONE place.
 *
 * It reads from System properties first (set by Jenkins or Maven -D flags),
 * then falls back to defaults.
 *
 * USAGE in Jenkins:
 *   mvn test -Dbrowser=chrome -Dheadless=true -Denv=staging
 */
public class ConfigManager {

    // ─── Browser Settings ────────────────────────────────────────────────────
    public static String getBrowser() {
        // Jenkins can pass: mvn test -Dbrowser=firefox
        return System.getProperty("browser", "chrome");
    }

    public static boolean isHeadless() {
        // Jenkins CI has no display, so we run headless=true
        return Boolean.parseBoolean(System.getProperty("headless", "false"));
    }

    // ─── Application URL ─────────────────────────────────────────────────────
    public static String getBaseUrl() {
        // We use "the-internet.herokuapp.com" — a free demo site for testers
        return System.getProperty("base.url", "https://the-internet.herokuapp.com");
    }

    // ─── Claude AI API Settings ───────────────────────────────────────────────
    public static String getClaudeApiKey() {
        /*
         * IMPORTANT: Never hardcode API keys in code!
         * Set this as an environment variable:
         *   export CLAUDE_API_KEY=your_key_here
         *
         * In Jenkins: Add as a "Secret Text" credential and inject as env var
         */
        // Check system property first (passed via -DCLAUDE_API_KEY=xxx)
        String key = System.getProperty("CLAUDE_API_KEY");
        // Then check environment variable
        if (key == null || key.isEmpty()) {
            key = System.getenv("CLAUDE_API_KEY");
        }
        if (key == null || key.isEmpty()) {
            System.err.println("⚠️  CLAUDE_API_KEY not set — AI healing will be skipped");
            return "NOT_SET";
        }
        return key;
    }

    public static String getClaudeApiUrl() {
        return "https://api.anthropic.com/v1/messages";
    }

    public static String getClaudeModel() {
        return "claude-opus-4-5";
    }

    // ─── Timeouts ─────────────────────────────────────────────────────────────
    public static int getImplicitWait() {
        return 10; // seconds
    }

    public static int getExplicitWait() {
        return 15; // seconds
    }

    // ─── Reports ──────────────────────────────────────────────────────────────
    public static String getReportPath() {
        return System.getProperty("user.dir") + "/reports/TestReport.html";
    }
}
