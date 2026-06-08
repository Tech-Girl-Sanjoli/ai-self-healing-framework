package com.aihealing.ai;

import com.aihealing.utils.ConfigManager;
import com.google.gson.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * ClaudeHealingEngine — The BRAIN of our framework. ⭐ Most important class!
 *
 * WHAT IT DOES:
 * When a test fails because a locator (CSS selector, XPath, ID) can't find
 * an element, this engine:
 *   1. Captures the page's HTML (DOM snapshot)
 *   2. Sends the broken locator + HTML to Claude AI
 *   3. Claude analyzes and suggests 3 alternative locators
 *   4. We try each one until an element is found
 *   5. Reports the healed locator so devs can update the code
 *
 * REAL WORLD SCENARIO:
 *   Dev changes: <button id="login-btn"> to <button id="btn-login">
 *   Old test: driver.findElement(By.id("login-btn")) → FAILS ❌
 *   AI Healing: Claude sees the HTML, finds the button, suggests By.id("btn-login") ✅
 */
public class ClaudeHealingEngine {

    private final WebDriver driver;
    private final HttpClient httpClient;
    private final Gson gson;

    // Track healing history for the report
    private static final List<HealingRecord> healingHistory = new ArrayList<>();

    public ClaudeHealingEngine(WebDriver driver) {
        this.driver = driver;
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MAIN PUBLIC METHOD — Try to find element, heal if it fails
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Smart element finder with AI healing.
     *
     * @param by          The original locator (e.g., By.id("login-btn"))
     * @param description Human-readable name (e.g., "Login Button") for reporting
     * @return WebElement if found (original or healed)
     * @throws NoSuchElementException if neither original nor AI suggestions work
     */
    public WebElement findElement(By by, String description) {
        // STEP 1: Try the original locator first (happy path)
        try {
            WebElement element = driver.findElement(by);
            System.out.println("✅ Found element normally: " + description);
            return element;
        } catch (NoSuchElementException e) {
            // Original locator FAILED — time to call the AI! 🤖
            System.out.println("⚠️  Element not found with original locator: " + by);
            System.out.println("🤖 Calling Claude AI for healing...");
            return attemptHealing(by, description);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HEALING LOGIC
    // ─────────────────────────────────────────────────────────────────────────

    private WebElement attemptHealing(By originalLocator, String description) {
        // STEP 2: Capture the current page's HTML
        String domSnapshot = captureDomSnapshot();

        // STEP 3: Ask Claude for alternative locators
        List<String> suggestions = askClaudeForAlternatives(originalLocator, description, domSnapshot);

        if (suggestions.isEmpty()) {
            throw new NoSuchElementException(
                "❌ AI healing failed — Claude could not suggest alternatives for: " + description
            );
        }

        // STEP 4: Try each suggested locator
        for (String suggestion : suggestions) {
            System.out.println("  🔍 Trying AI suggestion: " + suggestion);
            try {
                By healedBy = parseLocatorString(suggestion);
                WebElement element = driver.findElement(healedBy);

                // SUCCESS! Log the healing record
                HealingRecord record = new HealingRecord(
                    description,
                    originalLocator.toString(),
                    suggestion,
                    driver.getCurrentUrl()
                );
                healingHistory.add(record);

                System.out.println("  ✅ HEALED! Element found with: " + suggestion);
                System.out.println("  💡 Update your code: " + originalLocator + " → " + suggestion);

                return element;

            } catch (Exception ignored) {
                System.out.println("  ❌ Suggestion failed: " + suggestion);
            }
        }

        throw new NoSuchElementException(
            "❌ All AI suggestions failed for element: " + description +
            "\nSuggestions tried: " + suggestions
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DOM CAPTURE — Snapshot of the page HTML
    // ─────────────────────────────────────────────────────────────────────────

    private String captureDomSnapshot() {
        /*
         * We capture the full page HTML so Claude can "see" the page.
         * But full HTML can be HUGE (100k+ characters). Claude has limits.
         *
         * OPTIMIZATION: We take the body content and truncate to 8000 chars.
         * This covers most of the visible page without hitting token limits.
         */
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            String fullHtml = (String) js.executeScript("return document.body.innerHTML;");

            // Truncate if too long — keep first 8000 chars (plenty for Claude)
            if (fullHtml != null && fullHtml.length() > 8000) {
                fullHtml = fullHtml.substring(0, 8000) + "\n... [truncated for AI analysis]";
            }

            return fullHtml != null ? fullHtml : "<empty page>";
        } catch (Exception e) {
            return "<could not capture DOM: " + e.getMessage() + ">";
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CLAUDE API CALL — The actual AI integration
    // ─────────────────────────────────────────────────────────────────────────

    private List<String> askClaudeForAlternatives(By originalLocator, String description, String domSnapshot) {
        try {
            // Build the prompt — this is what we send to Claude
            String prompt = buildHealingPrompt(originalLocator, description, domSnapshot);

            // Build the JSON request body for Claude's API
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", ConfigManager.getClaudeModel());
            requestBody.addProperty("max_tokens", 500);

            // Messages array (conversation format)
            JsonArray messages = new JsonArray();
            JsonObject userMessage = new JsonObject();
            userMessage.addProperty("role", "user");
            userMessage.addProperty("content", prompt);
            messages.add(userMessage);
            requestBody.add("messages", messages);

            // Make the HTTP POST request to Claude API
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ConfigManager.getClaudeApiUrl()))
                .header("Content-Type", "application/json")
                .header("x-api-key", ConfigManager.getClaudeApiKey())
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestBody)))
                .timeout(Duration.ofSeconds(30))
                .build();

            System.out.println("  📡 Sending DOM snapshot to Claude API...");
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseClaudeResponse(response.body());
            } else {
                System.err.println("  ❌ Claude API error: " + response.statusCode() + " - " + response.body());
                return Collections.emptyList();
            }

        } catch (Exception e) {
            System.err.println("  ❌ Error calling Claude API: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private String buildHealingPrompt(By originalLocator, String description, String domSnapshot) {
        /*
         * PROMPT ENGINEERING — How we communicate with the AI.
         *
         * Good prompts are:
         * 1. Specific about the task
         * 2. Provide all necessary context (DOM, broken locator)
         * 3. Define exact output format (so we can parse it)
         * 4. Set constraints (only Selenium locators, no explanation)
         */
        return """
            You are a Selenium test automation expert. A test element locator has stopped working.
            
            BROKEN LOCATOR: %s
            ELEMENT DESCRIPTION: %s
            
            PAGE HTML (DOM snapshot):
            %s
            
            TASK: Analyze the HTML and suggest 3 alternative Selenium locators that could find the same element.
            
            RULES:
            - Only use these formats: id=VALUE, css=VALUE, xpath=VALUE, name=VALUE, linkText=VALUE
            - Each locator on its own line
            - No explanations, no numbering, no extra text
            - Only output the 3 locators, nothing else
            
            Example output format:
            id=submit-button
            css=button[type='submit']
            xpath=//button[contains(@class,'submit')]
            """.formatted(originalLocator.toString(), description, domSnapshot);
    }

    private List<String> parseClaudeResponse(String responseBody) {
        /*
         * Claude returns a JSON like:
         * {
         *   "content": [{"type": "text", "text": "id=login\ncss=.login-btn\nxpath=//button"}]
         * }
         *
         * We extract the text and split by newlines to get each locator.
         */
        try {
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            JsonArray content = json.getAsJsonArray("content");

            if (content != null && !content.isEmpty()) {
                String text = content.get(0).getAsJsonObject()
                    .get("text").getAsString().trim();

                System.out.println("  🤖 Claude suggested:\n" + text);

                // Split by newlines, filter empty lines
                return Arrays.stream(text.split("\n"))
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .filter(line -> line.contains("=")) // Must have locator=value format
                    .limit(3) // Max 3 suggestions
                    .toList();
            }
        } catch (Exception e) {
            System.err.println("  ❌ Failed to parse Claude response: " + e.getMessage());
        }
        return Collections.emptyList();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LOCATOR PARSER — Convert "css=.login-btn" → By.cssSelector(".login-btn")
    // ─────────────────────────────────────────────────────────────────────────

    private By parseLocatorString(String locatorString) {
        /*
         * Claude returns locators as strings like "css=.btn-login"
         * Selenium needs By objects like By.cssSelector(".btn-login")
         * This method converts between the two formats.
         */
        String[] parts = locatorString.split("=", 2); // Split on FIRST "=" only
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid locator format: " + locatorString);
        }

        String type = parts[0].trim().toLowerCase();
        String value = parts[1].trim();

        return switch (type) {
            case "id"       -> By.id(value);
            case "css"      -> By.cssSelector(value);
            case "xpath"    -> By.xpath(value);
            case "name"     -> By.name(value);
            case "linktext" -> By.linkText(value);
            case "class"    -> By.className(value);
            default -> throw new IllegalArgumentException("Unknown locator type: " + type);
        };
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HEALING HISTORY — For reporting purposes
    // ─────────────────────────────────────────────────────────────────────────

    public static List<HealingRecord> getHealingHistory() {
        return Collections.unmodifiableList(healingHistory);
    }

    public static void clearHistory() {
        healingHistory.clear();
    }

    /**
     * Represents one healing event — what was broken and what fixed it.
     * Used in the Extent Report to show AI healing activity.
     */
    public record HealingRecord(
        String elementDescription,
        String originalLocator,
        String healedLocator,
        String pageUrl
    ) {
        @Override
        public String toString() {
            return String.format(
                "Element: %s | Original: %s | Healed: %s | URL: %s",
                elementDescription, originalLocator, healedLocator, pageUrl
            );
        }
    }
}
