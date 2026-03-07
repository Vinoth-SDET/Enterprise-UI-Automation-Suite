package utils;

import driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtils captures and saves screenshots for evidence and failure
 * analysis.  Screenshots are saved under the {@code reports/screenshots/}
 * directory with a timestamped filename.
 *
 * <pre>
 *   String path = ScreenshotUtils.captureScreenshot("loginPage");
 *   byte[] bytes = ScreenshotUtils.captureAsBytes();
 * </pre>
 */
public class ScreenshotUtils {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP_FMT =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final String SCREENSHOT_DIR =
        ConfigReader.get("screenshot.dir", "reports/screenshots");

    private ScreenshotUtils() {
        // Utility class — prevent instantiation
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Captures a screenshot and saves it to disk.
     *
     * @param testName logical name used in the filename (e.g. "loginFailed")
     * @return absolute path to the saved screenshot, or {@code null} on failure
     */
    public static String captureScreenshot(String testName) {
        WebDriver driver = getDriverSafely();
        if (driver == null) return null;

        try {
            byte[] screenshotBytes = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.BYTES);

            Path targetPath = buildTargetPath(testName);
            Files.createDirectories(targetPath.getParent());
            Files.write(targetPath, screenshotBytes);

            String absolutePath = targetPath.toAbsolutePath().toString();
            log.info("Screenshot saved: {}", absolutePath);
            return absolutePath;

        } catch (IOException e) {
            log.error("Failed to save screenshot for '{}': {}", testName, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Captures a screenshot and copies it to a custom destination path.
     *
     * @param testName    logical name used as an intermediate filename
     * @param destination full destination file path
     * @return absolute path to the copied file, or {@code null} on failure
     */
    public static String captureScreenshot(String testName, String destination) {
        WebDriver driver = getDriverSafely();
        if (driver == null) return null;

        try {
            File srcFile = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.FILE);
            Path destPath = Paths.get(destination);
            Files.createDirectories(destPath.getParent());
            Files.copy(srcFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);

            String absolutePath = destPath.toAbsolutePath().toString();
            log.info("Screenshot saved to custom destination: {}", absolutePath);
            return absolutePath;

        } catch (IOException e) {
            log.error("Failed to save screenshot to '{}': {}", destination, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Captures a screenshot and returns the raw bytes (useful for embedding
     * in Extent Reports or Allure reports).
     *
     * @return PNG bytes, or an empty byte array on failure
     */
    public static byte[] captureAsBytes() {
        WebDriver driver = getDriverSafely();
        if (driver == null) return new byte[0];

        try {
            byte[] bytes = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.BYTES);
            log.debug("Screenshot captured as byte array ({} bytes).", bytes.length);
            return bytes;
        } catch (Exception e) {
            log.error("Failed to capture screenshot as bytes: {}", e.getMessage(), e);
            return new byte[0];
        }
    }

    /**
     * Captures a screenshot as a Base64-encoded string (useful for inline
     * HTML report embedding).
     *
     * @return Base64 string, or an empty string on failure
     */
    public static String captureAsBase64() {
        WebDriver driver = getDriverSafely();
        if (driver == null) return "";

        try {
            String base64 = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.BASE64);
            log.debug("Screenshot captured as Base64 string.");
            return base64;
        } catch (Exception e) {
            log.error("Failed to capture screenshot as Base64: {}", e.getMessage(), e);
            return "";
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static Path buildTargetPath(String testName) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FMT);
        String filename = sanitise(testName) + "_" + timestamp + ".png";
        return Paths.get(SCREENSHOT_DIR, filename);
    }

    private static String sanitise(String name) {
        // Replace any characters that are invalid in filenames
        return name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }

    private static WebDriver getDriverSafely() {
        try {
            return DriverFactory.getDriver();
        } catch (IllegalStateException e) {
            log.warn("Cannot capture screenshot: WebDriver is not initialised.");
            return null;
        }
    }
}
