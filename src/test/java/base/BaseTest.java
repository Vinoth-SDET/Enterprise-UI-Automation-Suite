package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.ConfigReader;
import utils.ScreenshotUtils;

/**
 * BaseTest is the parent class for all UI test classes.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>WebDriver lifecycle: init before each test, quit after</li>
 *   <li>Extent Reports: suite-level setup and test-level logging</li>
 *   <li>Screenshot on failure: automatically captured in {@code @AfterMethod}</li>
 *   <li>Exposes protected {@code driver()} accessor for subclasses</li>
 * </ul>
 *
 * Subclasses should only override test methods annotated with {@code @Test}.
 */
public class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    // Extent Reports (shared at suite level)
    private static ExtentReports extent;
    // Per-thread test node to support parallel execution
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    // -------------------------------------------------------------------------
    // Suite-level setup / teardown
    // -------------------------------------------------------------------------

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {
        log.info("=== Test Suite starting ===");
        extent = createExtentReports();
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        if (extent != null) {
            extent.flush();
            log.info("Extent Reports flushed to '{}'.",
                ConfigReader.get("extent.report.path", "reports/ExtentReport.html"));
        }
        log.info("=== Test Suite complete ===");
    }

    // -------------------------------------------------------------------------
    // Per-test setup / teardown
    // -------------------------------------------------------------------------

    /**
     * Initialises WebDriver and creates an Extent test node before each test.
     *
     * @param result injected TestNG result (used to read test name / description)
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String browser  = ConfigReader.get("browser", "chrome");
        boolean headless = ConfigReader.getBoolean("headless", true);

        log.info("Starting test '{}' on browser='{}' headless={}", testName, browser, headless);
        DriverFactory.initDriver(browser, headless);

        // Configure page load and implicit wait timeouts
        int pageLoadTimeout = ConfigReader.getInt("page.load.timeout");
        int implicitWait    = ConfigReader.getInt("implicit.wait");
        driver().manage().timeouts()
            .pageLoadTimeout(java.time.Duration.ofSeconds(pageLoadTimeout));
        if (implicitWait > 0) {
            driver().manage().timeouts()
                .implicitlyWait(java.time.Duration.ofSeconds(implicitWait));
        }
        driver().manage().window().maximize();

        // Extent Reports node
        ExtentTest test = extent.createTest(testName,
            result.getMethod().getDescription());
        extentTest.set(test);
        extentTest.get().log(Status.INFO,
            "Test started | browser: " + browser + " | headless: " + headless);
    }

    /**
     * Captures a screenshot on failure, logs result to Extent Reports,
     * and quits the WebDriver after each test.
     *
     * @param result injected TestNG result
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("Test FAILED: '{}'", testName);
            String screenshotPath = ScreenshotUtils.captureScreenshot(testName);
            if (screenshotPath != null && extentTest.get() != null) {
                extentTest.get().fail(result.getThrowable());
                try {
                    extentTest.get().addScreenCaptureFromPath(screenshotPath,
                        "Failure screenshot");
                } catch (Exception e) {
                    log.warn("Could not attach screenshot to Extent report: {}", e.getMessage());
                }
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            log.info("Test PASSED: '{}'", testName);
            if (extentTest.get() != null) {
                extentTest.get().pass("Test passed.");
            }
        } else {
            log.warn("Test SKIPPED: '{}'", testName);
            if (extentTest.get() != null) {
                extentTest.get().skip("Test was skipped.");
            }
        }

        DriverFactory.quitDriver();
        extentTest.remove();
    }

    // -------------------------------------------------------------------------
    // Protected helpers for subclasses
    // -------------------------------------------------------------------------

    /**
     * Returns the WebDriver instance for the current thread.
     *
     * @return WebDriver
     */
    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    /**
     * Returns the Extent test node for the current test (useful for logging
     * custom steps from subclasses).
     *
     * @return ExtentTest
     */
    protected ExtentTest getExtentTest() {
        return extentTest.get();
    }

    /**
     * Navigates to a URL that is resolved relative to the configured
     * {@code base.url}.
     *
     * @param path relative path (e.g. "/login")
     */
    protected void navigateTo(String path) {
        String url = ConfigReader.get("base.url") + path;
        log.info("Navigating to: {}", url);
        driver().get(url);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static ExtentReports createExtentReports() {
        String reportPath = ConfigReader.get("extent.report.path",
            "reports/ExtentReport.html");
        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("Automation Test Report");
        spark.config().setReportName("Regression Suite");
        spark.config().setEncoding("utf-8");

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(spark);
        reports.setSystemInfo("Framework", "Selenium + TestNG");
        reports.setSystemInfo("Java", System.getProperty("java.version"));
        reports.setSystemInfo("OS", System.getProperty("os.name"));
        reports.setSystemInfo("Browser", ConfigReader.get("browser", "chrome"));
        reports.setSystemInfo("Environment", ConfigReader.get("env", "qa"));
        return reports;
    }
}
