package academy.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import academy.BaseTest;

class LoginPageTest extends BaseTest {
    @Test
    void loginPageTest() {
        driver.get(baseUrl);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        wait.until(ExpectedConditions.elementToBeClickable(
                testId("login-link"))).click();

        WebElement login = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("email")));

        assertTrue(login.isDisplayed());
        login.sendKeys("test@gmail.com");
        assertEquals("test@gmail.com", login.getAttribute("value"));

        WebElement password = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("password")));

        assertTrue(password.isDisplayed());
        password.sendKeys("Test12345");
        assertEquals("Test12345", password.getAttribute("value"));
        assertEquals("password", password.getAttribute("type"));
        }

 

    @Test
    void loginBrokenLocatorTest() {
        driver.get(baseUrl);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        wait.until(ExpectedConditions.elementToBeClickable(
                testId("login-link"))).click();

        WebElement login = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("email123")));

        assertTrue(login.isDisplayed());
        login.sendKeys("test@gmail.com");
        assertEquals("test@gmail.com", login.getAttribute("value"));

        WebElement password = wait.until(
                ExpectedConditions.visibilityOfElementLocated(testId("password")));

        assertTrue(password.isDisplayed());
        password.sendKeys("Test12345");
        assertEquals("Test12345", password.getAttribute("value"));
        assertEquals("password", password.getAttribute("type"));
    }


}
