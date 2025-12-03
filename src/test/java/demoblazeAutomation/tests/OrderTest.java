package demoblazeAutomation.tests;

import org.openqa.selenium.Alert;
import org.openqa.selenium.UnhandledAlertException;
import org.testng.Assert;
import org.testng.annotations.*;
import demoblazeAutomation.base.BaseTest;
import demoblazeAutomation.pages.LoginPage;
import demoblazeAutomation.pages.CartPage;
import demoblazeAutomation.pages.OrderPage;
import demoblazeAutomation.utilities.ExcelUtils;
import demoblazeAutomation.utilities.ScreenshotUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class OrderTest extends BaseTest {

    @DataProvider(name = "orderData")
    public Object[][] getOrderData() throws IOException {
        String excelPath = System.getProperty("user.dir") + "/src/test/resources/testData/OrderData.XLSX";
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

    @Test(dataProvider = "orderData")
    public void verifyOrderFunctionality(String TestCaseID, String Scenario, String Name, String Country, 
                                         String City, String Card, String Month, String Year, String ExpectedMessage) {
        System.out.println("🧪 Executing " + TestCaseID + " - " + Scenario);

        // Login fresh for each test
        LoginPage login = new LoginPage(driver);
        login.openLoginPopup();
        login.enterCredentials("pavani.kpt@gmail.com", "Kalyan@123");
        login.clickLogin();

        // Navigate to cart
        CartPage cart = new CartPage(driver);
        cart.openCart();

        // Open order modal
        OrderPage order = new OrderPage(driver);
        order.clickPlaceOrder();

        // Fill and purchase
        order.fillOrderForm(Name, Country, City, Card, Month, Year);
        order.clickPurchase();

        try {
            switch (TestCaseID) {
                case "TC13":  // ✅ Valid order
                case "TC15":  // ✅ Confirmation popup
                    String thankYou = order.getThankYouMessage();
                    Assert.assertTrue(thankYou.contains("Thank you"), "❌ Confirmation not displayed.");
                    System.out.println("📄 Details: " + order.getConfirmationDetails());
                    break;

                case "TC14":  // ⚠️ Empty form
                    String alert = order.getAlertMessage();
                    Assert.assertTrue(alert.contains("Please fill out Name and Creditcard"),
                            "❌ Expected empty form alert, got: " + alert);
                    break;
            }
            System.out.println("✅ " + TestCaseID + " passed.");

        } catch (UnhandledAlertException e) {
            // Gracefully handle unexpected alerts
            try {
                Alert alert = driver.switchTo().alert();
                System.out.println("⚠️ Unexpected alert during " + TestCaseID + ": " + alert.getText());
                alert.accept();
            } catch (Exception ignored) {}
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_UnexpectedAlert");
            Assert.fail("⚠️ Unexpected alert occurred: " + e.getMessage());
        } catch (AssertionError ae) {
            ScreenshotUtil.takeScreenshot(driver, TestCaseID + "_Failed");
            throw ae;
        }
    }
}