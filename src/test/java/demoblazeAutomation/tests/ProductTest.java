package demoblazeAutomation.tests;

import org.testng.Assert;
import org.testng.annotations.*;
import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.ProductPage;
import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ProductTest extends BaseTest {

    @DataProvider(name = "productData")
    public Object[][] getProductData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/ProductData.XLSX";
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

    @Test(dataProvider = "productData")
    public void verifyProductNavigation(String TestCaseID, String Scenario, String Category,
                                        String ProductName, String ExpectedResult) {
        System.out.println("🧪 Executing " + TestCaseID + " - " + Scenario);
        ProductPage page = new ProductPage(driver);

        try {
            switch (TestCaseID) {

                case "TC16": // Browse categories
                    page.openCategory(Category);
                    Assert.assertTrue(page.verifyCategoryProductsDisplayed(Category),
                            "❌ Products not displayed for category: " + Category);
                    break;

                case "TC17": // View product details
                    page.openCategory(Category);
                    page.openProduct(ProductName);
                    Assert.assertTrue(page.verifyProductDetailsDisplayed(),
                            "❌ Product details not visible for: " + ProductName);
                    break;

                case "TC18": // Home navigation
                    page.clickHome();
                    Assert.assertTrue(page.verifyHomeProductsDisplayed(),
                            "❌ Home products not visible.");
                    break;

                case "TC19": // Navbar navigation
                    page.clickHome();
                    page.clickCart();
                    page.clickHome();
                    page.clickContact();
                    System.out.println("✅ Navbar navigation successful.");
                    break;

                default:
                    Assert.fail("⚠️ Unknown TestCaseID: " + TestCaseID);
            }

            System.out.println("✅ " + TestCaseID + " passed successfully.");

        } catch (AssertionError ae) {
            System.out.println("❌ " + TestCaseID + " failed: " + ae.getMessage());
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        }
    }
}
