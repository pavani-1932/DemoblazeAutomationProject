package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * Page Object Model for DemoBlaze Login Page
 * Covers TC01–TC05 test cases
 */
public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // =======================
    // Locators
    // =======================
    private By loginButton = By.xpath("//a[@id='login2']");
    private By usernameField = By.xpath("//input[@id='loginusername']");
    private By passwordField = By.xpath("//input[@id='loginpassword']");
    private By confirmLoginButton = By.xpath("//button[normalize-space()='Log in']");
    private By welcomeText = By.xpath("//a[@id='nameofuser']");

    // =======================
    // Constructor
    // =======================
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // =======================
    // Page Actions / Methods
    // =======================

    /**
     * Opens the login modal popup
     */
    public void openLoginPopup() {
        try {
            driver.findElement(loginButton).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
            System.out.println("🟢 Login popup opened successfully.");
        } catch (Exception e) {
            System.out.println("⚠️ Unable to open login popup: " + e.getMessage());
        }
    }

    /**
     * Enters credentials (username and password)
     */
    public void enterCredentials(String username, String password) {
        try {
            WebElement user = driver.findElement(usernameField);
            WebElement pass = driver.findElement(passwordField);
            user.clear();
            user.sendKeys(username);
            pass.clear();
            pass.sendKeys(password);
            System.out.println("🟢 Entered credentials: " + username);
        } catch (NoSuchElementException e) {
            System.out.println("⚠️ Login fields not found: " + e.getMessage());
        }
    }

    /**
     * Clicks the 'Log in' button
     */
    public void clickLogin() {
        try {
            driver.findElement(confirmLoginButton).click();
            System.out.println("🟢 Clicked Login button.");
        } catch (Exception e) {
            System.out.println("⚠️ Failed to click Login: " + e.getMessage());
        }
    }

    /**
     * Gets the welcome text (visible after valid login)
     */
    public String getWelcomeText() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeText));
            String welcomeMsg = driver.findElement(welcomeText).getText();
            System.out.println("🟢 Welcome message: " + welcomeMsg);
            return welcomeMsg;
        } catch (TimeoutException e) {
            return "";
        }
    }

    /**
     * Handles and returns alert text (wrong password / empty fields / invalid email)
     */
    public String getAlertMessage() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String alertText = alert.getText();
            alert.accept();
            System.out.println("🟡 Alert message: " + alertText);
            return alertText;
        } catch (TimeoutException e) {
            return "";
        }
    }

    /**
     * TC05: Verifies if password field hides (masks) input characters
     */
    public boolean isPasswordMasked() {
        try {
            WebElement passwordInput = driver.findElement(passwordField);
            String type = passwordInput.getAttribute("type");
            System.out.println("🟣 Password field type attribute: " + type);
            return type.equalsIgnoreCase("password");
        } catch (NoSuchElementException e) {
            System.out.println("⚠️ Password field not found: " + e.getMessage());
            return false;
        }
    }

    /**
     * Convenience: Checks if login popup is visible (useful for debugging)
     */
    public boolean isLoginPopupDisplayed() {
        try {
            return driver.findElement(usernameField).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }
}
