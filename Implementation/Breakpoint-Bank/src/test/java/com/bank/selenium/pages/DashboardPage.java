package com.bank.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model for {@code dashboard.html}.
 */
public class DashboardPage {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By balanceText = By.id("balance");
    private final By accountSelect = By.id("account-select");
    private final By newAccountType = By.id("new-account-type");
    private final By newAccountInitial = By.id("new-account-initial");
    private final By ownerUsernameInput = By.id("owner-username");
    private final By createAccountBtn = By.id("create-account-btn");
    private final By depositAmountInput = By.id("deposit-amount");
    private final By depositBtn = By.id("deposit-btn");
    private final By withdrawAmountInput = By.id("withdraw-amount");
    private final By withdrawBtn = By.id("withdraw-btn");
    private final By transferToInput = By.id("transfer-to");
    private final By transferAmountInput = By.id("transfer-amount");
    private final By transferBtn = By.id("transfer-btn");
    private final By historyTable = By.id("history-table");
    private final By historyRows = By.cssSelector("#history-table tbody tr");
    private final By errorBanner = By.id("error-msg");
    private final By successBanner = By.id("success-msg");
    private final By logoutBtn = By.id("logout-btn");

    /**
     * Constructs a DashboardPage bound to the active WebDriver.
     *
     * @param driver Selenium WebDriver
     */
    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    /**
     * Waits until the dashboard page and account balance element are visible.
     */
    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("dashboard.html"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(balanceText));
    }

    /**
     * Returns the currently displayed account balance text.
     *
     * @return balance string (e.g. {@code 1000.00})
     */
    public String getBalance() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(balanceText)).getText().trim();
    }

    /**
     * Waits until the balance equals the expected formatted amount.
     *
     * @param expectedBalance expected balance string
     */
    public void waitForBalance(String expectedBalance) {
        wait.until(ExpectedConditions.textToBe(balanceText, expectedBalance));
    }

    /**
     * Selects an account from the active account dropdown.
     *
     * @param accountNumber account number value
     */
    public void selectAccount(String accountNumber) {
        Select select = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(accountSelect)));
        select.selectByValue(accountNumber);
    }

    /**
     * Creates a new account through the dashboard form.
     *
     * @param type    SAVINGS or CHECKING
     * @param initial initial deposit string
     */
    public void createAccount(String type, String initial) {
        createAccount(type, initial, null);
    }

    /**
     * Creates a new account through the dashboard form, optionally specifying an owner username (ADMIN only).
     *
     * @param type          SAVINGS or CHECKING
     * @param initial       initial deposit string
     * @param ownerUsername optional target customer username
     */
    public void createAccount(String type, String initial, String ownerUsername) {
        new Select(driver.findElement(newAccountType)).selectByValue(type);
        WebElement initEl = driver.findElement(newAccountInitial);
        initEl.clear();
        initEl.sendKeys(initial);
        if (ownerUsername != null) {
            WebElement ownerEl = wait.until(ExpectedConditions.visibilityOfElementLocated(ownerUsernameInput));
            ownerEl.clear();
            ownerEl.sendKeys(ownerUsername);
        }
        driver.findElement(createAccountBtn).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(successBanner));
    }

    /**
     * Checks whether the admin-only {@code #owner-username} field is currently visible.
     *
     * @return true if visible
     */
    public boolean isOwnerUsernameVisible() {
        return driver.findElement(ownerUsernameInput).isDisplayed();
    }

    /**
     * Performs a deposit on the active account.
     *
     * @param amount deposit amount
     */
    public void deposit(String amount) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(depositAmountInput));
        input.clear();
        input.sendKeys(amount);
        driver.findElement(depositBtn).click();
    }

    /**
     * Performs a withdrawal on the active account.
     *
     * @param amount withdrawal amount
     */
    public void withdraw(String amount) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(withdrawAmountInput));
        input.clear();
        input.sendKeys(amount);
        driver.findElement(withdrawBtn).click();
    }

    /**
     * Performs a transfer from the active account to {@code targetAccount}.
     *
     * @param targetAccount destination account number
     * @param amount        transfer amount
     */
    public void transfer(String targetAccount, String amount) {
        WebElement targetEl = wait.until(ExpectedConditions.visibilityOfElementLocated(transferToInput));
        targetEl.clear();
        targetEl.sendKeys(targetAccount);

        WebElement amountEl = driver.findElement(transferAmountInput);
        amountEl.clear();
        amountEl.sendKeys(amount);

        driver.findElement(transferBtn).click();
    }

    /**
     * Waits for and returns the visible error message.
     *
     * @return error alert text
     */
    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorBanner)).getText().trim();
    }

    /**
     * Returns the full text inside the transaction history table.
     *
     * @return table text
     */
    public String getHistoryText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(historyTable)).getText();
    }

    /**
     * Returns the number of rows currently rendered in the history table body.
     *
     * @return row count
     */
    public int getHistoryRowCount() {
        return driver.findElements(historyRows).size();
    }

    /**
     * Logs out of the dashboard.
     */
    public void logout() {
        driver.findElement(logoutBtn).click();
        wait.until(ExpectedConditions.urlContains("login.html"));
    }
}
