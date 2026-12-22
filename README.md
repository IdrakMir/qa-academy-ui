# QA Academy: Java və Selenium ilə UI testlər

## Bu nədir?

Təsəvvür et ki, sənin bir **robotun** var. O, internet mağazasına girir və yoxlayır: hər şey düzgün işləyir?

İnsan bunu hər gün əl ilə yoxlasa, yorular. Robot isə yorulmur. Robota verdiyimiz hər tapşırığın adı **test**dir.

Robotun yoxladığı sayt: [QA Practice Shop](https://desktop-99sc977.taile17cbf.ts.net:8443/). Bu, tədris saytıdır, əsl mağaza deyil.

| Alət | Sadə dildə |
|---|---|
| **Java** | Robotla danışdığımız dil |
| **Selenium** | Robotun əlləri: səhifə açır, düyməyə basır, yazı yazır |
| **JUnit** | Müəllim: testləri işə salır və nəticəni yoxlayır |
| **Maven** | Köməkçi: lazım olan alətləri internetdən gətirir |

## Addım 1. Kompüterə nə quraşdırmaq lazımdır?

1. **Java (JDK) 17 və ya daha yenisi**, məsələn 21: [adoptium.net](https://adoptium.net/). Windows-da quraşdıranda **Set JAVA_HOME variable** bəndini seç.
2. **Google Chrome**: [google.com/chrome](https://www.google.com/chrome/).
3. **Git**: [git-scm.com/downloads](https://git-scm.com/downloads).

Maven və ChromeDriver quraşdırmaq lazım deyil. Layihədəki `mvnw` faylı Maven-i özü gətirir, Chrome üçün driveri isə Selenium özü tapır.

İndi yoxlayaq. **Yeni** terminal pəncərəsi aç və bunu yaz (Windows-da terminalın adı PowerShell-dir):

```bash
java -version
```

17 və ya daha böyük rəqəm görürsənsə, hər şey hazırdır.

## Addım 2. Layihəni yüklə

Birinci əmr layihəni yükləyir, ikinci əmr onun qovluğuna girir:

```bash
git clone https://github.com/IdrakMir/qa-academy-ui.git
cd qa-academy-ui
```

## Addım 3. Robotu işə sal

macOS və Linux:

```bash
./mvnw test
```

Windows (PowerShell):

```powershell
.\mvnw.cmd test
```

Birinci dəfə bir az uzun çəkir, çünki alətlər yüklənir. Chrome özü açılıb-bağlanacaq. Ona toxunma, sadəcə bax.

Sonda nə yazılıb?

- `BUILD SUCCESS`: hər şey yaxşıdır ✅
- `BUILD FAILURE`: robot problem tapdı ❌ Səbəbi `[ERROR]` yazılan sətirlərdə axtar.

## Başqa əmrlər

Bu əmrlər macOS və Linux üçündür. Windows-da `./mvnw` əvəzinə `.\mvnw.cmd` yaz.

| Nəyi işə salmaq istəyirəm? | Əmr |
|---|---|
| Bütün testləri | `./mvnw test` |
| Yalnız asanları | `./mvnw test -Dgroups=easy` |
| Yalnız çətinləri | `./mvnw test -Dgroups=hard` |
| Bir faylı | `./mvnw test -Dtest=EasyTest` |
| Bir testi | `./mvnw test "-Dtest=EasyTest#openProduct"` |
| Chrome pəncərəsi görünmədən | `./mvnw test -Dheadless=true` |

Testi düymə ilə də işə salmaq olar. IntelliJ IDEA-da və ya VS Code-da (**Extension Pack for Java** əlavəsi ilə) testin yanındakı yaşıl düyməyə bas.

Sonda belə bir sətir görəcəksən: `Tests run: 10, Failures: 0, Errors: 0, Skipped: 1`

- **Tests run**: neçə test var idi.
- **Failures**: yoxlama düz gəlmədi. Bəlkə də saytda səhv tapdın!
- **Errors**: test yolda ilişdi, məsələn, düyməni tapmadı.
- **Skipped**: test buraxıldı. `.env` faylı yoxdursa, `CartTest` buraxılır. Bu, normaldır.

## Səbət testi üçün hesab lazımdır

Səbət yalnız sayta daxil olandan sonra açılır. Ona görə `CartTest` üçün sənə tədris hesabı lazımdır.

1. [Saytda qeydiyyatdan keç](https://desktop-99sc977.taile17cbf.ts.net:8443/register). Əsl məlumatlarını yazma. Başqa heç yerdə istifadə etmədiyin bir şifrə fikirləş.
2. `.env.example` faylının surətini çıxar və adını `.env` qoy:

   ```bash
   cp .env.example .env
   ```

3. E-poçtu və şifrəni **`.env` faylına** yaz.
4. Testi işə sal:

   ```bash
   ./mvnw test -Dgroups=login
   ```

> **Diqqət!** Şifrəni `.env.example` faylına və ya kodun içinə yazma. Onlar GitHub-a gedir və hamı görür. `.env` isə gizli fayldır, yalnız səndə qalır.

Bu test hesabın səbətini boşaldır. Hər şagirdin öz hesabı olsun, yoxsa testlər bir-birinə mane olar.

## Hansı fayl nə üçündür?

```text
qa-academy-ui/
├── src/test/java/academy/
│   ├── tests/
│   │   ├── EasyTest.java       asan testlər, BURADAN BAŞLA
│   │   ├── HardTest.java       çətin testlər
│   │   └── CartTest.java       robot əsl alıcı kimi davranır (hesab lazımdır)
│   ├── pages/
│   │   └── CatalogPage.java    mağazanın xəritəsi: hansı düymə haradadır
│   ├── BaseTest.java           Chrome-u açır və bağlayır
│   └── Config.java             saytın ünvanı, e-poçt və şifrə
├── pom.xml                     lazım olan alətlərin siyahısı
├── mvnw, mvnw.cmd, .mvn/       Maven-i quraşdırmadan işə salır
└── .env.example                gizli .env faylı üçün nümunə
```

Bu sıra ilə oxu: `EasyTest` → `BaseTest` → `CatalogPage` → `HardTest` → `CartTest`.

## Nə haradan gəlir?

```text
.env  ──►  Config  ──►  BaseTest  ──►  EasyTest, HardTest, CartTest
           ünvan,       Chrome,        yoxlamalar
           şifrə        gözləmək            ▲
                                            │
                        CatalogPage  ───────┘
                        mağazadakı hərəkətlər
```

| Testdə bunu görürəm | Haradan gəlir? |
|---|---|
| `driver`, `wait`, `baseUrl`, `testId(...)` | `BaseTest` faylından, çünki `extends BaseTest` yazılıb |
| `catalog.sortBy(...)`, `catalog.prices()` | `CatalogPage` faylından |
| `Config.email()` | `Config` faylından, o isə `.env` faylını oxuyur |
| `"search-input"` | Saytdan: düymənin ad kağızı, `data-testid` |
| `@Test`, `@BeforeEach`, `assertEquals` | JUnit kitabxanasından |
| `ExpectedConditions`, `Select`, `By` | Selenium kitabxanasından |

Bir test işləyəndə nə baş verir?

1. JUnit üstündə `@Test` yazılan metodu tapır.
2. `openBrowser()` işləyir: Chrome açılır.
3. Testin özü işləyir.
4. `closeBrowser()` işləyir: Chrome bağlanır, test uğursuz olsa belə.

## Robotun sözləri

| Əmr | Robot nə edir? |
|---|---|
| `driver.get(url)` | Səhifəni açır |
| `driver.findElement(...)` | Bir şey tapır. Tapmasa, xəta verir |
| `driver.findElements(...)` | Hamısını tapır. Tapmasa, boş siyahı verir |
| `.click()` | Basır |
| `.sendKeys("yazı")` | Klaviaturada yazır |
| `.getText()` | Yazını oxuyur |
| `wait.until(...)` | Gözləyir, amma 10 saniyədən çox yox |
| `visibilityOfElementLocated` | Görünənə qədər gözlə |
| `elementToBeClickable` | Basmaq mümkün olana qədər gözlə |
| `stalenessOf` | Köhnəsi yox olana qədər gözlə |
| `assertEquals(gözlədiyim, aldığım)` | İki şey eynidir? |
| `assertTrue(...)`, `assertFalse(...)` | Bu, doğrudur? Bu, yalandır? |

`Thread.sleep(5000)` yazma. Sayt tez açılsa, boş yerə gözləyirsən. Yavaş açılsa, test yenə uğursuz olur.

## Robotun tapşırıqları

| Test | Nəyi yoxlayır? | Nə öyrənirik? |
|---|---|---|
| `mainPageOpens` | Sayt açılır | Saytı açmaq və gözləmək |
| `searchFindsProduct` | Axtarış düzgün malları tapır | Yazı yazmaq, siyahını yoxlamaq |
| `searchWithoutResults` | Olmayan mal tapılmır | Neqativ test |
| `changeLanguage` | Saytın dili dəyişir | Açılan siyahı |
| `openProduct` | Seçdiyimiz mal açılır | İki səhifəni müqayisə etmək |
| `sortByPriceOnAllPages` | Qiymətlər bütün səhifələrdə düzgün düzülür | Page Object, təkrar (dövr) |
| `filtersWorkTogetherAndReset` | Kateqoriya və qiymət birlikdə işləyir | Bir neçə addımlı test |
| `productInNewTabMatchesCatalog` | Ad və qiymət hər yerdə eynidir | Chrome vərəqləri ilə işləmək |
| `guestCannotOpenCart` | Qonaq səbəti aça bilmir | Ünvanı və icazəni yoxlamaq |
| `addChangeAndRemoveProduct` | Giriş, səbət, pul, silmək | Alıcının bütün yolu, `.env` faylı |

## Süni intellektdən kömək istəyirsən?

Olar! Amma bu layihədə o, **müəllim kimi** kömək edir: əvvəl 3 asan sual verir, sonra testi birlikdə yazırsınız. Məsələn: «Robot bu düyməni necə tapacaq?»

Qaydalar [AGENTS.md](AGENTS.md) faylındadır. Onlar gizli deyil, özün oxuya bilərsən.

## İşi müəllimə necə təhvil verirəm?

**Bir dəfə, ən əvvəldə:**

1. GitHub-da bu layihənin səhifəsində **Fork** düyməsinə bas. Layihənin öz surətin yaranacaq.
2. **Öz surətini** yüklə. `SENIN-ADIN` yerinə GitHub adını yaz:

   ```bash
   git clone https://github.com/SENIN-ADIN/qa-academy-ui.git
   ```

3. Öz surətinin linkini müəllimə göndər.

**Hər testdən sonra:**

1. [LEARNING_JOURNAL.md](LEARNING_JOURNAL.md) faylını **öz əlinlə** doldur. Süni intellektə bu faylı dəyişmək qadağandır.
2. Bu üç əmri yaz:

   ```bash
   git add .
   git commit -m "Yeni test yazdim"
   git push
   ```

Bu qədər! Müəllim sənin surətində bütün commit-ləri, onların vaxtını və gündəlikdəki dəyişiklikləri görür. Səhifəni başqaları da görə bilər, ona görə şəxsi məlumat yazma.

Kömək aldığını yazmaq pis deyil. Müəllim testdən bir sətri izah etməyi xahiş edə bilər.

## Bir şey işləmir?

| Nə yazılıb? | Nə etməli? |
|---|---|
| `java: command not found`, `Unable to locate a Java Runtime` və ya `JAVA_HOME` | Java-nı quraşdır və yeni terminal pəncərəsi aç |
| `release version 17 not supported` | Java köhnədir. 17 və ya daha yenisini quraşdır |
| `Permission denied` (`mvnw` üçün) | Bunu yaz: `chmod +x mvnw` |
| `ERR_NAME_NOT_RESOLVED`, `ERR_CONNECTION_REFUSED` | Saytı özün aç. Açılmırsa, müəllimə yaz |
| `TimeoutException` | Robot 10 saniyə gözlədi, amma tapmadı. Adı (`data-testid`) və interneti yoxla |
| Kodu dəyişməmisən, amma test uğursuz oldu | Eyni şeyi saytda əl ilə yoxla. Bəlkə də səhv tapdın! |

## Özün yoxla: tapşırıqlar

1. Test yaz: «★ 4+» filtrindən sonra yalnız reytinqi 4 və daha yuxarı olan mallar qalır.
2. Test yaz: «Только в наличии» (yalnız satışda olanlar) seçiləndə «Найдено» yazısındakı rəqəm azalır.
3. `CatalogPage` faylına `search(String text)` metodunu əlavə et və onu yeni testdə istifadə et.
4. «Цена ↓» (bahadan ucuza) sıralamasını bütün səhifələrdə yoxla.
