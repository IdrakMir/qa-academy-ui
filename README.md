# QA Academy: UI-тесты на Selenium

Учебный проект: автотесты для сайта [QA Practice Shop](https://desktop-99sc977.taile17cbf.ts.net:8443/).
Используем **Python**, **Selenium** (управляет браузером) и **pytest** (запускает тесты).

## Что нужно установить

1. **Python 3.10 или новее**: [python.org/downloads](https://www.python.org/downloads/). На Windows при установке поставьте галочку **Add Python to PATH**.
2. **Google Chrome**: [google.com/chrome](https://www.google.com/chrome/).
3. **Git**: [git-scm.com/downloads](https://git-scm.com/downloads).

ChromeDriver скачивать не нужно, Selenium подберёт его сам.

## Установка проекта

Откройте терминал (на Windows: PowerShell) и выполняйте команды по очереди.

**1. Скачайте проект и зайдите в его папку**

```bash
git clone https://github.com/IdrakMir/qa-academy-ui.git
cd qa-academy-ui
```

**2. Создайте виртуальное окружение** (отдельное место для библиотек этого проекта)

macOS и Linux:

```bash
python3 -m venv .venv
source .venv/bin/activate
```

Windows:

```powershell
py -m venv .venv
.venv\Scripts\Activate.ps1
```

В начале строки терминала появится `(.venv)`. Окружение нужно активировать каждый раз, когда вы открываете новый терминал.

**3. Установите библиотеки**

```bash
python -m pip install -r requirements.txt
```

## Запуск тестов

| Что запустить | Команда |
|---|---|
| Все тесты | `pytest` |
| Только лёгкие | `pytest -m easy` |
| Только сложные | `pytest -m hard` |
| Один файл | `pytest tests/test_1_easy.py` |
| Один тест | `pytest -k test_open_product` |
| Без окна браузера | `pytest --headless` |

Что означает результат:

- `PASSED`: тест прошёл.
- `FAILED`: проверка не сошлась. Причина написана в строках, которые начинаются с `E`.
- `SKIPPED`: тест пропущен. Без файла `.env` так будет с тестом корзины, это нормально.

## Тест корзины: нужен аккаунт

Корзина работает только после входа, поэтому для `tests/test_3_cart.py` нужен свой учебный аккаунт.

1. Зарегистрируйтесь [на сайте](https://desktop-99sc977.taile17cbf.ts.net:8443/register). Не вводите реальные данные и придумайте пароль, который больше нигде не используете.
2. Скопируйте файл `.env.example` под именем `.env`:

   macOS и Linux:

   ```bash
   cp .env.example .env
   ```

   Windows:

   ```powershell
   copy .env.example .env
   ```

3. Впишите в `.env` почту и пароль этого аккаунта.
4. Запустите тест:

   ```bash
   pytest -m login
   ```

Тест очищает корзину аккаунта. У каждого ученика должен быть свой аккаунт, иначе тесты будут мешать друг другу.

Файл `.env` не попадает в git. Никогда не пишите пароли прямо в коде.

## Что лежит в проекте

```text
qa-academy-ui/
├── tests/
│   ├── test_1_easy.py      лёгкие тесты, начните отсюда
│   ├── test_2_hard.py      сложные тесты
│   └── test_3_cart.py      полный сценарий покупателя (нужен аккаунт)
├── pages/
│   └── catalog_page.py     Page Object: локаторы и действия каталога
├── conftest.py             открывает и закрывает браузер для каждого теста
├── pytest.ini              настройки pytest
├── requirements.txt        список библиотек
└── .env.example            образец файла с настройками
```

## Какие тесты есть

**Лёгкие**

| Тест | Что проверяет | Чему учит |
|---|---|---|
| `test_main_page_opens` | Открылась главная страница | Открыть сайт, дождаться элемента |
| `test_search_finds_product` | Поиск находит нужные товары | Ввести текст, нажать, проверить список |
| `test_search_without_results` | Несуществующий товар не найден | Негативная проверка |
| `test_change_language` | Язык сайта переключается | Выпадающий список `Select` |
| `test_open_product` | Открылся именно выбранный товар | Сравнить данные двух страниц |

**Сложные**

| Тест | Что проверяет | Чему учит |
|---|---|---|
| `test_sort_by_price_on_all_pages` | Сортировка верна на всех страницах | Page Object, цикл по страницам |
| `test_filters_work_together_and_reset` | Категория, цена и сброс работают вместе | Сценарий из нескольких шагов |
| `test_product_in_new_tab_matches_catalog` | Цена и название совпадают | Работа с вкладками |
| `test_guest_cannot_open_cart` | Гостя отправляет на страницу входа | Проверка адреса и доступа |
| `test_add_change_and_remove_product` | Вход, добавление, сумма, удаление | Полный сценарий, данные из `.env` |

## Главное за одну минуту

**Как найти элемент.** Нажмите на него правой кнопкой мыши, выберите «Просмотреть код» и найдите `data-testid`:

```python
driver.find_element(By.CSS_SELECTOR, "[data-testid='search-input']")
```

**Как подождать элемент.** Товары приходят с сервера не сразу. Ожидание продолжается ровно столько, сколько нужно, но не дольше 10 секунд:

```python
wait = WebDriverWait(driver, 10)
wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, "[data-testid='product-card']")))
```

Не используйте `time.sleep(5)`: на быстром сайте вы теряете время, а на медленном тест всё равно упадёт.

**Как проверить результат.** Если условие после `assert` неверно, тест падает:

```python
assert title.text == expected_name
```

## Если что-то не работает

| Проблема | Решение |
|---|---|
| `pytest: command not found` или «не является командой» | Активируйте окружение (шаг 2 установки) |
| `No module named selenium` | Активируйте окружение и повторите шаг 3 |
| Windows запрещает запуск `Activate.ps1` | Выполните `Set-ExecutionPolicy -Scope Process RemoteSigned` и активируйте снова |
| `NoSuchDriverException` | Проверьте интернет: при первом запуске Selenium может скачивать драйвер |
| `ERR_NAME_NOT_RESOLVED`, `ERR_CONNECTION_REFUSED` | Откройте сайт вручную. Если он не открывается, напишите преподавателю |
| `TimeoutException` | Элемент не появился за 10 секунд: проверьте локатор и скорость интернета |
| Тест упал, а код вы не меняли | Проверьте то же самое руками: возможно, вы нашли баг на сайте |

## Задания для практики

1. Напишите тест: фильтр «★ 4+» оставляет только товары с рейтингом от 4.
2. Напишите тест: галочка «Только в наличии» уменьшает число в надписи «Найдено».
3. Добавьте в `CatalogPage` метод `search(text)` и используйте его в новом тесте.
4. Проверьте сортировку «Цена ↓» на всех страницах.
