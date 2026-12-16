package ru.t31k.automation.web.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.t31k.automation.config.TestConfig;
import ru.t31k.automation.web.pages.ArticlePage;
import ru.t31k.automation.web.pages.MainPage;

/** Основные сценарии поиска, навигации и отображения статей Wikipedia. */
public class WikipediaWebTest extends BaseWebTest {

    @Test(description = "Главная страница отображает заголовок, поле поиска и блок проектов Wikimedia")
    public void homePageDisplaysMainElements() {
        mainPage.open(TestConfig.webBaseUrl());
        Assert.assertTrue(mainPage.pageTitle().contains("Wikipedia"), "В заголовке документа должна быть указана Wikipedia");
        Assert.assertTrue(mainPage.isSearchVisible(), "На главной странице должно быть доступно поле поиска");
        Assert.assertTrue(mainPage.isSisterProjectsSectionDisplayed(),
                "На главной странице должен отображаться блок проектов Wikimedia");
    }

    @Test(description = "Поле поиска принимает и очищает текст запроса")
    public void searchFieldAcceptsAndClearsText() {
        mainPage.open(TestConfig.webBaseUrl());
        Assert.assertTrue(mainPage.searchFieldAcceptsAndClearsText("Selenium (software)"),
                "Поле поиска должно принимать и удалять введённый текст");
    }

    @DataProvider(name = "searchQueries")
    public Object[][] searchQueries() {
        return new Object[][] {
            {"Selenium (software)", "Selenium_(software)"},
            {"Appium", "Appium"}
        };
    }

    @Test(dataProvider = "searchQueries", description = "Поиск открывает статью с ожидаемым заголовком и адресом")
    public void searchOpensExpectedArticle(String query, String expectedUrlPart) {
        mainPage.open(TestConfig.webBaseUrl());
        mainPage.search(query);
        ArticlePage article = new ArticlePage(driver);
        Assert.assertTrue(article.heading().contains(query), "Заголовок статьи должен соответствовать запросу: " + query);
        Assert.assertTrue(article.currentUrl().contains(expectedUrlPart),
                "Адрес должен вести на статью: " + expectedUrlPart);
    }

    @Test(description = "Статья Selenium содержит оглавление Vector и раздел History после прокрутки")
    public void seleniumArticleHasContentsAndHistorySection() {
        ArticlePage article = new ArticlePage(driver);
        article.open(TestConfig.webBaseUrl() + "/wiki/Selenium_(software)");
        Assert.assertTrue(article.heading().contains("Selenium (software)"), "Открыта ожидаемая статья");
        Assert.assertTrue(article.hasTableOfContents(), "У статьи должно отображаться оглавление Vector (#vector-toc)");
        Assert.assertTrue(article.isSectionVisible("History"),
                "Раздел History должен находиться и прокручиваться в область просмотра");
    }

    @Test(description = "Пункт меню Contents открывает страницу содержания Wikipedia")
    public void mainMenuOpensContentsPage() {
        mainPage.open(TestConfig.webBaseUrl());
        mainPage.openContentsFromMainMenu();
        ArticlePage article = new ArticlePage(driver);
        Assert.assertTrue(article.heading().contains("Contents"),
                "По пункту меню Contents должна открыться страница содержания");
        Assert.assertTrue(article.currentUrl().contains("Wikipedia:Contents"),
                "Адрес должен вести на страницу Wikipedia:Contents");
    }
}
