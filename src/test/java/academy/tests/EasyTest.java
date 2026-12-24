package academy.tests;

// Bu üç alət nəticəni yoxlayır. JUnit kitabxanasından gəlir.
import static org.junit.jupiter.api.Assertions.assertEquals; // iki şey eynidir?
import static org.junit.jupiter.api.Assertions.assertFalse;  // bu, yalandır?
import static org.junit.jupiter.api.Assertions.assertTrue;   // bu, doğrudur?

import java.util.List; // siyahı

import org.junit.jupiter.api.DisplayName; // testə aydın ad vermək üçün
import org.junit.jupiter.api.Tag;         // testə etiket yapışdırmaq üçün
import org.junit.jupiter.api.Test;        // "bu, testdir" demək üçün
import org.openqa.selenium.By;            // elementin ünvanı
import org.openqa.selenium.WebElement;    // səhifədə bir şey: düymə, xana, yazı
import org.openqa.selenium.support.ui.ExpectedConditions; // "nəyi gözləyirik?"
import org.openqa.selenium.support.ui.Select;             // açılan siyahı üçün

import academy.BaseTest; // Chrome-u açan və bağlayan fayl

/**
 * ASAN TESTLƏR. BURADAN BAŞLA!
 *
 * Test nədir? Robota verdiyimiz tapşırıq. Hər tapşırıqda 3 addım var:
 *   1. HAZIRLIQ - saytı aç
 *   2. HƏRƏKƏT  - nəsə yaz və ya bas
 *   3. YOXLAMA  - gözlədiyimiz oldu?
 *
 * Nə haradan gəlir?
 *   driver (robot), wait (saat), baseUrl (ünvan), testId (ad)  -> BaseTest faylından
 *   @Test, assertEquals, assertTrue                            -> JUnit-dən
 *   ExpectedConditions, Select                                 -> Selenium-dan
 */
@Tag("easy") // etiket: "asan". Yalnız asanları işə salmaq üçün: ./mvnw test -Dgroups=easy
class EasyTest extends BaseTest { // extends = BaseTest-də nə varsa, burada da var

    /**
     * TAPŞIRIQ 1: Sayt açılır?
     * Niyə? Mağazanın qapısı açılmırsa, içəridə yoxlamağa heç nə yoxdur.
     */
    @Test // JUnit-ə deyirik: "bu, testdir, işə sal"
    @DisplayName("Əsas səhifə açılır")
    void mainPageOpens() {
        // 1. HAZIRLIQ: robot saytı açır
        driver.get(baseUrl);

        // 2. GÖZLƏYİRİK: ilk mal görünsün. Mallar bir az gec gəlir.
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("product-card")));

        // 3. YOXLAMA: assertEquals(nə gözləyirik, nə aldıq)
        assertEquals("QA Practice Shop", driver.getTitle()); // getTitle = Chrome vərəqinin adı
        assertTrue(driver.findElement(testId("logo")).isDisplayed()); // loqo görünür?
    }

    /**
     * TAPŞIRIQ 2: Axtarış işləyir?
     * Niyə? "Webcam" axtaran adama yalnız veb-kameralar göstərilməlidir.
     */
    @Test
    @DisplayName("Webcam axtaranda yalnız veb-kameralar çıxır")
    void searchFindsProduct() {
        driver.get(baseUrl);
        // "Найдено: ..." yazısını yadda saxlayırıq. Sonra bu yazı dəyişəcək.
        WebElement oldCounter = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("results-count")));

        driver.findElement(testId("search-input")).sendKeys("Webcam"); // xanaya yaz
        driver.findElement(testId("search-submit")).click();           // axtar düyməsinə bas

        // Köhnə mallar getsin, yeniləri gəlsin. Yoxsa robot köhnə mallara baxar.
        wait.until(ExpectedConditions.stalenessOf(oldCounter));
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("product-name")));

        // findElement = birini tap. findElements = hamısını tap.
        List<WebElement> names = driver.findElements(testId("product-name"));
        assertFalse(names.isEmpty()); // siyahı boş deyil, yəni nəsə tapıldı
        for (WebElement name : names) { // hər ada bir-bir baxırıq
            // toLowerCase = hərfləri kiçik et. Onda Webcam və webcam eyni olur.
            assertTrue(name.getText().toLowerCase().contains("webcam")); // adında webcam var?
        }
    }

    /**
     * TAPŞIRIQ 3: Olmayan malı axtaraq.
     * Niyə? Mal yoxdursa, sayt bunu düzgün deməlidir. Belə testə "neqativ test" deyirlər.
     */
    @Test
    @DisplayName("Olmayan mal tapılmır")
    void searchWithoutResults() {
        driver.get(baseUrl);
        // elementToBeClickable = xana hazır olsun, ona basmaq mümkün olsun
        WebElement search = wait.until(
                ExpectedConditions.elementToBeClickable(testId("search-input")));

        search.sendKeys("такого товара нет 12345"); // uydurma ad: belə mal yoxdur
        driver.findElement(testId("search-submit")).click();

        // Sayt "heç nə tapılmadı" yazısını göstərməlidir
        WebElement message = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("empty-results")));
        assertFalse(message.getText().isEmpty()); // yazı boş deyil
        assertTrue(driver.findElements(testId("product-card")).isEmpty()); // heç bir mal yoxdur
    }

    /**
     * TAPŞIRIQ 4: Saytın dili dəyişir?
     * Niyə? Saytda 3 dil var. Dili dəyişəndə yazılar da dəyişməlidir.
     */
    @Test
    @DisplayName("Dil dəyişir: Войти -> Log in")
    void changeLanguage() {
        driver.get(baseUrl);
        // Bu ünvan bir neçə dəfə lazımdır, ona görə ona ad verib saxlayırıq
        By loginLink = testId("login-link");

        // Select = açılan siyahı ilə işləyən alət
        Select language = new Select(wait.until(
                ExpectedConditions.elementToBeClickable(testId("lang-select"))));

        // "ru" və "en" saytın kodundan götürülüb: <option value="en">
        language.selectByValue("ru"); // rus dilini seç
        wait.until(ExpectedConditions.textToBePresentInElementLocated(loginLink, "Войти"));

        language.selectByValue("en"); // ingilis dilini seç
        wait.until(ExpectedConditions.textToBePresentInElementLocated(loginLink, "Log in"));

        assertEquals("Log in", driver.findElement(loginLink).getText()); // yazı ingiliscədir?
    }

    /**
     * TAPŞIRIQ 5: Mala basanda HƏMİN mal açılır?
     * Niyə? Alma seçən adama armud göstərmək olmaz.
     */
    @Test
    @DisplayName("Seçilən mal açılır")
    void openProduct() {
        driver.get(baseUrl);
        // Səhifədə çox mal var. Selenium birincisini götürür.
        WebElement firstProduct = wait.until(
                ExpectedConditions.elementToBeClickable(testId("product-name")));

        // Adı basmamışdan ƏVVƏL oxuyuruq, çünki basandan sonra bu səhifə gedəcək
        String expectedName = firstProduct.getText();
        firstProduct.click();

        // Yeni səhifədə malın adını gözləyirik
        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("product-title")));
        assertEquals(expectedName, title.getText()); // iki ad eynidir?
        // getCurrentUrl = yuxarıdakı ünvan. Məsələn: .../products/34
        assertTrue(driver.getCurrentUrl().contains("/products/"));
    }
    
    @Test
void loginPageTest() throws InterruptedException {
    driver.get(baseUrl);
}



}