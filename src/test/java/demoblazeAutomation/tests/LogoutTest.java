package demoblazeAutomation.tests;

import org.testng.Assert;
import org.testng.annotations.*;
import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.LoginPage;
import demoblazeAutomation.pages.LogoutPage;

import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;

import java.io.IOException;
import java.util.*;

public class LogoutTest extends BaseTest {

    @DataProvider(name = "logoutData")
    public Object[][] getLogoutData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/LogoutData.XLSX";
        ExcelUtils excel = new ExcelUtils(excelPath, "Sheet1");

        List<Object[]> rows = new ArrayList<>();
        int rowCount = excel.getRowCount();
        int colCount = excel.getCellCount(0);

        for (int i = 1; i < rowCount; i++) {
            Object[] row = new Object[colCount];
            for (int j = 0; j < colCount; j++) {
                row[j] = excel.getCellData(i, j);
            }
            rows.add(row);
        }
        excel.closeWorkbook();
        return rows.toArray(new Object[0][]);
    }

    @Test(dataProvider = "logoutData")
    public void verifyLogout(String TestCaseID, String Scenario, String Username, String Password, String Expected) {
        System.out.println("🧪 Executing " + TestCaseID + " - " + Scenario);

        LoginPage login = new LoginPage(driver);
        LogoutPage header = new LogoutPage(driver);

        try {
            // 1) Login
            login.openLoginPopup();
            login.enterCredentials(Username, Password);
            login.clickLogin();

            // Wait for welcome
            Assert.assertTrue(header.isWelcomeVisible(), "❌ Welcome text not visible after login.");

            // 2) Logout
            header.clickLogout();

            // 3) Optional: ensure on Home (DemoBlaze sometimes keeps same URL)
            header.goHomeIfNeeded();

            // 4) Assertions after logout
            Assert.assertTrue(header.isLoginVisible(), "❌ Login button not visible after logout.");
            // Optional: welcome should be gone
            Assert.assertFalse(header.isWelcomeVisible(), "❌ Welcome still visible after logout.");

            System.out.println("✅ " + TestCaseID + " passed.");

        } catch (AssertionError ae) {
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        } catch (Exception e) {
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Error");
            Assert.fail("⚠️ Unexpected error in " + TestCaseID + ": " + e.getMessage());
        }
    }
}
