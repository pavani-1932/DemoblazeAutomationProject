package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.*;

public class UIUXPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private By productCards = By.cssSelector(".card.h-100");
    private By addToCartBtn = By.xpath("//a[normalize-space()='Add to cart']");
    private By loginBtn = By.id("login2");
    private By signUpBtn = By.id("signin2");
    private By homeLink = By.xpath("//li[@class='nav-item active']//a[@class='nav-link']");
    private By contactLink = By.xpath("//a[normalize-space()='Contact']");
    private By firstProduct = By.xpath("//a[normalize-space()='Samsung galaxy s6']");

    public UIUXPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /** ✅ TC21: Verify product grid alignment */
    public boolean verifyProductTileAlignment() {
        try {
            wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
            List<WebElement> cards = driver.findElements(productCards);
            if (cards.size() < 2) return false;

            int firstY = cards.get(0).getLocation().getY();
            int alignedCount = 0;
            for (WebElement card : cards) {
                int y = card.getLocation().getY();
                if (Math.abs(firstY - y) <= 15) alignedCount++;
            }
            System.out.println("🧩 Aligned product cards: " + alignedCount + "/" + cards.size());
            return alignedCount >= 2;
        } catch (Exception e) {
            System.out.println("⚠️ Alignment check failed: " + e.getMessage());
            return false;
        }
    }

    /** ✅ TC22: Check visibility of Login, Signup, Add to Cart buttons */
    public boolean verifyActionButtonsVisible() {
        try {
            // Wait for homepage and navbar buttons
            wait.until(ExpectedConditions.visibilityOfElementLocated(loginBtn));
            wait.until(ExpectedConditions.visibilityOfElementLocated(signUpBtn));

            boolean loginVisible = driver.findElement(loginBtn).isDisplayed();
            boolean signupVisible = driver.findElement(signUpBtn).isDisplayed();

            // Step 2: Open any product to check Add to Cart
            wait.until(ExpectedConditions.elementToBeClickable(firstProduct)).click();

            // Wait for Add to Cart button to load on product detail page
            WebElement addBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(addToCartBtn));

            boolean addVisible = addBtn.isDisplayed() && addBtn.isEnabled();

            System.out.println("🔘 Buttons -> Login=" + loginVisible + ", Signup=" + signupVisible + ", AddToCart=" + addVisible);

            return loginVisible && signupVisible && addVisible;

        } catch (TimeoutException e) {
            System.out.println("⚠️ Timeout waiting for elements in verifyActionButtonsVisible: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("⚠️ Button visibility check failed: " + e.getMessage());
            return false;
        }
    }


    /** ✅ TC23: Verify font consistency across key pages */
    public boolean verifyFontConsistency() {
        try {
            String homeFont = driver.findElement(By.tagName("body")).getCssValue("font-family");
            driver.findElement(By.id("cartur")).click();
            wait.until(ExpectedConditions.urlContains("cart"));
            String cartFont = driver.findElement(By.tagName("body")).getCssValue("font-family");

            driver.navigate().back();
            wait.until(ExpectedConditions.visibilityOfElementLocated(contactLink));
            driver.findElement(contactLink).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("exampleModal")));

            String contactFont = driver.findElement(By.tagName("body")).getCssValue("font-family");

            System.out.println("🅰 Fonts — Home: " + homeFont + " | Cart: " + cartFont + " | Contact: " + contactFont);
            return homeFont.equals(cartFont) && homeFont.equals(contactFont);
        } catch (Exception e) {
            System.out.println("⚠️ Font consistency check failed: " + e.getMessage());
            return false;
        }
    }

    /** ✅ TC24: Test alert and popup styling */
    public boolean verifyAlertStyling() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(firstProduct)).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(addToCartBtn));

            driver.findElement(addToCartBtn).click();
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String alertText = alert.getText();
            System.out.println("🔔 Alert text: " + alertText);
            alert.accept();

            return alertText != null && alertText.toLowerCase().contains("added");
        } catch (Exception e) {
            System.out.println("⚠️ No alert displayed or wrong condition: " + e.getMessage());
            return false;
        }
    }
}