package academy.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.openqa.selenium.support.ui.ExpectedConditions.*;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import academy.BaseTest;
import academy.Config;
import academy.pages.CatalogPage;

class OrderPageTest extends BaseTest {

    @Test
    @DisplayName("TC-ORDER-001 — İki Webcam HD 1080p sifariş et")
    void orderPageTest() throws InterruptedException {
        // 1. Tədris hesabına daxil ol. Səbət əvvəlcədən boş olmalıdır.
        driver.get(baseUrl + "/login?next=/cart");
        if (!Config.email().isBlank() && !Config.password().isBlank()) {
            visible("email").sendKeys(Config.email());
            visible("password").sendKeys(Config.password());
            click("login-submit");
        } else {
            System.out.println("Açılan Chrome pəncərəsində 2 dəqiqə ərzində test hesabına daxil ol.");
            new WebDriverWait(driver, Duration.ofMinutes(2))
                    .until(visibilityOfElementLocated(testId("user-menu")));
        }
        wait.until(or(visibilityOfElementLocated(testId("cart-empty")),
                      visibilityOfElementLocated(testId("cart-line"))));
        assertTrue(driver.findElements(testId("cart-line")).isEmpty(), "Test üçün boş səbət lazımdır");

        // 2. Kataloqda məhz Webcam HD 1080p kartına kliklə.
        click("logo");
        By webcam = By.cssSelector("[data-testid='product-card'][data-product-id='32'] img[alt='Webcam HD 1080p']");
        wait.until(elementToBeClickable(webcam)).click();
        assertEquals("Webcam HD 1080p", visible("product-title").getText());
        Thread.sleep(5000);

        // 3. Səbətə əlavə et, səbəti aç və sayı 2 et.
        click("add-to-cart");
        wait.until(textToBe(testId("cart-count"), "1"));
        click("cart-link");
        assertTrue(visible("cart-line").getText().contains("Webcam HD 1080p"));
        assertEquals(1, driver.findElements(testId("cart-line")).size());
        click("line-increase");
        wait.until(textToBe(testId("line-qty"), "2"));
        wait.until(textToBe(testId("cart-total"), "27.80 AZN"));
        assertEquals("27.80 AZN", visible("line-total").getText());
        click("go-checkout");

        // 4. Təsadüfi sınaq məlumatlarını daxil et.
        ThreadLocalRandom random = ThreadLocalRandom.current();
        String phone = "+99450" + random.nextInt(1000000, 10000000);
        String address = "Bakı, Test küçəsi " + random.nextInt(1, 101);
        fill("phone", phone);
        fill("address", address);
        assertEquals("27.80 AZN", visible("cart-total").getText());
        click("place-order");

        // Expected Result: sifariş nömrəsi, düzgün məhsul, 27.80 AZN və boş səbət.
        assertTrue(visible("order-title").getText().matches(".*#[0-9]+.*"));
        assertTrue(visible("order-item").getText().contains("Webcam HD 1080p"));
        assertEquals(27.80, CatalogPage.toNumber(visible("order-total").getText()), 0.001);
        wait.until(textToBe(testId("cart-count"), "0"));
        click("cart-link");
        assertTrue(visible("cart-empty").isDisplayed());
    }

    private WebElement visible(String id) {
        return wait.until(visibilityOfElementLocated(testId(id)));
    }

    private void click(String id) {
        wait.until(elementToBeClickable(testId(id))).click();
    }

    private void fill(String id, String value) {
        WebElement field = visible(id);
        field.click();
        field.clear();
        field.sendKeys(value);
    }
}
