package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.ConfigReader;

/**
 * LoginTest covers positive and negative login scenarios for the application
 * under test.
 *
 * <p>Tested against: https://the-internet.herokuapp.com/login
 *
 * <p>Test strategy:
 * <ul>
 *   <li>TC_LOGIN_001 – valid credentials → successful login</li>
 *   <li>TC_LOGIN_002 – invalid password → error message shown</li>
 *   <li>TC_LOGIN_003 – blank username → validation error</li>
 *   <li>TC_LOGIN_004 – blank password → validation error</li>
 *   <li>TC_LOGIN_005 – data-driven: multiple invalid credential sets</li>
 * </ul>
 */
public class LoginTest extends BaseTest {

    // -------------------------------------------------------------------------
    // Test setup
    // -------------------------------------------------------------------------

    @BeforeClass(alwaysRun = true)
    public void classSetup() {
        // Class-level setup (if any) goes here.
        // Per-test driver init is handled by BaseTest.setUp().
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    /**
     * TC_LOGIN_001: Valid credentials should log the user in successfully.
     */
    @Test(
        testName  = "TC_LOGIN_001",
        description = "Verify that a user can log in with valid credentials",
        priority  = 1,
        groups    = {"smoke", "regression"}
    )
    public void validLogin_shouldSucceed() {
        String username = ConfigReader.get("login.username");
        String password = ConfigReader.get("login.password");

        navigateTo(LoginPage.PAGE_PATH);
        LoginPage loginPage = new LoginPage();

        Assert.assertTrue(loginPage.isPageLoaded(),
            "Login page should be loaded before interacting.");

        loginPage.login(username, password);

        Assert.assertTrue(loginPage.isLoginSuccessful(),
            "Expected success flash message after valid login.");
        Assert.assertTrue(loginPage.getFlashMessageText().toLowerCase()
            .contains("you logged into a secure area"),
            "Success message text does not match expected content.");

        getExtentTest().pass("Valid login succeeded — flash message confirmed.");
    }

    /**
     * TC_LOGIN_002: Invalid password should display an error message.
     */
    @Test(
        testName  = "TC_LOGIN_002",
        description = "Verify that an invalid password shows an error message",
        priority  = 2,
        groups    = {"regression"}
    )
    public void invalidPassword_shouldShowError() {
        navigateTo(LoginPage.PAGE_PATH);
        LoginPage loginPage = new LoginPage();

        loginPage.login("tomsmith", "WrongPassword123!");

        Assert.assertTrue(loginPage.isLoginError(),
            "Expected error flash message for invalid password.");
        String message = loginPage.getFlashMessageText();
        Assert.assertTrue(message.toLowerCase().contains("your password is invalid"),
            "Error message text does not match. Actual: " + message);

        getExtentTest().pass("Invalid password correctly produced an error message.");
    }

    /**
     * TC_LOGIN_003: Blank username should prevent login.
     */
    @Test(
        testName  = "TC_LOGIN_003",
        description = "Verify that a blank username field produces an error",
        priority  = 3,
        groups    = {"regression"}
    )
    public void blankUsername_shouldShowError() {
        navigateTo(LoginPage.PAGE_PATH);
        LoginPage loginPage = new LoginPage();

        loginPage.login("", "SomePassword!");

        Assert.assertTrue(loginPage.isLoginError(),
            "Expected error flash message when username is blank.");
        String message = loginPage.getFlashMessageText();
        Assert.assertFalse(message.isEmpty(),
            "Flash message should not be empty for blank-username submission.");

        getExtentTest().pass("Blank username correctly produced an error message.");
    }

    /**
     * TC_LOGIN_004: Blank password should prevent login.
     */
    @Test(
        testName  = "TC_LOGIN_004",
        description = "Verify that a blank password field produces an error",
        priority  = 4,
        groups    = {"regression"}
    )
    public void blankPassword_shouldShowError() {
        navigateTo(LoginPage.PAGE_PATH);
        LoginPage loginPage = new LoginPage();

        loginPage.login("tomsmith", "");

        Assert.assertTrue(loginPage.isLoginError(),
            "Expected error flash message when password is blank.");

        getExtentTest().pass("Blank password correctly produced an error message.");
    }

    /**
     * TC_LOGIN_005: Data-driven test — multiple invalid credential combinations.
     */
    @Test(
        testName  = "TC_LOGIN_005",
        description = "Data-driven: multiple invalid credential sets should all fail",
        priority  = 5,
        groups    = {"regression"},
        dataProvider = "invalidCredentials"
    )
    public void invalidCredentials_shouldAlwaysFail(String username, String password,
                                                     String scenario) {
        navigateTo(LoginPage.PAGE_PATH);
        LoginPage loginPage = new LoginPage();

        loginPage.login(username, password);

        Assert.assertTrue(loginPage.isLoginError(),
            "Expected login error for scenario: " + scenario);
        getExtentTest().info("Scenario '" + scenario + "' correctly rejected.");
    }

    // -------------------------------------------------------------------------
    // Data providers
    // -------------------------------------------------------------------------

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentialsProvider() {
        return new Object[][] {
            { "wronguser",  "wrongpass",              "unknown user + wrong password" },
            { "tomsmith",   "wrongpass",              "valid user + wrong password"   },
            { "",           "",                        "blank username + blank password"},
            { "TOMSMITH",   "SuperSecretPassword!",   "uppercase username (case test)"},
        };
    }
}
