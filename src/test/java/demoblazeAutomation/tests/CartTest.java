package demoblazeAutomation.tests;

import org.testng.Assert;
import org.testng.annotations.*;
import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.CartPage;
import demoblazeAutomation.pages.LoginPage;
import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CartTest extends BaseTest {

    @DataProvider(name = "cartData")
    public Object[][] getCartData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/CartData.xlsx";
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

    @Test(dataProvider = "cartData")
    public void verifyCartFunctionality(String TestCaseID, String Scenario, String ProductName, String ExpectedMessage) {
        System.out.println("🧪 Executing " + TestCaseID + " - " + Scenario);

        // Step 1: Login before cart actions
        LoginPage login = new LoginPage(driver);
        login.openLoginPopup();
        login.enterCredentials("pavani.kpt@gmail.com", "Kalyan@123");
        login.clickLogin();

        CartPage cart = new CartPage(driver);

        try {
            switch (TestCaseID) {
                case "TC09": // ✅ Add product to cart
                    String alertMsg = cart.addProductToCart(ProductName);
                    Assert.assertTrue(alertMsg.contains("Product added"), "❌ Expected 'Product added.', got: " + alertMsg);
                    break;

                case "TC10": // 🧾 View cart
                    cart.openCart();
                    Assert.assertTrue(cart.isCartDisplayCorrect(), "❌ Cart display missing title or price columns.");
                    break;

                case "TC11": // 🗑️ Remove product
                    cart.openCart();
                    cart.deleteProductFromCart();
                    Assert.assertTrue(cart.isTotalDisplayed(), "❌ Total not updated or missing after delete.");
                    break;

                case "TC12": // 🛒 Add multiple products
                    cart.addMultipleProducts(ProductName);
                    cart.openCart();
                    Assert.assertTrue(cart.isCartDisplayCorrect(), "❌ Cart did not display multiple products correctly.");
                    break;

                default:
                    Assert.fail("⚠️ Unknown TestCaseID: " + TestCaseID);
            }

            System.out.println("✅ " + TestCaseID + " passed successfully.");

        } catch (AssertionError ae) {
            System.out.println("❌ Test Failed: " + TestCaseID + " - " + ae.getMessage());
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        }
    }
}
