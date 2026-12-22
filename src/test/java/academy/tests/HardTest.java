package academy.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;

import academy.BaseTest;
import academy.pages.CatalogPage;

/**
 * СЛОЖНЫЕ ТЕСТЫ. Переходите к ним после EasyTest.
 *
 * Что нового:
 *   - клики и локаторы каталога лежат в классе CatalogPage (Page Object)
 *   - проверяем сразу несколько страниц каталога
 *   - работаем с двумя вкладками
 *
 * Откуда что берётся:
 *   driver, wait, baseUrl, testId(...)  - из BaseTest
 *   catalog.sortBy(...), catalog.prices() и другие - из CatalogPage
 */
@Tag("hard")
class HardTest extends BaseTest {

    /** Страница каталога. Создаётся заново перед каждым тестом. */
    private CatalogPage catalog;

    /**
     * Подготовка перед каждым тестом этого файла.
     * JUnit сначала выполнит openBrowser() из BaseTest, затем этот метод,
     * поэтому driver здесь уже готов.
     */
    @BeforeEach
    void createPage() {
        catalog = new CatalogPage(driver);
    }

    /**
     * Зачем: частая ошибка сайтов - сортировать только первую страницу.
     * Поэтому собираем цены со ВСЕХ страниц и проверяем общий порядок.
     */
    @Test
    @DisplayName("Сортировка по цене верна на всех страницах")
    void sortByPriceOnAllPages() {
        catalog.open(baseUrl);
        catalog.sortBy("price"); // price = "Цена ↑", от дешёвых к дорогим

        // Берём цены с первой страницы, потом добавляем цены с остальных
        List<Double> allPrices = new ArrayList<>(catalog.prices());
        while (catalog.goToNextPage()) { // повторяем, пока есть следующая страница
            allPrices.addAll(catalog.prices());
        }

        // Собрали столько товаров, сколько написано в "Найдено"
        assertEquals(catalog.total(), allPrices.size());

        // Делаем копию и сортируем её сами. Если список сайта такой же, порядок верный
        List<Double> sortedPrices = new ArrayList<>(allPrices);
        Collections.sort(sortedPrices);
        assertEquals(sortedPrices, allPrices);
    }

    /**
     * Зачем: по отдельности фильтры могут работать, а вместе - мешать друг другу.
     */
    @Test
    @DisplayName("Фильтры работают вместе и сбрасываются")
    void filtersWorkTogetherAndReset() {
        catalog.open(baseUrl);
        int totalInShop = catalog.total(); // сколько всего товаров в магазине

        // Шаг 1: оставляем только книги
        catalog.chooseCategory("Books");
        int totalBooks = catalog.total();
        assertTrue(totalBooks > 0 && totalBooks < totalInShop); // && означает "и"

        // Шаг 2: из книг оставляем цены от 20 до 40
        catalog.setPrice(20, 40);
        List<Double> prices = catalog.prices();
        // Текст после запятой JUnit покажет, если проверка не пройдёт
        assertFalse(prices.isEmpty(), "Под фильтр не попал ни один товар, проверять нечего");
        for (double price : prices) {
            assertTrue(price >= 20 && price <= 40, "Лишняя цена: " + price);
        }
        assertTrue(catalog.total() < totalBooks); // товаров стало меньше

        // Шаг 3: сбрасываем цену. Категория остаётся, значит снова видим все книги
        catalog.resetFilters();
        assertEquals(totalBooks, catalog.total());
    }

    /**
     * Зачем: цена в каталоге и на странице товара должна быть одинаковой.
     */
    @Test
    @DisplayName("Товар в новой вкладке совпадает с каталогом")
    void productInNewTabMatchesCatalog() {
        catalog.open(baseUrl);

        // Запоминаем первый товар: get(0), потому что счёт начинается с 0
        String expectedName = catalog.names().get(0);
        double expectedPrice = catalog.prices().get(0);
        String link = catalog.firstProductLink();

        // У каждой вкладки есть свой номер. Запоминаем его, чтобы потом вернуться
        String catalogTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB); // открыли вкладку и перешли в неё
        driver.get(link);

        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("product-title")));
        String priceText = driver.findElement(testId("product-detail-price")).getText();
        assertEquals(expectedName, title.getText());
        assertEquals(expectedPrice, CatalogPage.toNumber(priceText));

        // close закрывает одну вкладку (а quit закрыл бы весь браузер)
        driver.close();
        driver.switchTo().window(catalogTab); // возвращаемся в каталог
        assertEquals(expectedName, catalog.names().get(0));
    }

    /**
     * Зачем: корзина личная. Человек без входа не должен её видеть.
     */
    @Test
    @DisplayName("Гостя из корзины отправляет на страницу входа")
    void guestCannotOpenCart() {
        // Пробуем открыть корзину напрямую, без входа
        driver.get(baseUrl + "/cart");

        // Сайт должен сам перевести нас на страницу входа
        wait.until(ExpectedConditions.urlContains("/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("login-submit")));

        // next=/cart - подсказка сайту: после входа вернуть человека в корзину
        assertTrue(driver.getCurrentUrl().contains("next=/cart"));
        assertTrue(driver.findElements(testId("cart-line")).isEmpty()); // товаров корзины не видно
    }
}
