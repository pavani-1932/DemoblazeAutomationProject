package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class CartPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ---------------- Locators ----------------
    private By samsungProduct = By.xpath("//a[normalize-space()='Samsung galaxy s6']");
    private By nokiaProduct = By.xpath("//a[normalize-space()='Nokia lumia 1520']");
    private By addToCartButton = By.xpath("//a[normalize-space()='Add to cart']");
    private By cartLink = By.xpath("//a[@id='cartur']");
    private By titleHeader = By.xpath("//th[normalize-space()='Title']");
    private By priceHeader = By.xpath("//th[normalize-space()='Price']");
    private By deleteLink = By.xpath("//a[normalize-space()='Delete']");
    private By totalAmount = By.xpath("//h2[normalize-space()='Total']");

    // ---------------- Constructor ----------------
    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------------- Actions ----------------

    // Add product to cart (with stable navigation + alert handling)
    public String addProductToCart(String productName) {
        try {
            // Navigate back to home each time (ensures product link is fresh)
            driver.navigate().to("https://www.demoblaze.com/");
            Thread.sleep(2000);

            if (productName.equalsIgnoreCase("Samsung galaxy s6")) {
                wait.until(ExpectedConditions.elementToBeClickable(samsungProduct)).click();
            } else if (productName.equalsIgnoreCase("Nokia lumia 1520")) {
                wait.until(ExpectedConditions.elementToBeClickable(nokiaProduct)).click();
            } else {
                System.out.println("⚠️ Unknown product: " + productName);
                return "";
            }

            wait.until(ExpectedConditions.elementToBeClickable(addToCartButton)).click();

            // Wait for alert safely with retry
            String alertMsg = waitForAlertText(8);
            System.out.println("🟢 Add to cart alert: " + alertMsg);
            driver.switchTo().defaultContent();
            return alertMsg;

        } catch (Exception e) {
            System.out.println("⚠️ Failed to add product: " + e.getMessage());
            return "";
        }
    }

    // Wait and capture alert message safely
    private String waitForAlertText(int seconds) {
        for (int i = 0; i < seconds; i++) {
            try {
                Alert alert = driver.switchTo().alert();
                String text = alert.getText();
                alert.accept();
                return text;
            } catch (NoAlertPresentException e) {
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            }
        }
        return "";
    }

    // Open cart — re-locate element fresh each time
    public void openCart() {
        try {
            WebElement cartElement = wait.until(ExpectedConditions.elementToBeClickable(cartLink));
            cartElement.click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(titleHeader));
            System.out.println("🟢 Navigated to Cart page.");
        } catch (StaleElementReferenceException e) {
            System.out.println("⚠️ Retrying stale cart click...");
            WebElement cartElement = wait.until(ExpectedConditions.elementToBeClickable(cartLink));
            cartElement.click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(titleHeader));
        }
    }

    // Verify cart columns
    public boolean isCartDisplayCorrect() {
        try {
            boolean hasTitle = driver.findElement(titleHeader).isDisplayed();
            boolean hasPrice = driver.findElement(priceHeader).isDisplayed();
            return hasTitle && hasPrice;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // Delete product from cart (handle stale issues)
    public void deleteProductFromCart() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(deleteLink)).click();
            Thread.sleep(2000);
            System.out.println("🟡 Product deleted from cart.");
        } catch (StaleElementReferenceException e) {
            System.out.println("⚠️ Retrying delete click...");
            WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(deleteLink));
            deleteBtn.click();
        } catch (Exception e) {
            System.out.println("⚠️ Delete action failed: " + e.getMessage());
        }
    }

    public boolean isTotalDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(totalAmount));
            return driver.findElement(totalAmount).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // Add multiple products
    public void addMultipleProducts(String products) {
        String[] items = products.split(",");
        for (String product : items) {
            addProductToCart(product.trim());
        }
    }
}