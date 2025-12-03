package demoblazeAutomation.tests;

import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.ResponsivePage;
import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;
import org.testng.Assert;
import org.testng.annotations.*;
import java.io.IOException;
import java.util.*;

public class ResponsiveTest extends BaseTest {

    @DataProvider(name = "responsiveData")
    public Object[][] getResponsiveData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/ResponsiveData.xlsx";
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

    @Test(dataProvider = "responsiveData")
    public void verifyResponsiveDesign(String TestCaseID, String Scenario, String ExpectedResult) {
        ResponsivePage responsive = new ResponsivePage(driver);
        System.out.println("🧪 Running: " + TestCaseID + " - " + Scenario);

        boolean noScroll = responsive.verifyNoHorizontalScroll();

        try {
            Assert.assertTrue(noScroll, "❌ Page should not require horizontal scrolling.");
            System.out.println("✅ " + Scenario + " passed.");
        } catch (AssertionError ae) {
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        }
    }
}
