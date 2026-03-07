package utils;

import driver.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * WaitUtils provides a centralised, fluent API around Selenium's
 * {@link WebDriverWait}.  All timeouts are configurable via
 * {@code config.properties} or fall back to sensible defaults.
 *
 * <pre>
 *   WebElement btn = WaitUtils.waitForClickable(By.id("submit"));
 *   WaitUtils.waitForVisible(myElement);
 *   WaitUtils.waitForUrlContains("dashboard");
 * </pre>
 */
public class WaitUtils {

    private static final Logger log = LoggerFactory.getLogger(WaitUtils.class);

    /** Default explicit wait in seconds (overridden by config key {@code explicit.wait}) */
    private static final int DEFAULT_EXPLICIT_WAIT =
        ConfigReader.getInt("explicit.wait");

    /** Default polling interval in milliseconds */
    private static final long POLLING_MILLIS = 500L;

    private WaitUtils() {
        // Utility class — prevent instantiation
    }

    // -------------------------------------------------------------------------
    // Core factory
    // -------------------------------------------------------------------------

    /**
     * Creates a {@link WebDriverWait} using the configured default timeout.
     */
    public static WebDriverWait getWait() {
        return getWait(DEFAULT_EXPLICIT_WAIT);
    }

    /**
     * Creates a {@link WebDriverWait} with a custom timeout in seconds.
     */
    public static WebDriverWait getWait(int timeoutSeconds) {
        WebDriver driver = DriverFactory.getDriver();
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds),
                                 Duration.ofMillis(POLLING_MILLIS));
    }

    // -------------------------------------------------------------------------
    // Visibility
    // -------------------------------------------------------------------------

    /**
     * Waits until the element located by the given locator is visible.
     *
     * @param locator By locator
     * @return the visible WebElement
     */
    public static WebElement waitForVisible(By locator) {
        log.debug("Waiting for element to be visible: {}", locator);
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits until the supplied WebElement is visible.
     *
     * @param element WebElement
     * @return the visible WebElement
     */
    public static WebElement waitForVisible(WebElement element) {
        log.debug("Waiting for WebElement to be visible.");
        return getWait().until(ExpectedConditions.visibilityOf(element));
    }

    /**
     * Waits until all elements matching the locator are visible.
     *
     * @param locator By locator
     * @return list of visible WebElements
     */
    public static List<WebElement> waitForAllVisible(By locator) {
        log.debug("Waiting for all elements to be visible: {}", locator);
        return getWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // -------------------------------------------------------------------------
    // Presence
    // -------------------------------------------------------------------------

    /**
     * Waits until an element is present in the DOM (not necessarily visible).
     *
     * @param locator By locator
     * @return the present WebElement
     */
    public static WebElement waitForPresence(By locator) {
        log.debug("Waiting for element presence: {}", locator);
        return getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // -------------------------------------------------------------------------
    // Clickability
    // -------------------------------------------------------------------------

    /**
     * Waits until the element is visible and enabled (ready to click).
     *
     * @param locator By locator
     * @return the clickable WebElement
     */
    public static WebElement waitForClickable(By locator) {
        log.debug("Waiting for element to be clickable: {}", locator);
        return getWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits until the supplied WebElement is clickable.
     *
     * @param element WebElement
     * @return the clickable WebElement
     */
    public static WebElement waitForClickable(WebElement element) {
        log.debug("Waiting for WebElement to be clickable.");
        return getWait().until(ExpectedConditions.elementToBeClickable(element));
    }

    // -------------------------------------------------------------------------
    // Invisibility / Staleness
    // -------------------------------------------------------------------------

    /**
     * Waits until the element located by the given locator is invisible.
     *
     * @param locator By locator
     * @return true when invisible
     */
    public static boolean waitForInvisible(By locator) {
        log.debug("Waiting for element to be invisible: {}", locator);
        return getWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits until the element is stale (removed from the DOM).
     *
     * @param element WebElement
     * @return true when stale
     */
    public static boolean waitForStaleness(WebElement element) {
        log.debug("Waiting for element staleness.");
        return getWait().until(ExpectedConditions.stalenessOf(element));
    }

    // -------------------------------------------------------------------------
    // URL / Title conditions
    // -------------------------------------------------------------------------

    /**
     * Waits until the page URL contains the given fragment.
     *
     * @param urlFragment partial URL string
     */
    public static void waitForUrlContains(String urlFragment) {
        log.debug("Waiting for URL to contain: '{}'", urlFragment);
        getWait().until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Waits until the page title contains the given text.
     *
     * @param titleFragment partial title string
     */
    public static void waitForTitleContains(String titleFragment) {
        log.debug("Waiting for title to contain: '{}'", titleFragment);
        getWait().until(ExpectedConditions.titleContains(titleFragment));
    }

    // -------------------------------------------------------------------------
    // Text conditions
    // -------------------------------------------------------------------------

    /**
     * Waits until the element's visible text contains the expected string.
     *
     * @param locator  By locator
     * @param text     expected text fragment
     */
    public static void waitForTextPresent(By locator, String text) {
        log.debug("Waiting for text '{}' in element: {}", text, locator);
        getWait().until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    // -------------------------------------------------------------------------
    // Custom condition
    // -------------------------------------------------------------------------

    /**
     * Applies any custom {@link ExpectedCondition}.
     *
     * @param condition custom expected condition
     * @param <T>       return type
     * @return result of the condition
     */
    public static <T> T waitFor(ExpectedCondition<T> condition) {
        log.debug("Waiting for custom ExpectedCondition.");
        return getWait().until(condition);
    }

    // -------------------------------------------------------------------------
    // Hard sleep (use sparingly)
    // -------------------------------------------------------------------------

    /**
     * Pauses the current thread.  Use only when no appropriate
     * {@link ExpectedConditions} alternative exists.
     *
     * @param millis pause duration in milliseconds
     */
    public static void hardWait(long millis) {
        log.warn("hardWait({} ms) called — avoid in production tests.", millis);
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Thread interrupted during hardWait.", e);
        }
    }
}
