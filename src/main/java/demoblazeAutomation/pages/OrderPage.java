package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OrderPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ---------------- Locators ----------------
    private By placeOrderButton = By.xpath("//button[normalize-space()='Place Order']");
    private By nameField       = By.id("name");
    private By countryField    = By.id("country");
    private By cityField       = By.id("city");
    private By cardField       = By.id("card");
    private By monthField      = By.id("month");
    private By yearField       = By.id("year");
    private By purchaseButton  = By.xpath("//button[normalize-space()='Purchase']");
    private By thankYouMessage = By.xpath("//h2[normalize-space()='Thank you for your purchase!']");
    private By confirmationInfo= By.xpath("//p[contains(@class,'lead text-muted')]");
    private By loginModal      = By.id("logInModal");

    // ---------------- Constructor ----------------
    public OrderPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------------- Actions ----------------

    /** Click "Place Order" on Cart Page safely */
    public void clickPlaceOrder() {
        try {
            // ensure login modal (if any) is gone
            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(loginModal));
            } catch (TimeoutException ignored) {}

            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(placeOrderButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btn);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            System.out.println("🟢 Clicked Place Order button.");
        } catch (Exception e) {
            System.out.println("⚠️ Unable to click Place Order: " + e.getMessage());
        }
    }

    /** Fill order form details */
    public void fillOrderForm(String name, String country, String city,
                              String card, String month, String year) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(nameField));

            if (name != null && !name.isBlank())    driver.findElement(nameField).sendKeys(name);
            if (country != null && !country.isBlank()) driver.findElement(countryField).sendKeys(country);
            if (city != null && !city.isBlank())    driver.findElement(cityField).sendKeys(city);
            if (card != null && !card.isBlank())    driver.findElement(cardField).sendKeys(card);
            if (month != null && !month.isBlank())  driver.findElement(monthField).sendKeys(month);
            if (year != null && !year.isBlank())    driver.findElement(yearField).sendKeys(year);

            System.out.println("🟢 Filled order details for: " + (name.isBlank() ? "Anonymous" : name));
        } catch (Exception e) {
            System.out.println("⚠️ Error while filling order form: " + e.getMessage());
        }
    }

    /** Click Purchase safely with alert cleanup */
    public void clickPurchase() {
        try {
            // dismiss any leftover alert
            try {
                Alert existing = driver.switchTo().alert();
                System.out.println("⚠️ Dismissing leftover alert: " + existing.getText());
                existing.accept();
            } catch (NoAlertPresentException ignored) {}

            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(purchaseButton));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            System.out.println("🟢 Clicked Purchase button.");
        } catch (Exception e) {
            System.out.println("⚠️ Failed to click Purchase: " + e.getMessage());
        }
    }

    /** Wait for "Thank you" header after successful purchase */
    public String getThankYouMessage() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(thankYouMessage));
            String text = driver.findElement(thankYouMessage).getText();
            System.out.println("✅ Confirmation header: " + text);
            return text;
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** Extract full confirmation info (order id, amount, etc.) */
    public String getConfirmationDetails() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(confirmationInfo));
            String info = driver.findElement(confirmationInfo).getText();
            System.out.println("📄 Full confirmation details: " + info);

            // Extract ID and Amount for clarity
            Pattern idPattern = Pattern.compile("Id:\\s*(\\d+)");
            Pattern amtPattern= Pattern.compile("Amount:\\s*(\\d+)");
            Matcher idm = idPattern.matcher(info);
            Matcher amm = amtPattern.matcher(info);
            if (idm.find() && amm.find()) {
                System.out.println("🧾 Order ID: " + idm.group(1) + " | Amount: " + amm.group(1));
            }

            return info;
        } catch (TimeoutException e) {
            return "";
        }
    }

    /** Handle alert for empty or invalid form */
    public String getAlertMessage() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            alert.accept();
            System.out.println("🟡 Alert message: " + text);
            return text;
        } catch (TimeoutException e) {
            return "";
        }
    }
}