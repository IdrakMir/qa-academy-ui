# QA Academy: UI-тесты на Java и Selenium

Учебный проект: автотесты для сайта [QA Practice Shop](https://desktop-99sc977.taile17cbf.ts.net:8443/).

| Инструмент | Для чего нужен |
|---|---|
| **Java** | Язык, на котором написаны тесты |
| **Selenium** | Управляет браузером: открывает, кликает, вводит текст |
| **JUnit** | Запускает тесты и проверяет результат |
| **Maven** | Скачивает библиотеки и собирает проект |

## Что нужно установить

1. **Java (JDK) 17 или новее**, например 21: [adoptium.net](https://adoptium.net/). На Windows при установке включите пункт **Set JAVA_HOME variable**.
2. **Google Chrome**: [google.com/chrome](https://www.google.com/chrome/).
3. **Git**: [git-scm.com/downloads](https://git-scm.com/downloads).

Maven и ChromeDriver устанавливать не нужно: Maven скачает файл `mvnw` (он уже лежит в проекте), а драйвер подберёт Selenium.

Проверьте Java в новом окне терминала. Должна появиться версия 17 или больше:

```bash
java -version
```

## Установка и первый запуск

```bash
git clone https://github.com/IdrakMir/qa-academy-ui.git
cd qa-academy-ui
```

macOS и Linux:

```bash
./mvnw test
```

Windows (PowerShell):

```powershell
.\mvnw.cmd test
```

Первый запуск дольше остальных: скачиваются библиотеки. `BUILD SUCCESS` в конце означает, что всё работает.

## Запуск тестов

Команды для macOS и Linux. На Windows пишите `.\mvnw.cmd` вместо `./mvnw`.

| Что запустить | Команда |
|---|---|
| Все тесты | `./mvnw test` |
| Только лёгкие | `./mvnw test -Dgroups=easy` |
| Только сложные | `./mvnw test -Dgroups=hard` |
| Один файл | `./mvnw test -Dtest=EasyTest` |
| Один тест | `./mvnw test "-Dtest=EasyTest#openProduct"` |
| Без окна браузера | `./mvnw test -Dheadless=true` |

В редакторе (IntelliJ IDEA или VS Code с расширением **Extension Pack for Java**) можно нажать зелёную кнопку рядом с тестом.

Что означает итоговая строка `Tests run: 10, Failures: 0, Errors: 0, Skipped: 1`:

- **Tests run**: сколько тестов запускалось.
- **Failures**: проверка не сошлась, возможно, найден баг.
- **Errors**: тест сломался по дороге, например не нашёл элемент.
- **Skipped**: тест пропущен. Без файла `.env` так будет с `CartTest`, это нормально.

## Тест корзины: нужен аккаунт

Корзина работает только после входа, поэтому для `CartTest` нужен свой учебный аккаунт.

1. Зарегистрируйтесь [на сайте](https://desktop-99sc977.taile17cbf.ts.net:8443/register). Не вводите реальные данные и придумайте пароль, который больше нигде не используете.
2. Скопируйте файл `.env.example` под именем `.env`:

   ```bash
   cp .env.example .env
   ```

3. Впишите почту и пароль **в `.env`**, а не в `.env.example`: образец публикуется на GitHub, и пароль увидят все.
4. Запустите тест:

   ```bash
   ./mvnw test -Dgroups=login
   ```

Тест очищает корзину аккаунта. У каждого ученика должен быть свой аккаунт, иначе тесты будут мешать друг другу.

## Что лежит в проекте

```text
qa-academy-ui/
├── src/test/java/academy/
│   ├── tests/
│   │   ├── EasyTest.java       лёгкие тесты, начните отсюда
│   │   ├── HardTest.java       сложные тесты
│   │   └── CartTest.java       полный путь покупателя (нужен аккаунт)
│   ├── pages/
│   │   └── CatalogPage.java    страница каталога: где кнопки и как нажимать
│   ├── BaseTest.java           открывает и закрывает браузер
│   └── Config.java             адрес сайта, почта и пароль
├── pom.xml                     список библиотек
├── mvnw, mvnw.cmd, .mvn/       запуск Maven без установки
└── .env.example                образец файла с настройками
```

## Что откуда берётся

```text
.env  ──►  Config  ──►  BaseTest  ──►  EasyTest, HardTest, CartTest
           адрес,       браузер,       сами проверки
           пароль       ожидание            ▲
                                            │
                        CatalogPage  ───────┘
                        действия в каталоге
```

| Вижу в тесте | Откуда это |
|---|---|
| `driver`, `wait`, `baseUrl`, `testId(...)` | Из `BaseTest`, потому что написано `extends BaseTest` |
| `catalog.sortBy(...)`, `catalog.prices()` | Из `CatalogPage` |
| `Config.email()` | Из `Config`, а он читает файл `.env` |
| `"search-input"` | С сайта: атрибут `data-testid` в коде страницы |
| `@Test`, `@BeforeEach`, `assertEquals` | Из библиотеки JUnit |
| `ExpectedConditions`, `Select`, `By` | Из библиотеки Selenium |

Что происходит при запуске одного теста:

1. JUnit находит метод с `@Test`.
2. Выполняется `openBrowser()` из `BaseTest`: открывается Chrome.
3. Выполняется сам тест.
4. Выполняется `closeBrowser()`: Chrome закрывается, даже если тест упал.

## Шпаргалка по командам

| Команда | Что делает |
|---|---|
| `driver.get(url)` | Открывает страницу |
| `driver.findElement(...)` | Находит один элемент. Если его нет, будет ошибка |
| `driver.findElements(...)` | Находит все элементы. Если их нет, вернёт пустой список |
| `.click()` | Нажимает |
| `.sendKeys("текст")` | Печатает текст |
| `.getText()` | Читает текст элемента |
| `wait.until(...)` | Ждёт событие, но не дольше 10 секунд |
| `visibilityOfElementLocated` | Элемент появился и виден |
| `elementToBeClickable` | На элемент можно нажать |
| `stalenessOf` | Старый элемент исчез со страницы |
| `assertEquals(ожидали, получили)` | Значения равны |
| `assertTrue(...)`, `assertFalse(...)` | Внутри правда или неправда |

Не используйте `Thread.sleep(5000)`: на быстром сайте вы теряете время, а на медленном тест всё равно упадёт.

## Какие тесты есть

| Тест | Что проверяет | Чему учит |
|---|---|---|
| `mainPageOpens` | Открылась главная страница | Открыть сайт, дождаться элемента |
| `searchFindsProduct` | Поиск находит нужные товары | Ввести текст, проверить список |
| `searchWithoutResults` | Несуществующий товар не найден | Негативная проверка |
| `changeLanguage` | Язык сайта переключается | Выпадающий список |
| `openProduct` | Открылся именно выбранный товар | Сравнить две страницы |
| `sortByPriceOnAllPages` | Сортировка верна на всех страницах | Page Object, цикл |
| `filtersWorkTogetherAndReset` | Категория, цена и сброс вместе | Сценарий из нескольких шагов |
| `productInNewTabMatchesCatalog` | Цена и название совпадают | Работа с вкладками |
| `guestCannotOpenCart` | Гостя отправляет на вход | Проверка адреса и доступа |
| `addChangeAndRemoveProduct` | Вход, корзина, сумма, удаление | Полный сценарий, данные из `.env` |

## Если что-то не работает

| Проблема | Решение |
|---|---|
| `java: command not found`, `Unable to locate a Java Runtime` или `JAVA_HOME` | Установите JDK и откройте новое окно терминала |
| `release version 17 not supported` | У вас старая Java, установите 17 или новее |
| `Permission denied` для `mvnw` | Выполните `chmod +x mvnw` |
| `ERR_NAME_NOT_RESOLVED`, `ERR_CONNECTION_REFUSED` | Откройте сайт вручную. Если он не открывается, напишите преподавателю |
| `TimeoutException` | Элемент не появился за 10 секунд: проверьте локатор и интернет |
| Тест упал, а код вы не меняли | Проверьте то же самое руками: возможно, вы нашли баг на сайте |

## Задания для практики

1. Напишите тест: фильтр «★ 4+» оставляет только товары с рейтингом от 4.
2. Напишите тест: галочка «Только в наличии» уменьшает число в надписи «Найдено».
3. Добавьте в `CatalogPage` метод `search(String text)` и используйте его в новом тесте.
4. Проверьте сортировку «Цена ↓» на всех страницах.
