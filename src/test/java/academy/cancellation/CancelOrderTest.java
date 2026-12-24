package academy.cancellation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import academy.BaseTest;
import academy.Config;

class CancelOrderTest extends BaseTest {

    @Test
    @DisplayName("TC-CANCEL-001 — NEW statuslu sifarişi ləğv et")
    void cancelOrderTest() throws InterruptedException {
        // Hazırlıq: yalnız tədris hesabına daxil ol.
        driver.get(baseUrl + "/login");
        if (!Config.email().isBlank() && !Config.password().isBlank()) {
            wait.until(visibilityOfElementLocated(testId("email"))).sendKeys(Config.email());
            driver.findElement(testId("password")).sendKeys(Config.password());
            driver.findElement(testId("login-submit")).click();
        } else {
            System.out.println("Açılan Chrome pəncərəsində 2 dəqiqə ərzində test hesabına daxil ol.");
            new WebDriverWait(driver, Duration.ofMinutes(2))
                    .until(visibilityOfElementLocated(testId("user-menu")));
        }

        // 1. İstifadəçi menyusunu aç.
        wait.until(elementToBeClickable(testId("user-menu"))).click();

        // 2. 5 saniyə gözlə.
        Thread.sleep(5000);

        // 3. Sifarişlərim bölməsinə kliklə.
        wait.until(elementToBeClickable(testId("menu-orders"))).click();

        // 4. 5 saniyə gözlə.
        Thread.sleep(5000);

        // 5. NEW statuslu sifarişə kliklə. Bir neçə varsa, -DorderId ilə seç.
        wait.until(visibilityOfElementLocated(testId("order-row")));
        String orderId = System.getProperty("orderId", "").trim();
        List<WebElement> orders = driver.findElements(testId("order-row")).stream()
                .filter(row -> row.findElement(testId("order-status")).getText().equals("NEW"))
                .filter(row -> orderId.isEmpty() || ("/orders/" + orderId).equals(row.getDomAttribute("href")))
                .toList();
        assertEquals(1, orders.size(), "Bir NEW sifarişi lazımdır. Bir neçə varsa, -DorderId ilə seç.");
        WebElement order = orders.get(0);
        String orderUrl = order.getDomProperty("href");
        order.click();

        // 6. Seçilmiş sifarişi ləğv et.
        wait.until(urlToBe(orderUrl));
        wait.until(visibilityOfElementLocated(testId("order-title")));
        assertEquals("NEW", driver.findElement(testId("order-status")).getText());
        wait.until(elementToBeClickable(testId("cancel-order"))).click();

        // 7. Expected Result: eyni sifarişin statusu CANCELLED olur,
        // ləğv düyməsi artıq görünmür və yeniləmədən sonra status dəyişmir.
        wait.until(textToBe(testId("order-status"), "CANCELLED"));
        assertTrue(wait.until(invisibilityOfElementLocated(testId("cancel-order"))),
                "Ləğv düyməsi artıq görünməməlidir");

        driver.navigate().refresh();
        WebElement status = wait.until(visibilityOfElementLocated(testId("order-status")));
        assertEquals(orderUrl, driver.getCurrentUrl());
        assertEquals("CANCELLED", status.getText());
    }
}
