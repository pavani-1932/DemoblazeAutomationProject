package demoblazeAutomation.tests;


import org.testng.Assert;
import org.testng.annotations.*;
import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.LoginPage;
import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LoginTest extends BaseTest {

    // --------------------------------------------
    // DataProvider: Read test data from Excel
    // --------------------------------------------
    @DataProvider(name = "loginData")
    public Object[][] getLoginData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/LoginData2.XLSX"; 
        ExcelUtils excel = new ExcelUtils(excelPath, "Sheet1");

        List<Object[]> data = new ArrayList<>();
        int rowCount = excel.getRowCount();
        int colCount = excel.getCellCount(0);

        for (int i = 1; i < rowCount; i++) {
            Object[] row = new Object[colCount];
            for (int j = 0; j < colCount; j++) {
                row[j] = excel.getCellData(i, j);
            }
            data.add(row);
        }
        excel.closeWorkbook();
        return data.toArray(new Object[0][]);
    }

    // --------------------------------------------
    // Test: Login Functionality
    // --------------------------------------------
    @Test(dataProvider = "loginData")
    public void verifyLogin(String TestCaseID, String Scenario, String Username, String Password, String ExpectedMessage) {
        System.out.println("🧪 Executing " + TestCaseID + " - " + Scenario);

        LoginPage login = new LoginPage(driver);
        login.openLoginPopup();
        login.enterCredentials(Username, Password);
        login.clickLogin();

        try {
            switch (TestCaseID) {
                case "TC01":  // ✅ Valid login
                    String welcome = login.getWelcomeText();
                    Assert.assertTrue(welcome.contains("Welcome"),
                            "❌ Login failed. Expected welcome message.");
                    System.out.println("✅ " + TestCaseID + " passed - " + welcome);
                    break;

                case "TC02":  // ❌ Invalid password
                    String alert1 = login.getAlertMessage();
                    Assert.assertTrue(alert1.contains("Wrong password"),
                            "❌ Expected 'Wrong password', got: " + alert1);
                    System.out.println("✅ " + TestCaseID + " validated alert: " + alert1);
                    break;

                case "TC03":  // ⚠️ Empty fields
                    String alert2 = login.getAlertMessage();
                    Assert.assertTrue(alert2.contains("Please fill out Username and Password"),
                            "❌ Expected 'Please fill out Username and Password', got: " + alert2);
                    System.out.println("✅ " + TestCaseID + " validated alert: " + alert2);
                    break;

                case "TC04":  // ⚠️ Invalid email format
                    String alert3 = login.getAlertMessage();
                    Assert.assertTrue(alert3.contains("Wrong password"),
                            "❌ Expected 'Wrong password' for invalid email, got: " + alert3);
                    System.out.println("✅ " + TestCaseID + " validated alert: " + alert3);
                    break;

                case "TC05":  // 🟢 Password masked verification
                    boolean isMasked = login.isPasswordMasked();
                    Assert.assertTrue(isMasked, "❌ Password field is not masked.");
                    System.out.println("✅ " + TestCaseID + " verified password masking successfully.");
                    break;

                default:
                    Assert.fail("⚠️ Unknown TestCaseID: " + TestCaseID);
            }

        } catch (AssertionError ae) {
            System.out.println("❌ Test Failed: " + TestCaseID + " - " + ae.getMessage());
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        }}
}