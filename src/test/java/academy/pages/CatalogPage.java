package academy.pages;

import java.time.Duration;
import java.util.ArrayList; // siyahı (içinə çox şey yığmaq olur)
import java.util.List;

import org.openqa.selenium.By;                 // elementin ünvanı
import org.openqa.selenium.JavascriptExecutor; // səhifəni sürüşdürmək üçün
import org.openqa.selenium.WebDriver;          // robot
import org.openqa.selenium.WebElement;         // səhifədə bir şey: düymə, xana, yazı
import org.openqa.selenium.support.ui.ExpectedConditions; // "nəyi gözləyirik?"
import org.openqa.selenium.support.ui.Select;             // açılan siyahı ilə işləmək üçün
import org.openqa.selenium.support.ui.WebDriverWait;      // səbirli saat

import academy.BaseTest; // testId metodu oradadır

/**
 * CATALOGPAGE = MAĞAZA SƏHİFƏSİNİN XƏRİTƏSİ.
 *
 * Bu nədir?       Burada yazılıb: hansı düymə haradadır və ona NECƏ basmaq lazımdır.
 * Niyə lazımdır?  Test qısa və aydın olsun. Testdə sadəcə yazırıq: catalog.sortBy("price")
 *                 Saytda düymə dəyişsə, yalnız BU faylı düzəldirik.
 * Kim istifadə edir?  HardTest. CartTest isə yalnız toNumber metodunu götürür.
 *
 * Bu üsulun adı "Page Object"dir: bir səhifə = bir fayl.
 */
public class CatalogPage {

    // ===== 1. ÜNVANLAR: nə haradadır? =====
    // Dırnaq içindəki adlar saytdan götürülüb (data-testid).
    private static final By CATEGORY = BaseTest.testId("category-select");   // kateqoriya siyahısı
    private static final By SORT = BaseTest.testId("sort-select");           // sıralama siyahısı
    private static final By MIN_PRICE = BaseTest.testId("min-price");        // xana: ən az qiymət
    private static final By MAX_PRICE = BaseTest.testId("max-price");        // xana: ən çox qiymət
    private static final By PRICE_BUTTON = BaseTest.testId("price-apply");   // qiymət üçün ✓ düyməsi
    private static final By RESET_BUTTON = BaseTest.testId("filters-reset"); // filtri silən düymə
    private static final By COUNTER = BaseTest.testId("results-count");      // yazı: "Найдено: 34"
    private static final By CARD = BaseTest.testId("product-card");          // malın kartı
    private static final By NAME = BaseTest.testId("product-name");          // malın adı
    private static final By PRICE = BaseTest.testId("product-price");        // malın qiyməti
    private static final By NEXT_PAGE = BaseTest.testId("page-next");        // "növbəti səhifə" düyməsi

    private final WebDriver driver;   // robot
    private final WebDriverWait wait; // səbirli saat

