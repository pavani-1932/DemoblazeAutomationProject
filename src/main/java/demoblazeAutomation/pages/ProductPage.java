package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

public class ProductPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // ---------- Locators ----------
    private By phonesCategory   = By.xpath("//a[normalize-space()='Phones']");
    private By laptopsCategory  = By.xpath("//a[normalize-space()='Laptops']");
    private By monitorsCategory = By.xpath("//a[normalize-space()='Monitors']");
    private By productCards     = By.cssSelector(".card.h-100");
    private By productTitle     = By.cssSelector(".card-title a");

    // Detail-page locators
    private By detailHeading      = By.xpath("//strong[normalize-space()='Product description']");
    private By productImage       = By.xpath("//img[contains(@src,'imgs')]");
    private By productPrice       = By.xpath("//h3[@class='price-container']");
    private By productDescription = By.xpath("//div[@id='more-information' or //strong[normalize-space()='Product description']]");

    // Navbar locators
    private By homeNavLink    = By.xpath("//li[@class='nav-item active']//a[@class='nav-link']");
    private By cartNavLink    = By.id("cartur");
    private By contactNavLink = By.xpath("//a[normalize-space()='Contact']");

    // Overlay (Bootstrap modal background)
    private By overlayBackdrop = By.cssSelector(".modal-backdrop.fade.show");

    // ---------- Constructor ----------
    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    // ---------- Helper ----------
    private void safeClick(By locator, String elementName) {
        try {
            // Wait for any open modal overlay to disappear
            wait.until(ExpectedConditions.invisibilityOfElementLocated(overlayBackdrop));
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            System.out.println("🟢 Clicked " + elementName);
        } catch (Exception e) {
            System.out.println("⚠️ Could not click " + elementName + ": " + e.getMessage());
        }
    }

    // ---------- Actions ----------

    /** Opens category: Phones / Laptops / Monitors */
    public void openCategory(String category) {
        By categoryLocator;
        switch (category.toLowerCase()) {
            case "phones":   categoryLocator = phonesCategory; break;
            case "laptops":  categoryLocator = laptopsCategory; break;
            case "monitors": categoryLocator = monitorsCategory; break;
            default: throw new IllegalArgumentException("Unknown category: " + category);
        }
        safeClick(categoryLocator, category + " category");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
    }

    /** Verifies that products are displayed for a category */
    public boolean verifyCategoryProductsDisplayed(String category) {
        try {
            List<WebElement> products = driver.findElements(productCards);
            System.out.println("📦 Found " + products.size() + " products for " + category);
            return products.size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Opens a specific product by title */
    public void openProduct(String productName) {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productTitle));
            for (WebElement item : driver.findElements(productTitle)) {
                if (item.getText().equalsIgnoreCase(productName)) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", item);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", item);
                    System.out.println("🟢 Opened product: " + productName);
                    return;
                }
            }
            throw new NoSuchElementException("Product not found: " + productName);
        } catch (Exception e) {
            System.out.println("⚠️ Failed to open product: " + e.getMessage());
        }
    }

    /** Verifies product details on the detail page */
    public boolean verifyProductDetailsDisplayed() {
        try {
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(20));

            // Step 1: Wait for URL to change — ensures we’re not still on the homepage
            customWait.until(driver1 -> !driver1.getCurrentUrl().contains("index.html"));

            // Step 2: Wait for Product description heading OR price container to appear
            customWait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//strong[normalize-space()='Product description']")),
                    ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[@class='price-container']"))
            ));

            // Step 3: Double-check all key elements
            boolean heading = driver.findElements(By.xpath("//strong[normalize-space()='Product description']")).size() > 0;
            boolean price   = driver.findElements(By.xpath("//h3[@class='price-container']")).size() > 0;
            boolean img     = driver.findElements(By.xpath("//img[contains(@src,'imgs')]")).size() > 0;

            System.out.println("📄 Product detail check → Heading=" + heading + ", Price=" + price + ", Image=" + img);

            // Step 4: Optional delay for slower image rendering (DemoBlaze)
            Thread.sleep(1000);

            return heading && price && img;
        } catch (TimeoutException e) {
            System.out.println("⚠️ Timeout waiting for product detail elements to appear.");
            return false;
        } catch (Exception e) {
            System.out.println("⚠️ Unexpected error verifying product details: " + e.getMessage());
            return false;
        }
    }

    /** Clicks Home link and waits for products to re-load */
    public void clickHome() {
        safeClick(homeNavLink, "Home");
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
    }

    /** Clicks Cart link */
    public void clickCart() {
        safeClick(cartNavLink, "Cart");
    }

    /** Clicks Contact link */
    public void clickContact() {
        safeClick(contactNavLink, "Contact");
    }

    /** Checks if homepage product cards are visible */
    public boolean verifyHomeProductsDisplayed() {
        try {
            List<WebElement> allProducts = driver.findElements(productCards);
            System.out.println("🏠 Home page shows " + allProducts.size() + " products.");
            return allProducts.size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Optional: waits until page completely loaded */
    public void waitForPageToLoad() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(
                    webDriver -> ((JavascriptExecutor) webDriver)
                            .executeScript("return document.readyState").equals("complete"));
        } catch (Exception e) {
            System.out.println("⚠️ Page load wait interrupted: " + e.getMessage());
        }
    }
}
