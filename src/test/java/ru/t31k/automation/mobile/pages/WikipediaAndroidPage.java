package ru.t31k.automation.mobile.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object главного экрана, поиска и открытой статьи Wikipedia для Android. */
public class WikipediaAndroidPage {
    private static final By SEARCH_ENTRY = AppiumBy.accessibilityId("Search Wikipedia");
    private static final By SEARCH_TAB = AppiumBy.id("org.wikipedia:id/nav_tab_search");
    private static final By SEARCH_CARD = AppiumBy.id("org.wikipedia:id/search_card");
    private static final By MAIN_SCREEN_HOME = AppiumBy.id("org.wikipedia:id/nav_tab_home");
    private static final By SEARCH_INPUT = AppiumBy.id("org.wikipedia:id/search_src_text");
    private static final By RESULT_TITLE = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.TextView\").text(\"Selenium (software)\")");
    private static final By ARTICLE_TITLE = AppiumBy.xpath(
            "//android.webkit.WebView//android.widget.TextView[@text='Selenium (software)']");
    private static final By ARTICLE_CONTENT = AppiumBy.id("org.wikipedia:id/page_web_view");
    private static final By ARTICLE_TOC = AppiumBy.id("org.wikipedia:id/page_contents");
    private static final By NAVIGATE_UP = AppiumBy.accessibilityId("Navigate up");
    private static final By PAGE_SEARCH = AppiumBy.id("org.wikipedia:id/page_toolbar_button_search");
    private static final By DONATION_PROMPT_CLOSE = AppiumBy.id("org.wikipedia:id/closeButton");
    private static final By OUTSIDE_PROMPT = AppiumBy.id("org.wikipedia:id/touch_outside");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaAndroidPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public boolean isMainScreenDisplayed() {
        dismissDonationPromptIfPresent();
        return wait.until(d -> d.findElements(MAIN_SCREEN_HOME).stream()
                .anyMatch(element -> element.isDisplayed() && element.isSelected()));
    }

    public void returnToMainScreen() {
        driver.terminateApp("org.wikipedia");
        driver.activateApp("org.wikipedia");
        dismissDonationPromptIfPresent();
        wait.until(d -> isSelected(MAIN_SCREEN_HOME));
    }

    private boolean isSelected(By locator) {
        return driver.findElements(locator).stream()
                .anyMatch(element -> element.isDisplayed() && element.isSelected());
    }

    private boolean isSearchInputDisplayed() {
        return driver.findElements(SEARCH_INPUT).stream().anyMatch(WebElement::isDisplayed);
    }

    private void dismissDonationPromptIfPresent() {
        if (!driver.findElements(DONATION_PROMPT_CLOSE).isEmpty()) {
            driver.findElement(DONATION_PROMPT_CLOSE).click();
        } else if (!driver.findElements(OUTSIDE_PROMPT).isEmpty()) {
            driver.findElement(OUTSIDE_PROMPT).click();
        }
    }

    public void openSearchTab() {
        dismissDonationPromptIfPresent();
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_TAB)).click();
    }

    public boolean searchFieldIsDisplayed() {
        if (!isSearchInputDisplayed()) {
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CARD)).click();
        }
        return wait.until(d -> d.findElements(SEARCH_INPUT).stream().anyMatch(WebElement::isDisplayed));
    }

    public void startSearch(String query) {
        openSearchField();
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
        field.clear();
        field.sendKeys(query);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(RESULT_TITLE, query));
        wait.until(d -> d.findElements(RESULT_TITLE).stream().anyMatch(WebElement::isDisplayed));
    }

    private void openSearchField() {
        dismissDonationPromptIfPresent();
        if (driver.findElements(SEARCH_CARD).stream().anyMatch(WebElement::isDisplayed)) {
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CARD)).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
            return;
        }
        if (!driver.findElements(PAGE_SEARCH).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(PAGE_SEARCH)).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
            return;
        }
        if (!driver.findElements(ARTICLE_CONTENT).isEmpty()) {
            if (!driver.findElements(NAVIGATE_UP).isEmpty()) {
                driver.findElement(NAVIGATE_UP).click();
            } else {
                driver.navigate().back();
            }
            wait.until(d -> !d.findElements(MAIN_SCREEN_HOME).isEmpty()
                    || !d.findElements(SEARCH_TAB).isEmpty()
                    || !d.findElements(SEARCH_ENTRY).isEmpty());
        } else if (!driver.findElements(SEARCH_TAB).isEmpty()
                && driver.findElements(MAIN_SCREEN_HOME).isEmpty()
                && driver.findElements(SEARCH_ENTRY).isEmpty()) {
            if (!driver.findElements(NAVIGATE_UP).isEmpty()) {
                driver.findElement(NAVIGATE_UP).click();
            } else {
                driver.navigate().back();
            }
            wait.until(d -> !d.findElements(MAIN_SCREEN_HOME).isEmpty()
                    || !d.findElements(SEARCH_ENTRY).isEmpty());
        }

        if (!driver.findElements(SEARCH_INPUT).isEmpty()) {
            return;
        }
        if (!driver.findElements(SEARCH_ENTRY).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_ENTRY)).click();
        } else {
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_TAB)).click();
            dismissSearchPromoIfPresent();
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_ENTRY)).click();
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_INPUT));
    }

    private void dismissSearchPromoIfPresent() {
        By closeButton = AppiumBy.accessibilityId("Close");
        if (!driver.findElements(closeButton).isEmpty()) {
            driver.findElement(closeButton).click();
        }
    }

    public String firstResultTitle() {
        return wait.until(d -> d.findElements(RESULT_TITLE).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null)).getText().trim();
    }

    public void openFirstResult() {
        wait.until(ExpectedConditions.elementToBeClickable(RESULT_TITLE)).click();
        wait.until(d -> !d.findElements(ARTICLE_TITLE).isEmpty()
                || !d.findElements(DONATION_PROMPT_CLOSE).isEmpty());
        if (!driver.findElements(DONATION_PROMPT_CLOSE).isEmpty()) {
            driver.findElement(DONATION_PROMPT_CLOSE).click();
        }
        wait.until(d -> !d.findElements(ARTICLE_TITLE).isEmpty());
    }

    public String articleTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_TITLE)).getText().trim();
    }

    public boolean isArticleTitleVisible() {
        return !driver.findElements(ARTICLE_CONTENT).isEmpty()
                && !driver.findElements(ARTICLE_TITLE).isEmpty();
    }

    public boolean scrollToText(String text) {
        By articleText = AppiumBy.androidUIAutomator(
                "new UiSelector().className(\"android.widget.TextView\").textContains(\"" + escapeForUiAutomator(text) + "\")");
        try {
            if (!driver.findElements(articleText).stream().anyMatch(WebElement::isDisplayed)) {
                wait.until(ExpectedConditions.elementToBeClickable(ARTICLE_TOC)).click();
            }
            WebElement target = wait.until(d -> d.findElements(articleText).stream()
                    .filter(WebElement::isDisplayed).findFirst().orElse(null));
            driver.executeScript("mobile: scrollGesture", java.util.Map.of(
                    "left", 40,
                    "top", 350,
                    "width", 1000,
                    "height", 1700,
                    "direction", "down",
                    "percent", 0.75));
            return wait.until(ExpectedConditions.visibilityOf(target)).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException | org.openqa.selenium.NoSuchElementException exception) {
            return false;
        }
    }

    public boolean articleContainsText(String text) {
        return !driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + escapeForUiAutomator(text) + "\")")).isEmpty();
    }

    private static String escapeForUiAutomator(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
