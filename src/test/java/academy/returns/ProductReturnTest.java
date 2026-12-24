package academy.returns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import academy.BaseTest;
import academy.Config;

class ProductReturnTest extends BaseTest {

    // Şərt: yalnız Webcam HD 1080p olan, son 14 gündə çatdırılmış test sifarişi.
    // Bir neçə çatdırılmış sifariş varsa, -DorderId=... ilə nömrəni seç.
    @Test
    @DisplayName("TC-RETURN-001 — Webcam HD 1080p üçün qaytarma müraciəti yarat")
    void requestProductReturn() {
        driver.get(baseUrl + "/login?next=/orders");
        if (!Config.email().isBlank() && !Config.password().isBlank()) {
            visible("email").sendKeys(Config.email());
            visible("password").sendKeys(Config.password());
            wait.until(elementToBeClickable(testId("login-submit"))).click();
        } else {
            System.out.println("2 dəqiqə ərzində Chrome-da tədris hesabına daxil ol.");
            new WebDriverWait(driver, Duration.ofMinutes(2))
                    .until(visibilityOfElementLocated(testId("user-menu")));
        }

        // 1. Sifarişlərim siyahısından yalnız DELIVERED sifarişini seç.
        visible("order-row");
        String id = System.getProperty("orderId", "").trim();
        List<WebElement> orders = driver.findElements(testId("order-row")).stream()
                .filter(row -> row.findElement(testId("order-status")).getText().equals("DELIVERED"))
                .filter(row -> id.isEmpty() || row.getDomAttribute("href").equals("/orders/" + id))
                .toList();
        assumeTrue(!orders.isEmpty(), "Uyğun DELIVERED sifarişi yoxdur");
        assumeTrue(orders.size() == 1, "Bir neçə sifariş var. -DorderId ilə birini seç");
        orders.get(0).click();

        // 2. Qaytarma bütün sifarişə aiddir. Başqa məhsul varsa, davam etmə.
        String title = visible("order-title").getText();
        assertEquals("DELIVERED", visible("order-status").getText());
        WebElement item = visible("order-item");
        assumeTrue(driver.findElements(testId("order-item")).size() == 1
                && item.getText().contains("Webcam HD 1080p"), "Yalnız Webcam HD 1080p olmalıdır");

        // 3. Səbəb sahəsi bağlıdırsa, qaytarma düyməsi ilə aç.
        By reason = By.cssSelector("textarea[data-testid*='reason'], form[data-testid*='return'] textarea, input[data-testid*='reason'], form [name='reason'], [role='dialog'] textarea");
        By returnButton = By.xpath("//main//button[contains(@data-testid,'return') "
                + "or contains(.,'Qaytar') or contains(.,'qaytar') or contains(.,'Вернуть') or contains(.,'Возврат') "
                + "or contains(.,'возврат') or contains(.,'Return') or contains(.,'return')]");
        if (driver.findElements(reason).stream().noneMatch(WebElement::isDisplayed)) {
            wait.withMessage("Qaytarma düyməsi tapılmadı. 14 günlük müddəti yoxla.")
                    .until(elementToBeClickable(returnButton)).click();
        }
        WebElement field = wait.withMessage("Qaytarma səbəbi sahəsi tapılmadı")
                .until(elementToBeClickable(reason));
        field.click();
        field.clear();
        field.sendKeys("Kameranın görüntüsü gözlədiyim keyfiyyətdə deyil.");

        // 4. Yalnız səbəb sahəsinin aid olduğu formanı təsdiqlə.
        By submit = By.xpath("./ancestor::form[1]//button[@type='submit' or not(@type)]");
        List<WebElement> buttons = field.findElements(submit).stream().filter(WebElement::isDisplayed).toList();
        assertEquals(1, buttons.size(), "Qaytarma formasında tək təsdiq düyməsi gözlənilir");
        wait.until(elementToBeClickable(buttons.get(0))).click();

        // Expected Result: eyni sifarişdə müraciət qəbul olunur və yeniləmədən sonra da qalır.
        wait.withMessage("Qaytarma müraciəti qəbul edilmədi")
                .until(textToBe(testId("order-status"), "RETURN_REQUESTED"));
        driver.navigate().refresh();
        assertEquals(title, visible("order-title").getText());
        assertEquals("RETURN_REQUESTED", visible("order-status").getText());
        assertTrue(visible("order-item").getText().contains("Webcam HD 1080p"));
    }

    private WebElement visible(String id) {
        return wait.until(visibilityOfElementLocated(testId(id)));
    }
}
