package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class SignUpPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ---------------- Locators ----------------
    private By signUpLink = By.xpath("//a[@id='signin2']");
    private By usernameField = By.xpath("//input[@id='sign-username']");
    private By passwordField = By.xpath("//input[@id='sign-password']");
    private By signUpButton = By.xpath("//button[normalize-space()='Sign up']");

    // ---------------- Constructor ----------------
    public SignUpPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------------- Page Methods ----------------

    // Open Sign Up popup
    public void openSignUpPopup() {
        try {
            driver.findElement(signUpLink).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
            System.out.println("🟢 Sign-Up popup opened successfully.");
        } catch (Exception e) {
            System.out.println("⚠️ Unable to open Sign-Up popup: " + e.getMessage());
        }
    }

    // Enter credentials
    public void enterCredentials(String username, String password) {
        try {
            WebElement user = driver.findElement(usernameField);
            WebElement pass = driver.findElement(passwordField);
            user.clear();
            user.sendKeys(username);
            pass.clear();
            pass.sendKeys(password);
            System.out.println("🟢 Entered Sign-Up credentials: " + username);
        } catch (NoSuchElementException e) {
            System.out.println("⚠️ Sign-Up fields not found: " + e.getMessage());
        }
    }

    // Click Sign-Up button
    public void clickSignUp() {
        try {
            driver.findElement(signUpButton).click();
            System.out.println("🟢 Clicked Sign-Up button.");
        } catch (Exception e) {
            System.out.println("⚠️ Failed to click Sign-Up button: " + e.getMessage());
        }
    }

    // Get alert message text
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
}
