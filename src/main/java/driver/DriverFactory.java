package driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * DriverFactory manages WebDriver instantiation using the ThreadLocal pattern
 * to ensure thread-safety during parallel test execution.
 *
 * Usage:
 *   DriverFactory.initDriver("chrome", true);
 *   WebDriver driver = DriverFactory.getDriver();
 *   DriverFactory.quitDriver();
 */
public class DriverFactory {

    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverFactory() {
        // Utility class — prevent instantiation
    }

    /**
     * Initialises a WebDriver instance for the given browser.
     *
     * @param browser  "chrome" | "firefox" | "edge"
     * @param headless run in headless mode when true
     */
    public static void initDriver(String browser, boolean headless) {
        if (driverThreadLocal.get() != null) {
            log.warn("Driver already initialised for this thread. Skipping re-initialisation.");
            return;
        }

        WebDriver driver;
        String browserLower = browser.trim().toLowerCase();
        log.info("Initialising '{}' driver (headless={}).", browserLower, headless);

        switch (browserLower) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("-headless");
                driver = new FirefoxDriver(firefoxOptions);
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new");
                driver = new EdgeDriver(edgeOptions);
            }
            default -> {
                // Default: Chrome
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = buildChromeOptions(headless);
                driver = new ChromeDriver(chromeOptions);
            }
        }

        driverThreadLocal.set(driver);
        log.info("WebDriver initialised successfully: {}", driver.getClass().getSimpleName());
    }

    /**
     * Returns the WebDriver instance bound to the current thread.
     *
     * @return WebDriver instance
     * @throws IllegalStateException if the driver has not been initialised
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException(
                "WebDriver is not initialised for this thread. Call initDriver() first.");
        }
        return driver;
    }

    /**
     * Quits the current thread's WebDriver and removes it from ThreadLocal.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Quitting WebDriver for thread: {}", Thread.currentThread().getName());
            driver.quit();
            driverThreadLocal.remove();
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-extensions");
        options.addArguments("--remote-allow-origins=*");
        return options;
    }
}
