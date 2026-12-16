package ru.t31k.automation.web.tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import ru.t31k.automation.config.TestConfig;
import ru.t31k.automation.web.pages.MainPage;

/** Базовый класс Selenium-тестов: отдельный Chrome для каждого сценария. */
public abstract class BaseWebTest {
    protected WebDriver driver;
    protected MainPage mainPage;

    @BeforeMethod
    public void startBrowser() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000", "--disable-dev-shm-usage", "--no-sandbox");
        if (TestConfig.webHeadless()) {
            options.addArguments("--headless=new");
        }
        String proxy = TestConfig.webProxy();
        if (!proxy.isBlank()) {
            options.addArguments("--proxy-server=" + proxy);
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        mainPage = new MainPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
