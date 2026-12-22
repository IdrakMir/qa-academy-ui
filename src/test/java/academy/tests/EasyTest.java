package academy.tests;

// import static позволяет писать assertEquals(...) вместо Assertions.assertEquals(...)
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import academy.BaseTest;

/**
 * ЛЁГКИЕ ТЕСТЫ. Начните с этого файла.
 *
 * Каждый тест состоит из трёх шагов:
 *   1. ПОДГОТОВКА - открыть страницу
 *   2. ДЕЙСТВИЕ   - нажать или ввести
 *   3. ПРОВЕРКА   - assert... сравнивает результат с ожиданием
 *
 * Откуда что берётся:
 *   driver, wait, baseUrl, testId(...)  - из BaseTest (потому что extends BaseTest)
 *   @Test, assertEquals, assertTrue     - из библиотеки JUnit
 *   ExpectedConditions, Select          - из библиотеки Selenium
 */
@Tag("easy") // метка: можно запустить только лёгкие тесты
class EasyTest extends BaseTest {

    /**
     * Зачем: если главная страница не открывается, остальное проверять нет смысла.
     */
    @Test // говорит JUnit: этот метод - тест, его надо запустить
    @DisplayName("Главная страница открывается") // понятное имя теста
    void mainPageOpens() {
        // 1. Подготовка: открываем сайт
        driver.get(baseUrl);

        // 2. Ждём первый товар. Товары приходят с сервера не сразу,
        //    поэтому без ожидания тест искал бы их слишком рано и упал.
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("product-card")));

        // 3. Проверка. assertEquals(что ожидаем, что получили)
        assertEquals("QA Practice Shop", driver.getTitle()); // getTitle - название вкладки
        // assertTrue проходит, если внутри скобок правда
        assertTrue(driver.findElement(testId("logo")).isDisplayed());
    }

    /**
     * Зачем: покупатель ищет товар и должен увидеть только подходящие.
     */
    @Test
    @DisplayName("Поиск Webcam показывает только веб-камеры")
    void searchFindsProduct() {
        driver.get(baseUrl);
        // Запоминаем надпись "Найдено", чтобы потом понять, что список обновился
        WebElement oldCounter = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("results-count")));

        // sendKeys печатает текст в поле, click нажимает кнопку
        driver.findElement(testId("search-input")).sendKeys("Webcam");
        driver.findElement(testId("search-submit")).click();

        // Ждём, пока исчезнет старый список и появится новый.
        // Иначе можно случайно проверить товары, которые были ДО поиска.
        wait.until(ExpectedConditions.stalenessOf(oldCounter));
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("product-name")));

        // findElement находит один элемент, findElements - список всех
        List<WebElement> names = driver.findElements(testId("product-name"));
        assertFalse(names.isEmpty()); // список не пустой
        for (WebElement name : names) { // проверяем каждое название по очереди
            // toLowerCase делает буквы маленькими, чтобы Webcam и webcam считались одинаковыми
            assertTrue(name.getText().toLowerCase().contains("webcam"));
        }
    }

    /**
     * Негативный тест: проверяем, что сайт правильно ведёт себя, когда товара НЕТ.
     */
    @Test
    @DisplayName("Несуществующий товар не находится")
    void searchWithoutResults() {
        driver.get(baseUrl);
        WebElement search = wait.until(
                ExpectedConditions.elementToBeClickable(testId("search-input")));

        search.sendKeys("такого товара нет 12345");
        driver.findElement(testId("search-submit")).click();

        // Сайт должен показать сообщение "ничего не найдено"
        WebElement message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("empty-results")));
        assertFalse(message.getText().isEmpty()); // в сообщении есть текст
        assertTrue(driver.findElements(testId("product-card")).isEmpty()); // товаров нет
    }

    /**
     * Зачем: на сайте три языка, и переключатель должен менять тексты.
     */
    @Test
    @DisplayName("Язык меняется: Войти -> Log in")
    void changeLanguage() {
        driver.get(baseUrl);
        // Сохраняем локатор в переменную, потому что он нужен несколько раз
        By loginLink = testId("login-link");

        // Select - класс Selenium для выпадающих списков <select>
        Select language = new Select(wait.until(
                ExpectedConditions.elementToBeClickable(testId("lang-select"))));

        // "ru" и "en" взяты с сайта: <option value="en">EN</option>
        language.selectByValue("ru");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(loginLink, "Войти"));

        language.selectByValue("en");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(loginLink, "Log in"));

        assertEquals("Log in", driver.findElement(loginLink).getText());
    }

    /**
     * Зачем: клик по товару должен открыть именно его, а не другой товар.
     */
    @Test
    @DisplayName("Клик открывает выбранный товар")
    void openProduct() {
        driver.get(baseUrl);
        // Если подходящих элементов несколько, Selenium берёт первый
        WebElement firstProduct = wait.until(
                ExpectedConditions.elementToBeClickable(testId("product-name")));

        // Название запоминаем ДО клика: после клика старая страница исчезнет
        String expectedName = firstProduct.getText();
        firstProduct.click();

        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("product-title")));
        assertEquals(expectedName, title.getText());
        // getCurrentUrl - адрес открытой страницы, например .../products/34
        assertTrue(driver.getCurrentUrl().contains("/products/"));
    }
}
