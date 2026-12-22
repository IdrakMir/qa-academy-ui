"""СЛОЖНЫЕ ТЕСТЫ. Переходите к ним, когда разобрались с test_1_easy.py.

Что нового:
    - Page Object: клики и локаторы вынесены в pages/catalog_page.py
    - проверка данных сразу на нескольких страницах каталога
    - работа с двумя вкладками браузера
    - несколько действий в одном сценарии
"""

import pytest
from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import WebDriverWait

from pages.catalog_page import CatalogPage, price_to_number

pytestmark = pytest.mark.hard


def test_sort_by_price_on_all_pages(driver, base_url):
    """Сортировка "Цена ↑" верна на ВСЕХ страницах каталога, а не только на первой.

    Почему это важно: частая ошибка сайтов - сортировать только видимую страницу.
    """
    catalog = CatalogPage(driver, base_url)
    catalog.open()
    catalog.sort_by("price")

    # Проходим все страницы и складываем цены в один список
    all_prices = catalog.prices()
    while catalog.go_to_next_page():
        all_prices += catalog.prices()

    # Собрали столько товаров, сколько обещает счётчик "Найдено"
    assert len(all_prices) == catalog.total()
    # Список совпадает с самим собой после сортировки, значит порядок правильный
    assert all_prices == sorted(all_prices)


def test_filters_work_together_and_reset(driver, base_url):
    """Категория и цена работают вместе, а сброс убирает фильтр цены."""
    catalog = CatalogPage(driver, base_url)
    catalog.open()
    total_in_shop = catalog.total()

    # Шаг 1: только книги
    catalog.choose_category("Books")
    total_books = catalog.total()
    assert 0 < total_books < total_in_shop

    # Шаг 2: книги по цене от 20 до 40
    catalog.set_price(20, 40)
    prices = catalog.prices()
    assert len(prices) > 0, "Под фильтр не попал ни один товар, проверять нечего"
    assert all(20 <= price <= 40 for price in prices), f"Есть лишние цены: {prices}"
    assert catalog.total() < total_books

    # Шаг 3: сброс. Кнопка очищает цену, но оставляет категорию
    catalog.reset_filters()
    assert catalog.total() == total_books


def test_product_in_new_tab_matches_catalog(driver, base_url):
    """Название и цена в каталоге и на странице товара совпадают (две вкладки)."""
    catalog = CatalogPage(driver, base_url)
    catalog.open()

    # Запоминаем данные первого товара в каталоге
    expected_name = catalog.names()[0]
    expected_price = catalog.prices()[0]
    link = driver.find_element(*CatalogPage.CARD).get_attribute("href")

    # Открываем товар в новой вкладке. Selenium сам переключается на неё
    catalog_tab = driver.current_window_handle
    driver.switch_to.new_window("tab")
    driver.get(link)

    wait = WebDriverWait(driver, 10)
    title = wait.until(
        EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='product-title']"))
    )
    price = driver.find_element(By.CSS_SELECTOR, "[data-testid='product-detail-price']")
    assert title.text == expected_name
    assert price_to_number(price.text) == expected_price

    # Закрываем вкладку и возвращаемся: каталог должен остаться на месте
    driver.close()
    driver.switch_to.window(catalog_tab)
    assert catalog.names()[0] == expected_name


def test_guest_cannot_open_cart(driver, base_url):
    """Гость не видит корзину: сайт отправляет его на страницу входа.

    В адресе остаётся next=/cart, чтобы после входа вернуть человека в корзину.
    """
    driver.get(f"{base_url}/cart")
    wait = WebDriverWait(driver, 10)

    wait.until(EC.url_contains("/login"))
    wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='login-submit']")))

    assert "next=/cart" in driver.current_url
    assert driver.find_elements(By.CSS_SELECTOR, "[data-testid='cart-line']") == []
