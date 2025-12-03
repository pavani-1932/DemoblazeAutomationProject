package demoblazeAutomation.base;



import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.*;
import java.time.Duration;
import demoblazeAutomation.utilities.ConfigReader;

public class BaseTest {

    protected WebDriver driver;
    protected ConfigReader config;

    @BeforeClass
    public void setupConfig() {
        config = new ConfigReader();
    }

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get(config.getProperty("baseURL"));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}