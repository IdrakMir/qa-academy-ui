package academy.tests;

// Nəticəni yoxlayan alətlər (JUnit)
import static org.junit.jupiter.api.Assertions.assertEquals; // iki şey eynidir?
import static org.junit.jupiter.api.Assertions.assertFalse;  // bu, yalandır?
import static org.junit.jupiter.api.Assertions.assertTrue;   // bu, doğrudur?

import java.util.ArrayList;   // siyahı
import java.util.Collections; // siyahını sıraya düzmək üçün
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType; // yeni vərəq açmaq üçün
import org.openqa.selenium.support.ui.ExpectedConditions;

import academy.BaseTest;          // Chrome-u açır və bağlayır
import academy.pages.CatalogPage; // mağaza səhifəsinin xəritəsi

/**
 * ÇƏTİN TESTLƏR. Əvvəl EasyTest-i öyrən, sonra bura gəl.
 *
 * Burada yeni nə var?
 *   - Düymələr CatalogPage faylındadır. Biz yalnız deyirik: "sırala", "filtr qoy".
 *   - Robot bir neçə səhifəni vərəqləyir.
 *   - Robot iki vərəqdə işləyir.
 *
 * Nə haradan gəlir?
 *   driver, wait, baseUrl, testId  -> BaseTest faylından
 *   catalog.nəsə(...)              -> CatalogPage faylından
 */
@Tag("hard") // etiket: "çətin". İşə salmaq: ./mvnw test -Dgroups=hard
class HardTest extends BaseTest {

    /** Mağaza səhifəsinin xəritəsi. Hər testdən əvvəl təzəsi yaranır. */
    private CatalogPage catalog;

    /**
     * Xəritəni hazırlayır. JUnit özü hər testdən əvvəl çağırır.
     * Sıra belədir: əvvəl BaseTest Chrome-u açır, sonra bu metod işləyir.
     */
    @BeforeEach
    void createPage() {
        catalog = new CatalogPage(driver); // robotu xəritəyə veririk
    }

    /**
     * TAPŞIRIQ 1: Mallar ucuzdan bahaya düzülür?
     * Niyə bütün səhifələr? Çünki sayt bəzən yalnız birinci səhifəni düzgün düzür.
     */
    @Test
    @DisplayName("Qiymətə görə sıra bütün səhifələrdə düzgündür")
    void sortByPriceOnAllPages() {
        catalog.open(baseUrl);
        catalog.sortBy("price"); // price = ucuzdan bahaya

        // Birinci səhifənin qiymətlərini səbətə yığırıq
        List<Double> allPrices = new ArrayList<>(catalog.prices());
        while (catalog.goToNextPage()) { // while = növbəti səhifə olduqca təkrar et
            allPrices.addAll(catalog.prices()); // o səhifənin qiymətlərini də əlavə et
        }

        // Sayt "34 mal var" deyir. Biz də 34 qiymət yığmışıq?
        assertEquals(catalog.total(), allPrices.size()); // size = neçə dənədir

        // Qiymətlərin surətini çıxarırıq və onu ÖZÜMÜZ düzürük.
        List<Double> sortedPrices = new ArrayList<>(allPrices);
        Collections.sort(sortedPrices);
        // Bizim sıra ilə saytın sırası eynidirsə, sayt düz işləyir.
        assertEquals(sortedPrices, allPrices);
    }

    /**
     * TAPŞIRIQ 2: İki filtr birlikdə işləyir?
     * Niyə? Tək-tək işləyə bilərlər, amma birlikdə bir-birinə mane ola bilərlər.
     */
    @Test
    @DisplayName("Filtrlər birlikdə işləyir və silinir")
    void filtersWorkTogetherAndReset() {
        catalog.open(baseUrl);
        int totalInShop = catalog.total(); // mağazada cəmi neçə mal var (int = tam rəqəm)

        // Addım 1: yalnız kitablar qalsın
        catalog.chooseCategory("Books");
        int totalBooks = catalog.total();
        assertTrue(totalBooks > 0 && totalBooks < totalInShop); // kitab var VƏ hamısından azdır

        // Addım 2: qiyməti 20 ilə 40 arasında olan kitablar qalsın
        catalog.setPrice(20, 40);
        List<Double> prices = catalog.prices();
        // Vergüldən sonrakı yazı yalnız test uğursuz olanda görünür: səbəbi izah edir
        assertFalse(prices.isEmpty(), "Bu qiymətə heç bir mal yoxdur, yoxlamağa heç nə yoxdur");
        for (double price : prices) { // hər qiymətə bir-bir baxırıq
            assertTrue(price >= 20 && price <= 40, "Artıq qiymət: " + price);
        }
        assertTrue(catalog.total() < totalBooks); // mallar azaldı?

        // Addım 3: qiymət filtrini silirik. Yenə bütün kitablar görünməlidir.
        catalog.resetFilters();
        assertEquals(totalBooks, catalog.total());
    }

    /**
     * TAPŞIRIQ 3: Malın qiyməti hər yerdə eynidir?
     * Niyə? Siyahıda 10 manat, içəridə 20 manat yazılsa, alıcı aldanar.
     */
    @Test
    @DisplayName("Yeni vərəqdə mal siyahıdakı ilə eynidir")
    void productInNewTabMatchesCatalog() {
        catalog.open(baseUrl);

        // Birinci malı yadda saxlayırıq. get(0) = birinci, çünki saymaq 0-dan başlayır.
        String expectedName = catalog.names().get(0);
        double expectedPrice = catalog.prices().get(0);
        String link = catalog.firstProductLink();

        // Hər Chrome vərəqinin öz nömrəsi var. Geri qayıtmaq üçün onu yadda saxlayırıq.
        String catalogTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB); // yeni vərəq aç və ora keç
        driver.get(link); // orada malı aç

        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("product-title")));
        String priceText = driver.findElement(testId("product-detail-price")).getText();
        assertEquals(expectedName, title.getText()); // ad eynidir?
        assertEquals(expectedPrice, CatalogPage.toNumber(priceText)); // qiymət eynidir?

        // close = bir vərəqi bağla. (quit = bütün Chrome-u bağla)
        driver.close();
        driver.switchTo().window(catalogTab); // birinci vərəqə qayıt
        assertEquals(expectedName, catalog.names().get(0)); // mağaza yerindədir?
    }

    /**
     * TAPŞIRIQ 4: Qonaq səbəti aça bilər?
     * Niyə? Səbət şəxsidir. Sayta daxil olmayan adam onu görməməlidir.
     */
    @Test
    @DisplayName("Qonaq səbəti aça bilmir, giriş səhifəsinə düşür")
    void guestCannotOpenCart() {
        // Daxil olmadan birbaşa səbətə getməyə çalışırıq
        driver.get(baseUrl + "/cart");

        // Sayt bizi özü giriş səhifəsinə (/login) aparmalıdır
        wait.until(ExpectedConditions.urlContains("/login"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(testId("login-submit")));

        // next=/cart = saytın özünə qeydi: "daxil olandan sonra səbətə qaytar"
        assertTrue(driver.getCurrentUrl().contains("next=/cart"));
        assertTrue(driver.findElements(testId("cart-line")).isEmpty()); // səbətdəki mallar görünmür
    }
}
