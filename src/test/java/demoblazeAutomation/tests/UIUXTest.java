package demoblazeAutomation.tests;

import org.testng.Assert;
import org.testng.annotations.*;
import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.UIUXPage;
import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;

import java.io.IOException;
import java.util.*;

public class UIUXTest extends BaseTest {

    @DataProvider(name = "uiuxData")
    public Object[][] getUIUXData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/UIUXData.xlsx";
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

    @Test(dataProvider = "uiuxData")
    public void verifyUIUX(String TestCaseID, String Scenario, String Expected) {
        System.out.println("🧪 Running " + TestCaseID + ": " + Scenario);
        UIUXPage uiux = new UIUXPage(driver);

        boolean result = false;

        try {
            switch (TestCaseID) {
                case "TC21":
                    result = uiux.verifyProductTileAlignment();
                    break;
                case "TC22":
                    result = uiux.verifyActionButtonsVisible();
                    break;
                case "TC23":
                    result = uiux.verifyFontConsistency();
                    break;
                case "TC24":
                    result = uiux.verifyAlertStyling();
                    break;
                default:
                    Assert.fail("⚠️ Unknown TestCaseID: " + TestCaseID);
            }

            Assert.assertTrue(result, "❌ " + Scenario + " failed.");
            System.out.println("✅ " + TestCaseID + " passed successfully!");

        } catch (AssertionError ae) {
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        } catch (Exception e) {
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Error");
            Assert.fail("⚠️ Unexpected error in " + TestCaseID + ": " + e.getMessage());
        }
    }
}
