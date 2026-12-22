"""САМЫЙ СЛОЖНЫЙ ТЕСТ: полный сценарий покупателя (вход -> товар -> корзина).

Ему нужен учебный аккаунт: зарегистрируйтесь на сайте и впишите почту и пароль
в файл .env (как это сделать, написано в README). Без аккаунта тест пропускается.
ВНИМАНИЕ: тест очищает корзину этого аккаунта.

Пароль НИКОГДА не пишут прямо в коде: код попадает на GitHub, и его увидят все.
"""

import os

import pytest
from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

from pages.catalog_page import price_to_number

pytestmark = [pytest.mark.hard, pytest.mark.login]

PRODUCT_ID = 32  # Webcam HD 1080p. Если товар закончится, возьмите id другого


def by_testid(name):
    """Короткая запись локатора, чтобы не повторять CSS в каждой строке."""
    return By.CSS_SELECTOR, f"[data-testid='{name}']"


def test_add_change_and_remove_product(driver, base_url):
    """Добавляем товар, меняем количество, сверяем сумму и удаляем товар."""
    email = os.getenv("SHOP_EMAIL")
    password = os.getenv("SHOP_PASSWORD")
    if not email or not password:
        pytest.skip("Впишите SHOP_EMAIL и SHOP_PASSWORD в файл .env (см. README)")

    wait = WebDriverWait(driver, 10)
    line = f"[data-testid='cart-line'][data-product-id='{PRODUCT_ID}']"

    # 1. Входим. После входа сайт сам откроет корзину (next=/cart)
    driver.get(f"{base_url}/login?next=/cart")
    wait.until(EC.visibility_of_element_located(by_testid("email"))).send_keys(email)
    driver.find_element(*by_testid("password")).send_keys(password)
    driver.find_element(*by_testid("login-submit")).click()

    # 2. Готовим чистые данные: удаляем всё, что осталось в корзине с прошлого раза
    wait.until(EC.any_of(
        EC.visibility_of_element_located(by_testid("cart-empty")),
        EC.visibility_of_element_located(by_testid("cart-line")),
    ))
    while lines := driver.find_elements(*by_testid("cart-line")):
        lines[0].find_element(*by_testid("line-remove")).click()
        wait.until(EC.staleness_of(lines[0]))

    # 3. Открываем товар и добавляем одну штуку
    driver.get(f"{base_url}/products/{PRODUCT_ID}")
    add_button = wait.until(EC.element_to_be_clickable(by_testid("add-to-cart")))
    price = price_to_number(driver.find_element(*by_testid("product-detail-price")).text)
    add_button.click()
    # Счётчик в шапке показал 1, значит сервер принял товар
    wait.until(EC.text_to_be_present_in_element(by_testid("cart-count"), "1"))

    # 4. В корзине увеличиваем количество до 2
    driver.get(f"{base_url}/cart")
    quantity = (By.CSS_SELECTOR, f"{line} [data-testid='line-qty']")
    wait.until(EC.text_to_be_present_in_element(quantity, "1"))
    driver.find_element(By.CSS_SELECTOR, f"{line} [data-testid='line-increase']").click()
    wait.until(EC.text_to_be_present_in_element(quantity, "2"))

    # 5. Сумма = цена * 2. approx нужен, потому что дробные числа хранятся неточно
    line_total = driver.find_element(By.CSS_SELECTOR, f"{line} [data-testid='line-total']").text
    assert price_to_number(line_total) == pytest.approx(price * 2)

    # 6. Удаляем товар и проверяем, что он исчез
    driver.find_element(By.CSS_SELECTOR, f"{line} [data-testid='line-remove']").click()
    empty_message = wait.until(EC.visibility_of_element_located(by_testid("cart-empty")))
    assert empty_message.is_displayed()