    /**
     * Xəritəni hazırlayır. Testdə "new CatalogPage(driver)" yazanda işləyir.
     * Robotu testdən alırıq ki, EYNİ Chrome pəncərəsində işləyək.
     */
    public CatalogPage(WebDriver driver) {
        this.driver = driver; // testin verdiyi robotu yadda saxlayırıq
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ===== 2. HƏRƏKƏTLƏR: robot nə edə bilər? =====

    /** Mağazanı açır və mallar gələnə qədər gözləyir. */
    public void open(String url) {
        driver.get(url); // səhifəni aç
        wait.until(ExpectedConditions.visibilityOfElementLocated(COUNTER)); // yazı görünsün
    }

    /** Kateqoriya seçir. Məsələn: "Books" (kitablar). */
    public void chooseCategory(String name) {
        // Kateqoriyalar bir az gec gəlir. Bizə lazım olan görünənə qədər gözləyirik.
        wait.until(ExpectedConditions.textToBePresentInElementLocated(CATEGORY, name));
        WebElement oldCounter = driver.findElement(COUNTER); // köhnə yazını yadda saxla
        new Select(driver.findElement(CATEGORY)).selectByVisibleText(name); // siyahıdan seç
        waitForNewList(oldCounter); // yeni mallar gəlsin
    }

    /**
     * Malları sıraya düzür.
     * Nə yazmaq olar: price (ucuzdan bahaya), -price (bahadan ucuza), name (ada görə), rating.
     * Bu sözlər saytın kodundan götürülüb: <option value="price">
     */
    public void sortBy(String value) {
        WebElement oldCounter = driver.findElement(COUNTER);
        new Select(driver.findElement(SORT)).selectByValue(value);
        waitForNewList(oldCounter);
    }

    /** İki xanaya qiymət yazır və ✓ düyməsinə basır. */
    public void setPrice(int min, int max) {
        WebElement oldCounter = driver.findElement(COUNTER);
        // sendKeys = klaviaturada yaz. O, yalnız yazı qəbul edir, ona görə rəqəmi yazıya çeviririk.
        driver.findElement(MIN_PRICE).sendKeys(String.valueOf(min));
        driver.findElement(MAX_PRICE).sendKeys(String.valueOf(max));
        driver.findElement(PRICE_BUTTON).click(); // click = düyməyə bas
        waitForNewList(oldCounter);
    }

    /** Qiymət filtrini silir. Kateqoriya isə yerində qalır. */
    public void resetFilters() {
        WebElement oldCounter = driver.findElement(COUNTER);
        driver.findElement(RESET_BUTTON).click();
        waitForNewList(oldCounter);
    }

    /**
     * Növbəti səhifəyə keçir, kitabın vərəqini çevirmək kimi.
     * Cavab true = keçdim. Cavab false = bu, son səhifədir.
     */
    public boolean goToNextPage() {
        // findElements (sonunda "s" var) = hamısını tap. Heç nə yoxdursa, xəta vermir.
        List<WebElement> buttons = driver.findElements(NEXT_PAGE);
        // Düymə yoxdur VƏ YA basılmır? Deməli, son səhifədəyik. (|| = "və ya", ! = "deyil")
        if (buttons.isEmpty() || !buttons.get(0).isEnabled()) {
            return false;
        }
        WebElement button = buttons.get(0); // proqramda saymaq 0-dan başlayır: 0 = birinci
        WebElement oldCounter = driver.findElement(COUNTER);
        // Düymə səhifənin aşağısındadır. Əvvəl ora sürüşürük, sonra basırıq.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'})", button);
        button.click();
        waitForNewList(oldCounter);
        return true;
    }

    // ===== 3. OXUMAQ: ekranda nə yazılıb? =====

    /** Bu səhifədəki bütün malların adlarını yığır. */
    public List<String> names() {
        List<String> result = new ArrayList<>(); // boş səbət
        for (WebElement element : driver.findElements(NAME)) { // hər ad üçün bir-bir
            result.add(element.getText()); // yazını oxu və səbətə at
        }
        return result; // dolu səbəti geri ver
    }

    /** Bu səhifədəki bütün qiymətləri yığır. */
    public List<Double> prices() {
        List<Double> result = new ArrayList<>(); // Double = nöqtəli rəqəm, məsələn 13.9
        for (WebElement element : driver.findElements(PRICE)) {
            result.add(toNumber(element.getText())); // "13.90 AZN" yazısını 13.9 edirik
        }
        return result;
    }

    /** "Найдено: 34" yazısından yalnız 34 rəqəmini götürür. */
    public int total() {
        String text = driver.findElement(COUNTER).getText();
        return Integer.parseInt(text.replaceAll("[^0-9]", "")); // rəqəmdən başqa hər şeyi sil
    }

    /** Birinci malın linkini verir. href = "bu kart hara aparır?" */
    public String firstProductLink() {
        return driver.findElement(CARD).getAttribute("href");
    }

    // ===== 4. KÖMƏKÇİLƏR =====

    /**
     * "279.00 AZN" yazısını 279.0 rəqəminə çevirir.
     * Niyə? Kompüter yazıları qiymət kimi müqayisə edə bilmir, rəqəmləri isə edə bilir.
     */
    public static double toNumber(String text) {
        return Double.parseDouble(text.replaceAll("[^0-9.]", "")); // yalnız rəqəm və nöqtə qalsın
    }

    /**
     * Köhnə malların getməsini və yenilərinin gəlməsini gözləyir.
     *
     * Niyə? Robot çox tezdir! Düyməyə basan kimi baxsa, hələ KÖHNƏ malları görə bilər.
     * Ona görə iki şeyi gözləyirik:
     *   1) stalenessOf    - köhnə yazı yox oldu
     *   2) visibilityOf.. - yeni yazı göründü
     */
    private void waitForNewList(WebElement oldCounter) {
        wait.until(ExpectedConditions.stalenessOf(oldCounter));
        wait.until(ExpectedConditions.visibilityOfElementLocated(COUNTER));
    }
}
