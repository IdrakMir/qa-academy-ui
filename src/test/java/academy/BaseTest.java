package academy;

// import = "bu aləti mənə gətir". Alətlər hazırdır, biz onları yazmamışıq.
import java.time.Duration; // vaxt: məsələn, 10 saniyə

import org.junit.jupiter.api.AfterEach;   // "hər testdən SONRA et"
import org.junit.jupiter.api.BeforeEach;  // "hər testdən ƏVVƏL et"
import org.openqa.selenium.By;            // elementin ünvanı
import org.openqa.selenium.WebDriver;     // robot (brauzeri idarə edir)
import org.openqa.selenium.chrome.ChromeDriver;  // Chrome üçün robot
import org.openqa.selenium.chrome.ChromeOptions; // Chrome-un ayarları
import org.openqa.selenium.support.ui.WebDriverWait; // gözləmək üçün saat

/**
 * BASETEST = BÜTÜN TESTLƏRİN ANASI.
 *
 * Bu nədir?       Hər testdən əvvəl Chrome-u açır, sonra bağlayır.
 * Niyə lazımdır?  Hər testdə "Chrome-u aç, Chrome-u bağla" yazmayaq deyə.
 *
 * Testlər bunu necə alır?
 *   Testdə "extends BaseTest" yazılıb. Bu o deməkdir: "BaseTest-də nə varsa, məndə də var".
 *   Ona görə testdə driver, wait, baseUrl və testId görsən, bil ki, onlar BURADAN gəlir.
 *
 * Hər test belə işləyir:
 *   1. openBrowser()   - Chrome açılır
 *   2. testin özü      - robot tapşırığı edir
 *   3. closeBrowser()  - Chrome bağlanır
 */
public abstract class BaseTest { // abstract = özü test deyil, yalnız başqalarına kömək edir

    // "protected" = bu əşyaları testlər də görə bilər.

    /** Robotumuz. Səhifəni açır, düyməni tapır, basır. */
    protected WebDriver driver;

    /** Səbirli saat. Lazım olan şeyi gözləyir, amma 10 saniyədən çox yox. */
    protected WebDriverWait wait;

    /** Saytın ünvanı. Config faylından gəlir. */
    protected final String baseUrl = Config.baseUrl();

    /**
     * Chrome-u açır.
     * Bunu biz çağırmırıq. @BeforeEach yazılıb deyə JUnit özü hər testdən əvvəl çağırır.
     */
    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions(); // Chrome üçün ayarlar vərəqi
        options.addArguments("--window-size=1400,1000"); // pəncərə nə boyda olsun

        // Əmrdə -Dheadless=true yazılıbsa, Chrome gizli işləyir: pəncərəni görmürük.
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }

        driver = new ChromeDriver(options); // Chrome məhz bu sətirdə açılır
        wait = new WebDriverWait(driver, Duration.ofSeconds(10)); // saatı 10 saniyəyə qururuq
    }

    /**
     * Chrome-u bağlayır.
     * @AfterEach yazılıb deyə JUnit özü hər testdən sonra çağırır, test uğursuz olsa belə.
     * Niyə? Yoxsa ekranda çoxlu açıq Chrome qalar.
     */
    @AfterEach
    void closeBrowser() {
        if (driver != null) { // Chrome açılıbsa, bağla. Açılmayıbsa, bağlamağa heç nə yoxdur
            driver.quit();
        }
    }

    /**
     * Saytdakı düymənin və ya xananın ünvanını düzəldir.
     *
     * Adı haradan götürürük?
     *   1. Saytda düyməyə siçanın SAĞ düyməsi ilə bas.
     *   2. "Просмотреть код" / "Inspect" seç.
     *   3. data-testid sözünü tap. Məsələn: data-testid="search-input"
     *   4. Testdə belə yaz: testId("search-input")
     *
     * data-testid = düymənin üstündəki ad kağızı. Robot düyməni bu ada görə tapır.
     */
    public static By testId(String name) {
        return By.cssSelector("[data-testid='" + name + "']");
    }
}
