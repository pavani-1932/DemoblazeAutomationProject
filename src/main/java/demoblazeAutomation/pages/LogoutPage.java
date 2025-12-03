package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class LogoutPage {

    private WebDriver driver;
    private WebDriverWait wait;

    private By loginLink   = By.id("login2");
    private By logoutLink  = By.id("logout2");
    private By welcomeUser = By.id("nameofuser");
    private By homeLink    = By.xpath("//li[@class='nav-item active']//a[@class='nav-link']");
    private By overlayBackdrop = By.cssSelector(".modal-backdrop.fade.show");
    private By loginModal      = By.id("logInModal");

    public LogoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    private void waitOverlaysGone() {
        try { wait.until(ExpectedConditions.invisibilityOfElementLocated(overlayBackdrop)); } catch (Exception ignored) {}
        try { wait.until(ExpectedConditions.invisibilityOfElementLocated(loginModal)); } catch (Exception ignored) {}
    }

    private void jsClick(By locator) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", el);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    /** Clicks Logout safely */
    public void clickLogout() {
        waitOverlaysGone();
        jsClick(logoutLink);
        System.out.println("🟢 Clicked Logout");
    }

    /** Is 'Login' link visible (post-logout expectation) */
    public boolean isLoginVisible() {
        try {
            waitOverlaysGone();
            return driver.findElement(loginLink).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /** Is 'Welcome <user>' visible (pre-logout expectation) */
    public boolean isWelcomeVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser));
            return driver.findElement(welcomeUser).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Optional: ensure back on Home after logout */
    public void goHomeIfNeeded() {
        try {
            jsClick(homeLink);
        } catch (Exception ignored) {}
    }
}