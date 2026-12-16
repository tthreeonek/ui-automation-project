package ru.t31k.automation.web.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object главной страницы Wikipedia: поиск, меню и основные блоки. */
public class MainPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // После ввода текста скрипты Wikipedia заменяют #searchInput новым полем внутри #p-search.
    private final By searchInput = By.cssSelector("#p-search input[name='search']");
    private final By firstHeading = By.cssSelector("#firstHeading .mw-page-title-main, #firstHeading");
    private final By mainMenuToggle = By.id("vector-main-menu-dropdown-checkbox");
    private final By contentsLink = By.cssSelector("#n-contents a");
    private final By sisterProjects = By.id("sister-projects-list");

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/wiki/Main_Page");
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        wait.until(d -> d.getTitle().contains("Wikipedia"));
    }

    public String pageTitle() {
        return driver.getTitle();
    }

    public boolean isSearchVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).isDisplayed();
    }

    public boolean isSisterProjectsSectionDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(sisterProjects)).isDisplayed();
    }

    public boolean searchFieldAcceptsAndClearsText(String query) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(query);
        waitForSearchValue(query);
        return clearSearchField();
    }

    /** Поле поиска может перерисовываться скриптами Wikipedia, поэтому ищем его заново при каждой проверке. */
    private void waitForSearchValue(String expectedValue) {
        wait.until(d -> {
            try {
                return expectedValue.equals(d.findElement(searchInput).getAttribute("value"));
            } catch (StaleElementReferenceException exception) {
                return false;
            }
        });
    }

    private boolean clearSearchField() {
        return wait.until(d -> {
            try {
                WebElement field = d.findElement(searchInput);
                if (field.getAttribute("value").isEmpty()) {
                    return true;
                }
                field.clear();
                return field.getAttribute("value").isEmpty();
            } catch (StaleElementReferenceException exception) {
                return false;
            }
        });
    }

    public void search(String query) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.clear();
        input.sendKeys(query, Keys.ENTER);
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstHeading));
    }

    public void openContentsFromMainMenu() {
        // Скрытый checkbox меню перекрыт label, поэтому раскрываем его программным кликом.
        WebElement toggle = wait.until(ExpectedConditions.presenceOfElementLocated(mainMenuToggle));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", toggle);
        wait.until(ExpectedConditions.elementToBeClickable(contentsLink)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstHeading));
    }
}
