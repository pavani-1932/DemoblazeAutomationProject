package demoblazeAutomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class ResponsivePage {

    private WebDriver driver;
    private WebDriverWait wait;

    public ResponsivePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** ✅ TC25: Verify no horizontal scroll appears when viewed on mobile width */
    public boolean verifyNoHorizontalScroll() {
        try {
            // Step 1: Resize browser to simulate small screen (mobile width)
            driver.manage().window().setSize(new Dimension(375, 667)); // iPhone 8 resolution
            Thread.sleep(2000);

            // Step 2: Execute JS to check scroll width
            JavascriptExecutor js = (JavascriptExecutor) driver;
            Long scrollWidth = (Long) js.executeScript("return document.documentElement.scrollWidth;");
            Long clientWidth = (Long) js.executeScript("return document.documentElement.clientWidth;");

            System.out.println("📱 scrollWidth=" + scrollWidth + ", clientWidth=" + clientWidth);

            // Step 3: Return true if horizontal scroll not required
            return scrollWidth <= clientWidth;

        } catch (Exception e) {
            System.out.println("⚠️ Responsive check failed: " + e.getMessage());
            return false;
        } finally {
            // Restore window for next tests
            driver.manage().window().maximize();
        }
    }
}
