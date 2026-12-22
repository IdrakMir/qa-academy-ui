package academy.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import academy.BaseTest;
import academy.Config;
import academy.pages.CatalogPage;

/**
 * САМЫЙ СЛОЖНЫЙ ТЕСТ: полный путь покупателя (вход -> товар -> корзина).
 *
 * Нужен учебный аккаунт. Почта и пароль лежат в файле .env (см. README).
 * Путь данных: файл .env -> класс Config -> этот тест.
 * Пароль НИКОГДА не пишут прямо в коде: код попадает на GitHub, и его увидят все.
 *
 * ВНИМАНИЕ: тест очищает корзину этого аккаунта.
 */
@Tag("hard")
@Tag("login") // меток может быть несколько
class CartTest extends BaseTest {

    /**
     * Номер товара. Взят из адреса его страницы: .../products/32 (Webcam HD 1080p).
     * Если товар закончится, откройте другой товар и впишите его номер.
     */
    private static final int PRODUCT_ID = 32;

    /** Строка нашего товара в корзине: ищем и по data-testid, и по номеру товара. */
    private static final String LINE =
            "[data-testid='cart-line'][data-product-id='" + PRODUCT_ID + "']";

    /** Главный тест. Он короткий, потому что каждый шаг вынесен в свой метод ниже. */
    @Test
    @DisplayName("Добавить товар, изменить количество, удалить")
    void addChangeAndRemoveProduct() {
        // assumeFalse: если почта или пароль пустые, тест не падает, а пропускается
        assumeFalse(Config.email().isEmpty() || Config.password().isEmpty(),
                "Впишите SHOP_EMAIL и SHOP_PASSWORD в файл .env (см. README)");

        login();
        clearCart();
        double price = addProductToCart(); // метод возвращает цену товара, она нужна ниже
        increaseQuantity();

        // Две штуки должны стоить цена * 2.
        // 0.001 - допустимая погрешность: дробные числа компьютер хранит неточно
        String lineTotal = driver.findElement(inLine("line-total")).getText();
        assertEquals(price * 2, CatalogPage.toNumber(lineTotal), 0.001);

        // Удаляем товар: сайт должен показать, что корзина пуста
        driver.findElement(inLine("line-remove")).click();
        WebElement emptyMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("cart-empty")));
        assertTrue(emptyMessage.isDisplayed());
    }

    /** Шаг 1. Входит в аккаунт. После входа сайт сам откроет корзину (next=/cart). */
    private void login() {
        driver.get(baseUrl + "/login?next=/cart");
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("email")))
                .sendKeys(Config.email());
        driver.findElement(testId("password")).sendKeys(Config.password());
        driver.findElement(testId("login-submit")).click();
    }

    /**
     * Шаг 2. Удаляет из корзины всё, что осталось с прошлого раза.
     * Зачем: тест должен начинаться с одинаковых условий, иначе результат будет случайным.
     */
    private void clearCart() {
        // Ждём, пока корзина загрузится: она либо пустая, либо с товарами (or - "или")
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(testId("cart-empty")),
                ExpectedConditions.visibilityOfElementLocated(testId("cart-line"))));

        List<WebElement> lines = driver.findElements(testId("cart-line"));
        while (!lines.isEmpty()) { // пока в корзине что-то есть
            WebElement first = lines.get(0);
            first.findElement(testId("line-remove")).click(); // ищем кнопку внутри этой строки
            wait.until(ExpectedConditions.stalenessOf(first)); // ждём, пока строка исчезнет
            lines = driver.findElements(testId("cart-line")); // смотрим, что осталось
        }
    }

    /** Шаг 3. Добавляет одну штуку товара и возвращает его цену. */
    private double addProductToCart() {
        driver.get(baseUrl + "/products/" + PRODUCT_ID);
        WebElement addButton = wait.until(
                ExpectedConditions.elementToBeClickable(testId("add-to-cart")));
        String priceText = driver.findElement(testId("product-detail-price")).getText();
        addButton.click();

        // Счётчик в шапке показал 1, значит сервер принял товар
        wait.until(ExpectedConditions.textToBePresentInElementLocated(testId("cart-count"), "1"));
        return CatalogPage.toNumber(priceText);
    }

    /** Шаг 4. Открывает корзину и нажимает "+", чтобы стало две штуки. */
    private void increaseQuantity() {
        driver.get(baseUrl + "/cart");
        By quantity = inLine("line-qty");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(quantity, "1"));
        driver.findElement(inLine("line-increase")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(quantity, "2"));
    }

    /**
     * Помощник: локатор элемента ВНУТРИ строки нашего товара.
     * Зачем: кнопки "+" и "удалить" есть у каждого товара, а нам нужна кнопка нашего.
     */
    private static By inLine(String name) {
        return By.cssSelector(LINE + " [data-testid='" + name + "']");
    }
}
