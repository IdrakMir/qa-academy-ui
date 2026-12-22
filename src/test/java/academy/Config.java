package academy; // Bu faylın yaşadığı qovluq: src/test/java/academy

import io.github.cdimascio.dotenv.Dotenv; // Hazır alət. .env faylını oxuyur. pom.xml-dən gəlir

/**
 * CONFIG = AYARLAR QUTUSU.
 *
 * Bu nədir?       Robotun qeyd dəftəri: saytın ünvanı, e-poçt və şifrə.
 * Niyə lazımdır?  Hər şey bir yerdə olsun. Ünvan dəyişsə, yalnız bir yeri düzəldirik.
 * Kim istifadə edir?  BaseTest ünvanı götürür, CartTest e-poçtu və şifrəni götürür.
 */
public class Config {

    // Saytın ünvanı. .env faylında ünvan yazılmayıbsa, robot bura gedir.
    // "static final" = bir dənədir və dəyişmir.
    private static final String DEFAULT_URL = "https://desktop-99sc977.taile17cbf.ts.net:8443";

    // Gizli .env faylını açırıq və oxuyuruq.
    // ignoreIfMissing = fayl yoxdursa, qorxma, davam et.
    private static final Dotenv ENV = Dotenv.configure().ignoreIfMissing().load();

    /** Sual: "Hansı sayta gedim?" Cavab: saytın ünvanı. */
    public static String baseUrl() {
        String url = read("BASE_URL"); // .env faylında BASE_URL sətrinə baxırıq
        return url.isEmpty() ? DEFAULT_URL : url; // boşdur? onda DEFAULT_URL. Dolu? onda url
    }

    /** Sual: "E-poçtum nədir?" Cavab .env faylındakı SHOP_EMAIL sətrindən gəlir. */
    public static String email() {
        return read("SHOP_EMAIL");
    }

    /** Sual: "Şifrəm nədir?" Cavab .env faylındakı SHOP_PASSWORD sətrindən gəlir. */
    public static String password() {
        return read("SHOP_PASSWORD");
    }

    /**
     * Köməkçi: .env faylından bir sətir oxuyur.
     * Yuxarıdakı üç metod ondan istifadə edir ki, eyni şeyi üç dəfə yazmayaq.
     * "private" = yalnız bu faylın içində işləyir.
     */
    private static String read(String name) {
        String value = ENV.get(name); // adı deyirik, dəyəri alırıq
        // null = "heç nə yoxdur". Onda boş yazı qaytarırıq. trim artıq boşluqları silir
        return value == null ? "" : value.trim();
    }
}
