package demoblazeAutomation.tests;

import org.testng.Assert;
import org.testng.annotations.*;
import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.SignUpPage;
import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

public class SignUpTest extends BaseTest {

    // --------------------------------------------
    // Data Provider: Reads Excel file
    // --------------------------------------------
    @DataProvider(name = "signUpData")
    public Object[][] getSignUpData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/SignUpdata3.XLSX";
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
    // Test: Verify Sign-Up Scenarios (TC06–TC08)
    // --------------------------------------------
    @Test(dataProvider = "signUpData")
    public void verifySignUp(String TestCaseID, String Scenario, String Username, String Password, String ExpectedMessage) {
        System.out.println("🧪 Executing " + TestCaseID + " - " + Scenario);

        SignUpPage signUp = new SignUpPage(driver);
        signUp.openSignUpPopup();

        // Auto-generate unique username for TC06
        if (TestCaseID.equalsIgnoreCase("TC06")) {
            String uniqueUser = "user_" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
            Username = uniqueUser;
            System.out.println("📧 Auto-generated unique username: " + Username);
        }

        signUp.enterCredentials(Username, Password);
        signUp.clickSignUp();

        String actualAlert = signUp.getAlertMessage();

        try {
            switch (TestCaseID) {
                case "TC06": // ✅ Unique credentials
                    Assert.assertTrue(actualAlert.contains("Sign up successful"),
                            "❌ Expected 'Sign up successful', got: " + actualAlert);
                    break;

                case "TC07": // ❌ Existing username
                    Assert.assertTrue(actualAlert.contains("This user already exist"),
                            "❌ Expected 'This user already exist', got: " + actualAlert);
                    break;

                case "TC08": // ⚠️ Empty fields
                    Assert.assertTrue(actualAlert.contains("Please fill out Username and Password"),
                            "❌ Expected 'Please fill out Username and Password', got: " + actualAlert);
                    break;

                default:
                    Assert.fail("⚠️ Unknown TestCaseID: " + TestCaseID);
            }

            System.out.println("✅ " + TestCaseID + " passed: " + actualAlert);

        } catch (AssertionError ae) {
            System.out.println("❌ Test Failed: " + TestCaseID + " - " + ae.getMessage());
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        }
    }
}
