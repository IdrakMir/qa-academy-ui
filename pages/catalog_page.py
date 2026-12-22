"""Page Object для каталога.

Page Object - это класс, который описывает одну страницу сайта.
Локаторы и клики живут здесь, а в тестах остаётся только понятный сценарий:

    catalog.sort_by("price")

Если на сайте поменяется кнопка, исправить нужно будет одно место, а не все тесты.
"""

from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import Select, WebDriverWait


def price_to_number(text):
    """Превращает текст '1 279.00 AZN' в число 1279.0, чтобы цены можно было сравнивать."""
    return float("".join(char for char in text if char.isdigit() or char == "."))


class CatalogPage:
    # Локаторы: как найти элемент на странице
    SEARCH_INPUT = (By.CSS_SELECTOR, "[data-testid='search-input']")
    SEARCH_BUTTON = (By.CSS_SELECTOR, "[data-testid='search-submit']")
    CATEGORY = (By.CSS_SELECTOR, "[data-testid='category-select']")
    SORT = (By.CSS_SELECTOR, "[data-testid='sort-select']")
    MIN_PRICE = (By.CSS_SELECTOR, "[data-testid='min-price']")
    MAX_PRICE = (By.CSS_SELECTOR, "[data-testid='max-price']")
    PRICE_BUTTON = (By.CSS_SELECTOR, "[data-testid='price-apply']")
    RESET_BUTTON = (By.CSS_SELECTOR, "[data-testid='filters-reset']")
    RESULTS_COUNT = (By.CSS_SELECTOR, "[data-testid='results-count']")
    CARD = (By.CSS_SELECTOR, "[data-testid='product-card']")
    NAME = (By.CSS_SELECTOR, "[data-testid='product-name']")
    PRICE = (By.CSS_SELECTOR, "[data-testid='product-price']")
    NEXT_PAGE = (By.CSS_SELECTOR, "[data-testid='page-next']")

    def __init__(self, driver, base_url):
        self.driver = driver
        self.base_url = base_url
        self.wait = WebDriverWait(driver, 10)

    # ---------- Действия ----------

    def open(self):
        self.driver.get(self.base_url)
        self.wait.until(EC.visibility_of_element_located(self.RESULTS_COUNT))

    def choose_category(self, name):
        # Категории приходят с сервера, поэтому ждём, пока нужная появится в списке
        self.wait.until(EC.text_to_be_present_in_element(self.CATEGORY, name))
        old_counter = self.driver.find_element(*self.RESULTS_COUNT)
        Select(self.driver.find_element(*self.CATEGORY)).select_by_visible_text(name)
        self._wait_for_new_list(old_counter)

    def sort_by(self, value):
        """value: newest, price, -price, name или rating."""
        old_counter = self.driver.find_element(*self.RESULTS_COUNT)
        Select(self.driver.find_element(*self.SORT)).select_by_value(value)
        self._wait_for_new_list(old_counter)

    def set_price(self, minimum, maximum):
        old_counter = self.driver.find_element(*self.RESULTS_COUNT)
        self.driver.find_element(*self.MIN_PRICE).send_keys(str(minimum))
        self.driver.find_element(*self.MAX_PRICE).send_keys(str(maximum))
        self.driver.find_element(*self.PRICE_BUTTON).click()
        self._wait_for_new_list(old_counter)

    def reset_filters(self):
        old_counter = self.driver.find_element(*self.RESULTS_COUNT)
        self.driver.find_element(*self.RESET_BUTTON).click()
        self._wait_for_new_list(old_counter)

    def go_to_next_page(self):
        """Переходит на следующую страницу. Возвращает False, если мы уже на последней."""
        buttons = self.driver.find_elements(*self.NEXT_PAGE)
        if not buttons or not buttons[0].is_enabled():
            return False
        old_counter = self.driver.find_element(*self.RESULTS_COUNT)
        # Кнопка внизу страницы, поэтому сначала прокручиваем к ней
        self.driver.execute_script("arguments[0].scrollIntoView({block: 'center'})", buttons[0])
        buttons[0].click()
        self._wait_for_new_list(old_counter)
        return True

    # ---------- Что видно на странице ----------

    def names(self):
        return [element.text for element in self.driver.find_elements(*self.NAME)]

    def prices(self):
        return [price_to_number(e.text) for e in self.driver.find_elements(*self.PRICE)]

    def total(self):
        """Число из надписи 'Найдено: 34'."""
        text = self.driver.find_element(*self.RESULTS_COUNT).text
        return int("".join(char for char in text if char.isdigit()))

    # ---------- Помощник ----------

    def _wait_for_new_list(self, old_counter):
        """Ждёт, пока старый список исчезнет и загрузится новый.

        staleness_of означает: старого элемента больше нет на странице.
        Это надёжнее, чем time.sleep(3): ждём ровно столько, сколько нужно.
        """
        self.wait.until(EC.staleness_of(old_counter))
        self.wait.until(EC.visibility_of_element_located(self.RESULTS_COUNT))
