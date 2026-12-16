package ru.t31k.automation.mobile.tests;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import ru.t31k.automation.config.TestConfig;
import ru.t31k.automation.mobile.pages.WikipediaAndroidPage;

/** Общая настройка Appium для Android-тестов. */
public abstract class BaseAndroidTest {
    protected AndroidDriver driver;
    protected WikipediaAndroidPage wikipedia;

    @BeforeClass
    public void connectToAppium() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2")
                .setDeviceName(TestConfig.androidDeviceName())
                .setUdid(TestConfig.androidUdid())
                .setAppPackage(TestConfig.appPackage())
                .setAppActivity(TestConfig.appActivity())
                .setNoReset(true)
                .setNewCommandTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120))
                .setSystemPort(TestConfig.androidSystemPort());
        driver = new AndroidDriver(URI.create(TestConfig.appiumUrl()).toURL(), options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        wikipedia = new WikipediaAndroidPage(driver);
    }

    @BeforeMethod(alwaysRun = true)
    public void resetWikipediaToMainScreen() {
        wikipedia.returnToMainScreen();
    }

    @AfterClass(alwaysRun = true)
    public void closeAppiumSession() {
        if (driver != null) {
            driver.quit();
        }
    }
}
