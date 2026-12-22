"""ЛЁГКИЕ ТЕСТЫ. Начните с этого файла.

Каждый тест состоит из трёх шагов:
    1. ПОДГОТОВКА - открыть нужную страницу
    2. ДЕЙСТВИЕ   - что-то нажать или ввести
    3. ПРОВЕРКА   - assert сравнивает то, что получилось, с тем, что ожидали

Как мы ищем элементы: у элементов сайта есть атрибут data-testid, например
    <input data-testid="search-input">
Он сделан специально для тестов и не меняется вместе с дизайном или языком.
"""

import pytest
from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import Select, WebDriverWait

# Все тесты в этом файле получают метку easy: pytest -m easy
pytestmark = pytest.mark.easy


def test_main_page_opens(driver, base_url):
    """Главная страница открывается, на ней видны логотип и товары."""
    # 1. Подготовка: открываем сайт
    driver.get(base_url)

    # 2. Действие: ждём (не дольше 10 секунд), пока появятся товары.
    #    Они приходят с сервера не сразу, поэтому без ожидания тест упал бы.
    wait = WebDriverWait(driver, 10)
    wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='product-card']")))

    # 3. Проверка
    logo = driver.find_element(By.CSS_SELECTOR, "[data-testid='logo']")
    assert driver.title == "QA Practice Shop"
    assert logo.is_displayed()


def test_search_finds_product(driver, base_url):
    """Поиск по слову Webcam показывает только веб-камеры."""
    driver.get(base_url)
    wait = WebDriverWait(driver, 10)
    old_counter = wait.until(
        EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='results-count']"))
    )

    # Вводим слово и нажимаем кнопку "Найти"
    driver.find_element(By.CSS_SELECTOR, "[data-testid='search-input']").send_keys("Webcam")
    driver.find_element(By.CSS_SELECTOR, "[data-testid='search-submit']").click()

    # Сначала ждём, пока исчезнет старый список, затем пока появится новый.
    # Иначе можно случайно проверить товары, которые были ДО поиска.
    wait.until(EC.staleness_of(old_counter))
    wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='product-name']")))

    # find_elements (с буквой s) возвращает список всех найденных элементов
    names = driver.find_elements(By.CSS_SELECTOR, "[data-testid='product-name']")
    assert len(names) > 0
    for name in names:
        assert "webcam" in name.text.lower()


def test_search_without_results(driver, base_url):
    """Негативный тест: несуществующий товар не находится."""
    driver.get(base_url)
    wait = WebDriverWait(driver, 10)

    search = wait.until(
        EC.element_to_be_clickable((By.CSS_SELECTOR, "[data-testid='search-input']"))
    )
    search.send_keys("такого товара нет 12345")
    driver.find_element(By.CSS_SELECTOR, "[data-testid='search-submit']").click()

    message = wait.until(
        EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='empty-results']"))
    )
    assert message.text != ""
    assert driver.find_elements(By.CSS_SELECTOR, "[data-testid='product-card']") == []


def test_change_language(driver, base_url):
    """При смене языка ссылка "Войти" превращается в "Log in"."""
    driver.get(base_url)
    wait = WebDriverWait(driver, 10)
    login_link = (By.CSS_SELECTOR, "[data-testid='login-link']")

    # Для выпадающего списка <select> в Selenium есть отдельный класс Select
    language = wait.until(
        EC.element_to_be_clickable((By.CSS_SELECTOR, "[data-testid='lang-select']"))
    )
    Select(language).select_by_value("ru")
    wait.until(EC.text_to_be_present_in_element(login_link, "Войти"))

    # Переключаем на английский и ждём, пока текст поменяется
    Select(language).select_by_value("en")
    wait.until(EC.text_to_be_present_in_element(login_link, "Log in"))

    assert driver.find_element(*login_link).text == "Log in"


def test_open_product(driver, base_url):
    """Клик по товару открывает страницу именно этого товара."""
    driver.get(base_url)
    wait = WebDriverWait(driver, 10)

    # Запоминаем название первого товара в каталоге и кликаем по нему
    first_name = wait.until(
        EC.element_to_be_clickable((By.CSS_SELECTOR, "[data-testid='product-name']"))
    )
    expected_name = first_name.text
    first_name.click()

    # На странице товара должно быть то же название
    title = wait.until(
        EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='product-title']"))
    )
    assert title.text == expected_name
    assert "/products/" in driver.current_url
