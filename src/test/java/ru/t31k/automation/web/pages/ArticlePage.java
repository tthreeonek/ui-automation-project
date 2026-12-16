package ru.t31k.automation.web.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object статьи Wikipedia: заголовок, оглавление Vector и прокрутка к разделу. */
public class ArticlePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By heading = By.cssSelector("#firstHeading .mw-page-title-main, #firstHeading");
    private final By contents = By.id("vector-toc");

    public ArticlePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(heading));
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(heading)).getText().trim();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean hasTableOfContents() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(contents)).isDisplayed();
    }

    public boolean isSectionVisible(String sectionId) {
        WebElement section = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(sectionId)));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", section);
        return wait.until(ExpectedConditions.visibilityOf(section)).isDisplayed();
    }
}
