# 🤖 AI Self-Healing Test Automation Framework

A **Selenium + Java + TestNG** framework where **Claude AI automatically fixes broken locators** — no manual intervention needed!

---

## 🌟 What Makes This Impressive

| Feature | Description |
|---|---|
| **AI Self-Healing** | Claude AI detects broken locators and suggests fixes in real-time |
| **Page Object Model** | Clean separation of test logic and page structure |
| **ThreadLocal WebDriver** | Parallel test execution — each test gets its own browser |
| **TestNG Listeners** | Auto-reporting without touching test code |
| **Jenkins CI/CD** | Fully automated pipeline with parameterized runs |
| **Extent Reports** | Dark-themed HTML reports with AI healing summary |

---

## 🏗️ Project Structure

```
ai-self-healing-framework/
│
├── src/main/java/com/aihealing/
│   ├── base/
│   │   ├── BaseTest.java           ← Parent class: browser setup/teardown
│   │   └── DriverManager.java      ← ThreadLocal WebDriver management
│   │
│   ├── ai/
│   │   └── ClaudeHealingEngine.java ← ⭐ The AI brain — calls Claude API
│   │
│   ├── listeners/
│   │   └── ExtentReportListener.java ← Auto-generates HTML reports
│   │
│   ├── pages/
│   │   └── LoginPage.java           ← Page Object Model example
│   │
│   └── utils/
│       └── ConfigManager.java       ← Centralized config management
│
├── src/test/java/com/aihealing/tests/
│   ├── LoginTest.java               ← Login test cases (5 scenarios)
│   └── DynamicElementsTest.java     ← ⭐ AI healing demo tests
│
├── reports/                         ← Generated HTML reports go here
├── testng.xml                       ← TestNG suite configuration
├── Jenkinsfile                      ← Jenkins pipeline definition
└── pom.xml                          ← Maven dependencies
```

---

## ⚙️ How AI Healing Works

```
Test Runs
    │
    ▼
driver.findElement(By.id("OLD-ID"))
    │
    ▼ ← Element NOT found!
    │
    ├─► Capture page DOM (HTML snapshot)
    │
    ├─► Send to Claude API:
    │     "This locator broke: By.id('OLD-ID')
    │      Here's the page HTML: <html>...</html>
    │      Suggest 3 alternative locators."
    │
    ├─► Claude responds:
    │     id=NEW-ID
    │     css=button.submit-btn
    │     xpath=//button[@type='submit']
    │
    ├─► Try each suggestion...
    │     ✅ css=button.submit-btn → FOUND!
    │
    └─► Test continues + healing logged in report
```

---

## 🚀 Setup & Run

### Prerequisites
- Java 17+
- Maven 3.9+
- Chrome browser
- Claude API key → [Get one here](https://console.anthropic.com)

### Step 1: Clone & Setup
```bash
git clone https://github.com/your-username/ai-self-healing-framework.git
cd ai-self-healing-framework
```

### Step 2: Set API Key
```bash
# Mac/Linux
export CLAUDE_API_KEY=your_api_key_here

# Windows CMD
set CLAUDE_API_KEY=your_api_key_here

# Windows PowerShell
$env:CLAUDE_API_KEY="your_api_key_here"
```

### Step 3: Run Tests
```bash
# Run all tests
mvn test

# Run headless (no browser window)
mvn test -Dheadless=true

# Run specific suite
mvn test -Dsurefire.suiteXmlFiles=testng.xml

# Run on Firefox
mvn test -Dbrowser=firefox
```

### Step 4: View Report
Open `reports/TestReport.html` in your browser.

---

## 🔧 Jenkins Setup

### Required Jenkins Plugins
- Pipeline
- Git
- Maven Integration
- HTML Publisher
- Email Extension

### Steps
1. **Add API Key as Credential:**
   - Jenkins → Manage Jenkins → Credentials
   - Add → Secret Text
   - ID: `claude-api-key-secret`
   - Value: your Claude API key

2. **Create Pipeline Job:**
   - New Item → Pipeline
   - Pipeline → "Pipeline script from SCM"
   - SCM: Git → your repo URL
   - Script Path: `Jenkinsfile`

3. **Configure Global Tools:**
   - Manage Jenkins → Global Tool Configuration
   - Add Maven named `Maven-3.9`
   - Add JDK named `JDK-17`

4. **Build!**
   - Build with Parameters → choose Browser + Suite → Build

---

## 📊 Sample Report Output

The Extent Report shows:
- ✅ Passed / ❌ Failed / ⏭️ Skipped tests
- 🤖 **AI Healing Summary** — which elements were healed and what locator fixed them
- System info (browser, AI model, environment)
- Timestamps for each test step

---

## 🧠 Key Concepts Learned

| Concept | Where Used |
|---|---|
| **ThreadLocal** | `DriverManager.java` — parallel-safe browser instances |
| **TestNG Listeners** | `ExtentReportListener.java` — event-driven reporting |
| **Page Object Model** | `LoginPage.java` — clean test structure |
| **HTTP Client (Java 11+)** | `ClaudeHealingEngine.java` — calling Claude API |
| **Declarative Pipeline** | `Jenkinsfile` — Jenkins CI/CD |
| **Prompt Engineering** | `buildHealingPrompt()` — instructing the AI |

---

## 🤝 Contributing

Feel free to:
- Add more page objects (`CheckoutPage`, `SearchPage`)
- Add screenshot capture on failure
- Integrate with Slack notifications
- Add mobile testing with Appium

---

## 📄 License
MIT — free to use and modify.
