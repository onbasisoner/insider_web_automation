package tests;

import io.qameta.allure.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.BasePage;
import utils.DriverFactory;

@Listeners(TestListener.class)
@Epic("Insider Job Finder Search")
@Feature("Insider Careers Test")
@Test(groups = {"smoke"})
public class InsiderCareerTest {

    private WebDriver driver;
    private BasePage homePage;

    @Parameters("browser")
    @BeforeClass
    @Description("Setup browser and initialize BasePage")
    public void setup(String browser) {
        DriverFactory.initDriver(browser);
        driver = DriverFactory.getDriver();
        homePage = new BasePage(driver, "insider.json");
    }

    @Test(priority = 1)
    @Description("Open Insider homepage and verify title")
    public void openHomePage() {
        driver.get("https://useinsider.com/");
        String title = driver.getTitle();
        Assert.assertTrue(title.contains("Insider"), "Title does not contain 'Insider'");
    }

    @Test(priority = 2)
    @Description("Hover on Company menu and click Careers")
    public void navigateToCareers() {
        homePage.hoverElement("companyMenu");
        homePage.click("careersMenu");
    }

    @Test(priority = 3)
    @Description("Verify Career page sections: Locations, Teams, Life at Insider")
    public void verifyCareerPageSections() {
        homePage.waitForElementVisible("locationTitle", 10);
        homePage.waitForElementVisible("teamTitle", 10);
        homePage.waitForElementVisible("lifeAtInsiderTitle", 10);
    }

    @Test(priority = 4)
    @Description("Open QA careers page and verify title")
    public void openQAJobsPage() {
        driver.get("https://useinsider.com/careers/quality-assurance/");
        String title = driver.getTitle();
        Assert.assertTrue(title.contains("Insider"), "Title does not contain 'Career'");
    }

    @Test(priority = 5)
    @Description("Verify 'See all QA jobs' button is visible and click")
    public void clickSeeAllQAJobs() {
        homePage.waitForElementVisible("seeAllQAJobsButton", 10);
        homePage.click("seeAllQAJobsButton");
    }

    @Test(priority = 6)
    @Description("Filter jobs by Location and Department")
    public void filterJobs() {
        homePage.waitForSeconds(5);
        homePage.selectFromComboBox("departmentFilter", "Quality Assurance", 10);
        homePage.selectFromComboBox("locationFilter", "Istanbul, Turkiye", 10);
    }

    @Test(priority = 7)
    @Description("Verify a specific job position is visible and hover")
    public void verifyAndHoverPosition() {
        homePage.waitForElementVisible("openPositionInfoBox", 10);
        homePage.hoverElement("openPositionInfoBox");
    }

    @Test(priority = 8)
    @Description("Verify 'View Role' button is visible and click")
    public void clickViewRoleButton() {
        homePage.waitForElementVisible("viewRoleButton", 10);
        String originalWindow = driver.getWindowHandle();
        homePage.click("viewRoleButton");

        // Yeni sekmeye geçiş
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        String currentUrl = driver.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("lever.co"), "Did not navigate to Lever application page");
    }

    @AfterClass
    @Description("Quit browser after test execution")
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
