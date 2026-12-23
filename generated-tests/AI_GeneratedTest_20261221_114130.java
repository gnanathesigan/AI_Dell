import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DellOutletLoginTest {

    private static final String LOGIN_URL =
            "https://www.dell.com/en-au/outlet/customer/account/login/";

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(30);

    // Verify these defaults against the live site's DOM.
    private static final By USERNAME_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("pass");
    private static final By LOGIN_BUTTON = By.id("send2");

    private WebDriver driver;
    private WebDriverWait wait;

    private String username;
    private String password;
    private String expectedLoginTitle;
    private By dashboardLocator;

    @BeforeMethod
    public void setUp() {
        // Validate configuration before starting the browser.
        username = requireEnvironmentVariable("DELL_USERNAME");
        password = requireEnvironmentVariable("DELL_PASSWORD");

        expectedLoginTitle = environmentVariableOrDefault(
                "DELL_LOGIN_TITLE_FRAGMENT",
                "Customer Login"
        );

        dashboardLocator = By.cssSelector(environmentVariableOrDefault(
                "DELL_DASHBOARD_CSS",
                "body.customer-account-index .dashboard, "
                        + "body.customer-account-index .block-dashboard-info"
        ));

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        wait = new WebDriverWait(driver, WAIT_TIMEOUT);
    }

    @Test(description =
            "A registered user can log in with valid credentials and see the dashboard")
    public void validCredentialsShouldDisplayAccountDashboard() {
        driver.get(LOGIN_URL);

        wait.until(ExpectedConditions.titleContains(expectedLoginTitle));
        Assert.assertTrue(
                driver.getTitle().contains(expectedLoginTitle),
                "Expected login page title to contain '" + expectedLoginTitle
                        + "', but actual title was '" + driver.getTitle() + "'."
        );

        WebElement usernameField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(USERNAME_INPUT)
        );
        usernameField.clear();
        usernameField.sendKeys(username);

        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT)
        );
        passwordField.clear();
        passwordField.sendKeys(password);

        wait.until(
                ExpectedConditions.elementToBeClickable(LOGIN_BUTTON)
        ).click();

        WebElement dashboard = wait
                .withMessage("Account dashboard was not visible after login.")
                .until(
                        ExpectedConditions.visibilityOfElementLocated(
                                dashboardLocator
                        )
                );

        Assert.assertTrue(
                dashboard.isDisplayed(),
                "The account dashboard should be visible after successful login."
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }

    private static String requireEnvironmentVariable(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable is missing: " + name
            );
        }

        return value;
    }

    private static String environmentVariableOrDefault(
            String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}