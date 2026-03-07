package pages;

import driver.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.WaitUtils;

/**
 * LoginPage is the Page Object for the Login screen of the application under
 * test ({@code /login}).
 *
 * <p>It encapsulates all locator definitions and page-specific actions so that
 * test classes remain free of raw Selenium API calls.
 *
 * <p>Tested against: https://the-internet.herokuapp.com/login
 */
public class LoginPage {

    private static final Logger log = LoggerFactory.getLogger(LoginPage.class);

    // -------------------------------------------------------------------------
    // Page URL
    // -------------------------------------------------------------------------
    public static final String PAGE_PATH = "/login";

    // -------------------------------------------------------------------------
    // Locators (PageFactory @FindBy)
    // -------------------------------------------------------------------------

    @FindBy(id = "username")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    @FindBy(id = "flash")
    private WebElement flashMessage;

    @FindBy(css = ".flash.success")
    private WebElement successFlash;

    @FindBy(css = ".flash.error")
    private WebElement errorFlash;

    // By-locators for use with explicit waits
    private static final By FLASH_MESSAGE = By.id("flash");
    private static final By SUCCESS_FLASH = By.cssSelector(".flash.success");

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public LoginPage() {
        WebDriver driver = DriverFactory.getDriver();
        PageFactory.initElements(driver, this);
        log.debug("LoginPage instantiated.");
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    /**
     * Enters the username into the username field.
     *
     * @param username username string
     * @return this LoginPage (for fluent chaining)
     */
    public LoginPage enterUsername(String username) {
        log.info("Entering username: '{}'", username);
        WaitUtils.waitForVisible(usernameInput).clear();
        usernameInput.sendKeys(username);
        return this;
    }

    /**
     * Enters the password into the password field.
     *
     * @param password password string
     * @return this LoginPage (for fluent chaining)
     */
    public LoginPage enterPassword(String password) {
        log.info("Entering password (masked).");
        WaitUtils.waitForVisible(passwordInput).clear();
        passwordInput.sendKeys(password);
        return this;
    }

    /**
     * Clicks the login / submit button.
     *
     * @return this LoginPage (post-submit state may vary; caller asserts)
     */
    public LoginPage clickLogin() {
        log.info("Clicking login button.");
        WaitUtils.waitForClickable(loginButton).click();
        return this;
    }

    /**
     * Convenience method: fills credentials and clicks login.
     *
     * @param username username string
     * @param password password string
     * @return this LoginPage
     */
    public LoginPage login(String username, String password) {
        return enterUsername(username)
            .enterPassword(password)
            .clickLogin();
    }

    // -------------------------------------------------------------------------
    // State-query methods
    // -------------------------------------------------------------------------

    /**
     * Returns the text of the flash message (success or error).
     *
     * @return flash message text (trimmed), or empty string if not visible
     */
    public String getFlashMessageText() {
        try {
            WebElement flash = WaitUtils.waitForVisible(FLASH_MESSAGE);
            // Strip the '×' close-button character that Herokuapp appends
            return flash.getText().replace("×", "").trim();
        } catch (Exception e) {
            log.warn("Flash message not visible: {}", e.getMessage());
            return "";
        }
    }

    /**
     * Returns {@code true} if the success flash is displayed.
     *
     * @return boolean
     */
    public boolean isLoginSuccessful() {
        try {
            WaitUtils.waitForVisible(SUCCESS_FLASH);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns {@code true} if the error flash is displayed.
     *
     * @return boolean
     */
    public boolean isLoginError() {
        try {
            WebElement flash = WaitUtils.waitForVisible(FLASH_MESSAGE);
            return flash.getAttribute("class") != null
                && flash.getAttribute("class").contains("error");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the current page title.
     *
     * @return page title string
     */
    public String getPageTitle() {
        return DriverFactory.getDriver().getTitle();
    }

    /**
     * Returns {@code true} when the login form is fully loaded.
     *
     * @return boolean
     */
    public boolean isPageLoaded() {
        try {
            return WaitUtils.waitForVisible(usernameInput).isDisplayed()
                && WaitUtils.waitForVisible(passwordInput).isDisplayed()
                && WaitUtils.waitForVisible(loginButton).isDisplayed();
        } catch (Exception e) {
            log.warn("Login page elements not found: {}", e.getMessage());
            return false;
        }
    }
}
