package demoblazeAutomation.utilities;

import org.openqa.selenium.*;
import org.apache.commons.io.FileUtils;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenshotUtil {

    // ✅ Static method — accessible via ScreenshotUtil.takeScreenshot(driver, "name")
    public static void takeScreenshot(WebDriver driver, String testName) {
        try {
            // Capture screenshot
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            // Folder path
            String screenshotDir = System.getProperty("user.dir") + "/screenshots/";
            File dir = new File(screenshotDir);
            if (!dir.exists()) dir.mkdirs();

            // File name with timestamp
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String filePath = screenshotDir + testName + "_" + timestamp + ".png";

            // Save file
            FileUtils.copyFile(src, new File(filePath));

            System.out.println("📸 Screenshot saved: " + filePath);

        } catch (IOException | WebDriverException e) {
            System.out.println("⚠️ Failed to capture screenshot: " + e.getMessage());
        }
    }
}