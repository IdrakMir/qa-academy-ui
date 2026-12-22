package academy; // папка, в которой лежит файл: src/test/java/academy

import io.github.cdimascio.dotenv.Dotenv; // библиотека из pom.xml, читает файл .env

/**
 * НАСТРОЙКИ ПРОЕКТА: адрес сайта, почта и пароль.
 *
 * Зачем отдельный класс: настройки лежат в одном месте.
 * Поменялся адрес сайта - меняем одну строку, а не все тесты.
 *
 * Кто использует: BaseTest (адрес сайта) и CartTest (почта и пароль).
 */
public class Config {

    // Адрес, который используется, если в .env ничего не указано.
    // static final значит "одно значение на весь проект, и менять его нельзя".
    private static final String DEFAULT_URL = "https://desktop-99sc977.taile17cbf.ts.net:8443";

    // Содержимое файла .env.
    // ignoreIfMissing: если файла нет, не падать с ошибкой, а работать без него.
    private static final Dotenv ENV = Dotenv.configure().ignoreIfMissing().load();

    /** Возвращает адрес сайта: из .env, а если там пусто, то DEFAULT_URL. */
    public static String baseUrl() {
        String url = read("BASE_URL");
        return url.isEmpty() ? DEFAULT_URL : url; // читается: пусто? тогда первое, иначе второе
    }

    /** Возвращает почту учебного аккаунта из строки SHOP_EMAIL в .env. */
    public static String email() {
        return read("SHOP_EMAIL");
    }

    /** Возвращает пароль учебного аккаунта из строки SHOP_PASSWORD в .env. */
    public static String password() {
        return read("SHOP_PASSWORD");
    }

    /**
     * Помощник: читает одну настройку по имени.
     * Если её нет, возвращает пустую строку, чтобы не работать с null.
     * private значит, что метод нужен только внутри этого класса.
     */
    private static String read(String name) {
        String value = ENV.get(name);
        return value == null ? "" : value.trim(); // trim убирает случайные пробелы по краям
    }
}
