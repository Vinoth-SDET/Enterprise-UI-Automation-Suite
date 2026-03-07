# 🚀 Enterprise Test Automation Framework

[![Automation CI](https://github.com/your-org/automation-framework/actions/workflows/automation.yml/badge.svg)](https://github.com/your-org/automation-framework/actions/workflows/automation.yml)
![Java](https://img.shields.io/badge/Java-17-blue?logo=java)
![Selenium](https://img.shields.io/badge/Selenium-4.18-green?logo=selenium)
![TestNG](https://img.shields.io/badge/TestNG-7.9-red)
![REST Assured](https://img.shields.io/badge/REST--Assured-5.4-orange)
![Maven](https://img.shields.io/badge/Maven-3.9-purple?logo=apache-maven)

A production-grade, enterprise-level test automation framework built with **Java 17**, **Selenium WebDriver 4**, **TestNG**, **REST Assured**, and a full **GitHub Actions CI/CD pipeline**.

---

## 📋 Table of Contents

- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Quick Start](#-quick-start)
- [Configuration](#-configuration)
- [Running Tests](#-running-tests)
- [Test Suites & Groups](#-test-suites--groups)
- [Reports](#-reports)
- [CI/CD Pipeline](#-cicd-pipeline)
- [Framework Architecture](#-framework-architecture)
- [Contributing](#-contributing)

---

## 🛠️ Tech Stack

| Component          | Technology              | Version |
|--------------------|-------------------------|---------|
| Language           | Java                    | 17      |
| Test Runner        | TestNG                  | 7.9     |
| UI Automation      | Selenium WebDriver      | 4.18    |
| Driver Management  | WebDriverManager        | 5.7     |
| API Testing        | REST Assured            | 5.4     |
| Build Tool         | Maven                   | 3.9+    |
| Reporting          | Extent Reports          | 5.1     |
| Logging            | Logback + SLF4J         | 2.x     |
| CI/CD              | GitHub Actions          | —       |
| Design Pattern     | Page Object Model (POM) | —       |

---

## 📁 Project Structure

```
automation-framework/
│
├── pom.xml                                # Maven build descriptor
├── README.md
├── .gitignore
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── driver/
│   │   │   │   └── DriverFactory.java     # Thread-safe WebDriver lifecycle
│   │   │   ├── utils/
│   │   │   │   ├── ConfigReader.java      # config.properties loader
│   │   │   │   ├── WaitUtils.java         # Explicit wait helpers
│   │   │   │   └── ScreenshotUtils.java   # Screenshot capture
│   │   │   └── api/
│   │   │       └── APIClient.java         # REST Assured wrapper
│   │   └── resources/
│   │       └── config.properties          # Environment configuration
│   │
│   └── test/
│       ├── java/
│       │   ├── base/
│       │   │   └── BaseTest.java          # Test setup / teardown / reporting
│       │   ├── pages/
│       │   │   └── LoginPage.java         # Login page POM
│       │   ├── tests/
│       │   │   └── LoginTest.java         # UI login test cases
│       │   └── api/
│       │       └── UserAPITest.java       # REST API test cases
│       └── resources/
│           ├── testng.xml                 # TestNG suite definition
│           └── testdata.json             # External test data
│
├── reports/                               # Generated HTML reports & screenshots
├── .github/
│   └── workflows/
│       └── automation.yml                 # GitHub Actions CI pipeline
└── target/                                # Maven build output
```

---

## ✅ Prerequisites

| Requirement | Version     |
|-------------|-------------|
| Java (JDK)  | 17 or later |
| Maven       | 3.9 or later|
| Chrome / Firefox / Edge | Latest stable |
| Git         | Any         |

> WebDriverManager automatically downloads the matching browser driver binary — no manual `chromedriver` setup needed.

---

## ⚡ Quick Start

```bash
# 1. Clone the repository
git clone https://github.com/your-org/automation-framework.git
cd automation-framework

# 2. Run all tests (headless Chrome by default)
mvn clean test

# 3. Open the HTML report
open reports/ExtentReport.html
```

---

## ⚙️ Configuration

All runtime settings live in `src/main/resources/config.properties`:

```properties
base.url=https://the-internet.herokuapp.com
api.base.url=https://reqres.in/api
browser=chrome
headless=true
explicit.wait=15
```

### Overriding via JVM system properties

Any property can be overridden at runtime without changing the file:

```bash
mvn clean test -Dbrowser=firefox -Dheadless=false -Denv=staging
```

### Using environment variables in CI

Sensitive values (credentials, tokens) should **never** be committed. Pass them as GitHub Actions secrets:

```yaml
env:
  LOGIN_PASSWORD: ${{ secrets.LOGIN_PASSWORD }}
```

---

## ▶️ Running Tests

### Run all tests
```bash
mvn clean test
```

### Run specific browser
```bash
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge
```

### Run in headed mode (shows browser window)
```bash
mvn clean test -Dheadless=false
```

### Run by TestNG group
```bash
mvn clean test -Dgroups=smoke        # Smoke tests only
mvn clean test -Dgroups=api          # API tests only
mvn clean test -Dgroups=regression   # Full regression
```

### Run a single test class
```bash
mvn clean test -Dtest=LoginTest
mvn clean test -Dtest=UserAPITest
```

### Run a single test method
```bash
mvn clean test -Dtest=LoginTest#validLogin_shouldSucceed
```

---

## 🏷️ Test Suites & Groups

| Group        | Description                                   |
|--------------|-----------------------------------------------|
| `smoke`      | Core flows; fast gate on every push           |
| `regression` | Full UI test coverage                         |
| `api`        | All REST Assured API tests                    |

TestNG suite file: `src/test/resources/testng.xml`

---

## 📊 Reports

After a test run, two sets of reports are generated:

| Report                         | Location                          |
|--------------------------------|-----------------------------------|
| **Extent HTML Report**         | `reports/ExtentReport.html`       |
| **TestNG Surefire XML/HTML**   | `target/surefire-reports/`        |
| **Failure Screenshots**        | `reports/screenshots/`            |

Open the Extent report in any browser for a rich, interactive dashboard:

```bash
open reports/ExtentReport.html          # macOS
start reports/ExtentReport.html         # Windows
xdg-open reports/ExtentReport.html      # Linux
```

---

## 🔄 CI/CD Pipeline

The GitHub Actions pipeline (`.github/workflows/automation.yml`) provides two jobs:

### `build-and-test`
Runs on every push and pull request:
1. Checkout source
2. Set up Java 17 (Temurin)
3. Cache Maven dependencies
4. Install Chrome (+ Firefox if selected)
5. `mvn clean test`
6. Upload Extent Report as artifact
7. Upload TestNG XML results
8. Upload failure screenshots (on failure only)
9. Publish native GitHub test summary

### `api-only` (PR fast gate)
Runs only on pull requests — executes API tests independently for rapid feedback without a browser.

### Manual trigger with options

Navigate to **Actions → Automation Framework CI → Run workflow** to choose:
- Browser (`chrome` / `firefox` / `edge`)
- TestNG groups
- Headless mode

### Required GitHub Secrets

| Secret           | Description                |
|------------------|----------------------------|
| `LOGIN_USERNAME` | AUT login username         |
| `LOGIN_PASSWORD` | AUT login password         |

---

## 🏗️ Framework Architecture

### Thread-Safe WebDriver (`DriverFactory`)

Uses `ThreadLocal<WebDriver>` ensuring each parallel test thread gets its own isolated browser instance with no cross-contamination.

### Page Object Model

Each page of the application has a corresponding Page Object class under `src/test/java/pages/`. Page Objects:
- Declare locators using `@FindBy` (PageFactory)
- Expose **actions** (`login()`, `clickSubmit()`) not raw Selenium calls
- Use `WaitUtils` internally for all element interactions
- Return `this` (or the next page) for fluent chaining

### BaseTest

All UI test classes extend `BaseTest`, which handles:
- `@BeforeSuite` / `@AfterSuite` — Extent Reports lifecycle
- `@BeforeMethod` — browser init, page load timeout, window maximise
- `@AfterMethod` — screenshot on failure, Extent logging, driver quit

### APIClient

A thin REST Assured wrapper that:
- Accepts the base URI from `config.properties`
- Sets default `Content-Type: application/json` and `Accept: application/json`
- Exposes `get()`, `post()`, `put()`, `patch()`, `delete()` helpers
- Supports bearer-token auth and custom headers

---

## 🤝 Contributing

1. Fork the repository and create a feature branch: `git checkout -b feature/my-new-test`
2. Follow the existing Page Object Model and naming conventions
3. Add or update the relevant test group tags (`@Test(groups = {...})`)
4. Ensure `mvn clean test -Dgroups=smoke` passes before opening a PR
5. Submit your pull request against the `develop` branch

---

## 📄 License

This project is licensed under the MIT License — see [LICENSE](LICENSE) for details.
