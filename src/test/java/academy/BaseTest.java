package academy;

import java.time.Duration; // время: 10 секунд, 5 минут

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * ОСНОВА ДЛЯ ВСЕХ ТЕСТОВ: открывает браузер до теста и закрывает после.
 *
 * Как это попадает в тесты: класс теста пишет "extends BaseTest" (наследует BaseTest)
 * и получает отсюда driver, wait, baseUrl и метод testId.
 * Поэтому в самих тестах вы не увидите, где они создаются: они создаются здесь.
 *
 * Порядок работы для КАЖДОГО теста:
 *   openBrowser()  ->  сам тест  ->  closeBrowser()
 */
public abstract class BaseTest { // abstract: сам по себе не запускается, только наследуется

    // protected значит, что переменные видны в классах-наследниках, то есть в тестах.

    /** Браузер. Через него мы открываем страницы и ищем элементы. */
    protected WebDriver driver;

    /** Ожидание: ждёт нужное событие на странице, но не дольше 10 секунд. */
    protected WebDriverWait wait;

    /** Адрес сайта. Берётся из класса Config. */
    protected final String baseUrl = Config.baseUrl();

    /**
     * Открывает новый чистый Chrome.
     * Нигде не вызывается руками: @BeforeEach говорит JUnit "выполни перед каждым тестом".
     */
    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions(); // настройки запуска Chrome
        options.addArguments("--window-size=1400,1000"); // размер окна

        // Если тесты запустили с -Dheadless=true, окно браузера не показываем.
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }

        driver = new ChromeDriver(options); // здесь открывается браузер
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Закрывает браузер.
     * @AfterEach говорит JUnit "выполни после каждого теста", даже если тест упал.
     */
    @AfterEach
    void closeBrowser() {
        if (driver != null) { // null, если браузер не смог открыться: закрывать нечего
            driver.quit();
        }
    }

    /**
     * Создаёт локатор, то есть "адрес" элемента на странице.
     *
     * Откуда берётся имя: на сайте нажмите на элемент правой кнопкой -> "Просмотреть код"
     * и найдите data-testid. Например, в коде сайта написано
     *     <input data-testid="search-input">
     * значит, в тесте пишем testId("search-input").
     *
     * static позволяет вызывать метод и из CatalogPage: BaseTest.testId(...).
     */
    public static By testId(String name) {
        return By.cssSelector("[data-testid='" + name + "']");
    }
}
