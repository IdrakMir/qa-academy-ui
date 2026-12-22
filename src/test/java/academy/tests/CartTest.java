package academy.tests;

// Nəticəni yoxlayan alətlər (JUnit)
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse; // "şərt düz deyilsə, testi burax keç"

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import academy.BaseTest;          // Chrome-u açır və bağlayır
import academy.Config;            // e-poçt və şifrə
import academy.pages.CatalogPage; // toNumber metodu üçün

/**
 * ƏN ÇƏTİN TEST: robot əsl alıcı kimi davranır.
 *
 * Robot nə edir?
 *   1. Sayta daxil olur        -> login()
 *   2. Səbəti boşaldır         -> clearCart()
 *   3. Səbətə bir mal qoyur    -> addProductToCart()
 *   4. Maldan iki dənə edir    -> increaseQuantity()
 *   5. Pulu yoxlayır və malı silir
 *
 * E-poçt və şifrə haradan gəlir?
 *   .env faylı -> Config -> bu test
 *
 * QAYDA: şifrəni heç vaxt kodun içinə yazma! Kod GitHub-a gedir, onu hamı görər.
 * DİQQƏT: bu test səbəti boşaldır. Ona görə yalnız tədris hesabından istifadə et.
 */
@Tag("hard")
@Tag("login") // ikinci etiket. Yalnız bu testi işə salmaq: ./mvnw test -Dgroups=login
class CartTest extends BaseTest {

    /**
     * Malın nömrəsi. Saytda malı aç və yuxarıdakı ünvana bax: .../products/32
     * 32 = Webcam HD 1080p. Bu mal bitsə, başqa malın nömrəsini yaz.
     */
    private static final int PRODUCT_ID = 32;

    /** Səbətdə BİZİM malın sətri. Səbətdə çox mal ola bilər, nömrəsinə görə tapırıq. */
    private static final String LINE =
            "[data-testid='cart-line'][data-product-id='" + PRODUCT_ID + "']";

    /** Əsas test. Qısadır, çünki hər addım aşağıda ayrıca yazılıb. */
    @Test
    @DisplayName("Malı səbətə qoy, sayını dəyiş, sil")
    void addChangeAndRemoveProduct() {
        // .env faylında e-poçt və ya şifrə yoxdursa, test uğursuz olmur, sadəcə buraxılır
        assumeFalse(Config.email().isEmpty() || Config.password().isEmpty(),
                "SHOP_EMAIL və SHOP_PASSWORD dəyərlərini .env faylına yaz (README-yə bax)");

        login();
        clearCart();
        double price = addProductToCart(); // metod bizə malın qiymətini qaytarır
        increaseQuantity();

        // 2 mal = qiymət * 2. Məsələn: 13.90 * 2 = 27.80
        // 0.001 = çox kiçik fərqə icazə. Kompüter nöqtəli rəqəmləri tam dəqiq saxlamır.
        String lineTotal = driver.findElement(inLine("line-total")).getText();
        assertEquals(price * 2, CatalogPage.toNumber(lineTotal), 0.001);

        // Malı silirik. Sayt "səbət boşdur" deməlidir.
        driver.findElement(inLine("line-remove")).click();
        WebElement emptyMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("cart-empty")));
        assertTrue(emptyMessage.isDisplayed());
    }

    /** ADDIM 1: sayta daxil oluruq. next=/cart = "sonra məni səbətə apar". */
    private void login() {
        driver.get(baseUrl + "/login?next=/cart");
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("email")))
                .sendKeys(Config.email()); // e-poçtu yaz
        driver.findElement(testId("password")).sendKeys(Config.password()); // şifrəni yaz
        driver.findElement(testId("login-submit")).click(); // giriş düyməsinə bas
    }

    /**
     * ADDIM 2: səbəti boşaldırıq.
     * Niyə? Oyundan əvvəl masanı yığışdırmaq kimi: köhnə mallar hesabı qarışdırmasın.
     */
    private void clearCart() {
        // Səbət açılsın: ya boşdur, ya da içində mal var (or = "və ya")
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(testId("cart-empty")),
                ExpectedConditions.visibilityOfElementLocated(testId("cart-line"))));

        List<WebElement> lines = driver.findElements(testId("cart-line")); // bütün mallar
        while (!lines.isEmpty()) { // səbət boş olmadıqca təkrar et
            WebElement first = lines.get(0); // birinci malı götür
            first.findElement(testId("line-remove")).click(); // onun "sil" düyməsinə bas
            wait.until(ExpectedConditions.stalenessOf(first)); // o mal yox olsun
            lines = driver.findElements(testId("cart-line")); // yenidən bax: nə qaldı?
        }
    }

    /** ADDIM 3: malı səbətə qoyuruq və qiymətini yadda saxlayırıq. */
    private double addProductToCart() {
        driver.get(baseUrl + "/products/" + PRODUCT_ID); // malın səhifəsini aç
        WebElement addButton = wait.until(
                ExpectedConditions.elementToBeClickable(testId("add-to-cart")));
        String priceText = driver.findElement(testId("product-detail-price")).getText();
        addButton.click(); // "səbətə at"

        // Yuxarıda səbətin yanında 1 rəqəmi görünsə, mal səbətdədir
        wait.until(ExpectedConditions.textToBePresentInElementLocated(testId("cart-count"), "1"));
        return CatalogPage.toNumber(priceText); // qiyməti testə qaytarırıq
    }

    /** ADDIM 4: səbətdə "+" düyməsinə basırıq. 1 mal idi, 2 oldu. */
    private void increaseQuantity() {
        driver.get(baseUrl + "/cart"); // səbəti aç
        By quantity = inLine("line-qty"); // malın sayı yazılan yer
        wait.until(ExpectedConditions.textToBePresentInElementLocated(quantity, "1"));
        driver.findElement(inLine("line-increase")).click(); // "+" düyməsi
        wait.until(ExpectedConditions.textToBePresentInElementLocated(quantity, "2"));
    }

    /**
     * Köməkçi: BİZİM malın sətrindəki düyməni tapır.
     * Niyə? "+" və "sil" düymələri hər malda var. Bizə yalnız öz malımızınkı lazımdır.
     */
    private static By inLine(String name) {
        return By.cssSelector(LINE + " [data-testid='" + name + "']");
    }
}
