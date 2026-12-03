package com.bank.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model for {@code login.html}.
 */
public class LoginPage {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-btn");
    private final By errorBanner = By.id("error-msg");

    /**
     * Constructs a LoginPage bound to the active WebDriver.
     *
     * @param driver Selenium WebDriver
     */
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    /**
     * Navigates to the login page.
     *
     * @param baseUrl base server URL (e.g. {@code http://localhost:8080})
     */
    public void open(String baseUrl) {
        driver.get(baseUrl + "/login.html");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
    }

    /**
     * Enters credentials and clicks the sign-in button.
     *
     * @param username username
     * @param password plain-text password
     */
    public void login(String username, String password) {
        WebElement userEl = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        userEl.clear();
        userEl.sendKeys(username);

        WebElement passEl = driver.findElement(passwordInput);
        passEl.clear();
        passEl.sendKeys(password);

        driver.findElement(loginButton).click();
    }

    /**
     * Waits for and returns the visible error message text.
     *
     * @return error alert message
     */
    public String getErrorMessage() {
        WebElement err = wait.until(ExpectedConditions.visibilityOfElementLocated(errorBanner));
        return err.getText().trim();
    }
}
