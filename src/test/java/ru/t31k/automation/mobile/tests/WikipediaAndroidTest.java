package ru.t31k.automation.mobile.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

/** Проверки главного экрана, поиска, заголовка статьи и прокрутки на Android. */
public class WikipediaAndroidTest extends BaseAndroidTest {

    @Test(description = "Wikipedia показывает главный экран с доступным поиском")
    public void mainScreenIsDisplayed() {
        Assert.assertTrue(wikipedia.isMainScreenDisplayed(), "На главном экране должна отображаться кнопка поиска");
    }

    @Test(description = "Вкладка поиска отображает поисковую строку")
    public void searchFieldIsAvailable() {
        wikipedia.openSearchTab();
        Assert.assertTrue(wikipedia.searchFieldIsDisplayed(), "Поле поиска должно отображаться во вкладке Search");
    }

    @Test(description = "Поиск Selenium возвращает результат с ожидаемым заголовком")
    public void searchReturnsExpectedArticle() {
        wikipedia.startSearch("Selenium (software)");
        Assert.assertTrue(wikipedia.firstResultTitle().contains("Selenium"), "В результатах поиска должна быть статья Selenium");
        wikipedia.openFirstResult();
        Assert.assertTrue(wikipedia.articleTitle().contains("Selenium"), "Заголовок открытой статьи должен содержать Selenium");
    }

    @Test(description = "Статья открывается и поддерживает прокрутку до раздела History")
    public void articleCanBeScrolledToHistory() {
        wikipedia.startSearch("Selenium (software)");
        wikipedia.openFirstResult();
        Assert.assertTrue(wikipedia.articleTitle().contains("Selenium"), "Перед прокруткой проверяем правильную статью");
        Assert.assertTrue(wikipedia.scrollToText("History"), "В открытой статье должен быть найден раздел History");
    }
}
