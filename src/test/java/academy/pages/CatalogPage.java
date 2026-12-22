package academy.pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import academy.BaseTest;

/**
 * СТРАНИЦА КАТАЛОГА (этот приём называется Page Object).
 *
 * Идея: один класс описывает одну страницу сайта. Здесь лежит "КАК нажать",
 * а в тесте остаётся "ЧТО сделать": catalog.sortBy("price").
 * Поменялась кнопка на сайте - исправляем только этот файл.
 *
 * Кто использует: HardTest.
 */
public class CatalogPage {

    // ===== ЛОКАТОРЫ: где находятся элементы =====
    // Имена в кавычках взяты из атрибутов data-testid на сайте.
    private static final By CATEGORY = BaseTest.testId("category-select");   // список категорий
    private static final By SORT = BaseTest.testId("sort-select");           // список сортировок
    private static final By MIN_PRICE = BaseTest.testId("min-price");        // поле "Цена от"
    private static final By MAX_PRICE = BaseTest.testId("max-price");        // поле "до"
    private static final By PRICE_BUTTON = BaseTest.testId("price-apply");   // кнопка с галочкой
    private static final By RESET_BUTTON = BaseTest.testId("filters-reset"); // кнопка сброса
    private static final By COUNTER = BaseTest.testId("results-count");      // надпись "Найдено: 34"
    private static final By CARD = BaseTest.testId("product-card");          // карточка товара
    private static final By NAME = BaseTest.testId("product-name");          // название товара
    private static final By PRICE = BaseTest.testId("product-price");        // цена товара
    private static final By NEXT_PAGE = BaseTest.testId("page-next");        // кнопка "Вперёд"

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Конструктор: выполняется, когда в тесте пишут new CatalogPage(driver).
     * Получает браузер от теста, чтобы работать в том же самом окне.
     */
    public CatalogPage(WebDriver driver) {
        this.driver = driver; // this.driver - переменная класса, driver - то, что передал тест
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ===== ДЕЙСТВИЯ: что можно сделать на странице =====

    /** Открывает каталог и ждёт, пока загрузятся товары. */
    public void open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(COUNTER));
    }

    /** Выбирает категорию по названию, например "Books". */
    public void chooseCategory(String name) {
        // Категории приходят с сервера, поэтому ждём, пока нужная появится в списке.
        wait.until(ExpectedConditions.textToBePresentInElementLocated(CATEGORY, name));
        WebElement oldCounter = driver.findElement(COUNTER);
        // Select - класс Selenium для выпадающих списков.
        new Select(driver.findElement(CATEGORY)).selectByVisibleText(name);
        waitForNewList(oldCounter);
    }

    /**
     * Выбирает сортировку.
     * Возможные значения: price, -price, name, rating.
     * Они взяты с сайта: <option value="price">Цена ↑</option>
     */
    public void sortBy(String value) {
        WebElement oldCounter = driver.findElement(COUNTER);
        new Select(driver.findElement(SORT)).selectByValue(value);
        waitForNewList(oldCounter);
    }

    /** Вводит цену "от" и "до" и нажимает кнопку с галочкой. */
    public void setPrice(int min, int max) {
        WebElement oldCounter = driver.findElement(COUNTER);
        // sendKeys печатает текст, поэтому число превращаем в строку.
        driver.findElement(MIN_PRICE).sendKeys(String.valueOf(min));
        driver.findElement(MAX_PRICE).sendKeys(String.valueOf(max));
        driver.findElement(PRICE_BUTTON).click();
        waitForNewList(oldCounter);
    }

    /** Нажимает сброс. На этом сайте он очищает цену, но оставляет категорию. */
    public void resetFilters() {
        WebElement oldCounter = driver.findElement(COUNTER);
        driver.findElement(RESET_BUTTON).click();
        waitForNewList(oldCounter);
    }

    /**
     * Переходит на следующую страницу каталога.
     * Возвращает true, если перешли, и false, если мы уже на последней странице.
     */
    public boolean goToNextPage() {
        // findElements (с буквой s) возвращает список. Если кнопки нет, список пустой, ошибки нет.
        List<WebElement> buttons = driver.findElements(NEXT_PAGE);
        if (buttons.isEmpty() || !buttons.get(0).isEnabled()) { // ! означает "не"
            return false;
        }
        WebElement button = buttons.get(0); // счёт начинается с 0, поэтому это первый элемент
        WebElement oldCounter = driver.findElement(COUNTER);
        // Кнопка внизу страницы, поэтому сначала прокручиваем к ней.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'})", button);
        button.click();
        waitForNewList(oldCounter);
        return true;
    }

    // ===== ДАННЫЕ: что сейчас видно на странице =====

    /** Возвращает названия всех товаров на текущей странице. */
    public List<String> names() {
        List<String> result = new ArrayList<>(); // пустой список, который сейчас заполним
        for (WebElement element : driver.findElements(NAME)) { // для каждого названия на странице
            result.add(element.getText());
        }
        return result;
    }

    /** Возвращает цены всех товаров на текущей странице в виде чисел. */
    public List<Double> prices() {
        List<Double> result = new ArrayList<>();
        for (WebElement element : driver.findElements(PRICE)) {
            result.add(toNumber(element.getText()));
        }
        return result;
    }

    /** Возвращает число из надписи "Найдено: 34". */
    public int total() {
        String text = driver.findElement(COUNTER).getText();
        return Integer.parseInt(text.replaceAll("[^0-9]", "")); // удаляем всё, кроме цифр
    }

    /** Возвращает ссылку на первый товар. Она лежит в атрибуте href карточки. */
    public String firstProductLink() {
        return driver.findElement(CARD).getAttribute("href");
    }

    // ===== ПОМОЩНИКИ =====

    /**
     * Превращает текст "279.00 AZN" в число 279.0.
     * Зачем: текст нельзя сравнить как цену ("100" как текст меньше, чем "20").
     */
    public static double toNumber(String text) {
        return Double.parseDouble(text.replaceAll("[^0-9.]", "")); // оставляем цифры и точку
    }

    /**
     * Ждёт, пока старый список исчезнет и загрузится новый.
     *
     * Зачем: после клика старые товары ещё мгновение видны, и тест мог бы проверить их.
     * Поэтому до клика запоминаем старую надпись "Найдено", а после ждём:
     *   1) stalenessOf - старой надписи больше нет на странице;
     *   2) visibilityOf... - появилась новая.
     */
    private void waitForNewList(WebElement oldCounter) {
        wait.until(ExpectedConditions.stalenessOf(oldCounter));
        wait.until(ExpectedConditions.visibilityOfElementLocated(COUNTER));
    }
}
