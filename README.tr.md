# Raf CMP

English: [README.md](README.md)

Raf, ürünleri gerçekten rafta duran küçük bir ev eşyası mağazası. Örnek bir uygulama: içinde yapılan her şey, Pantrix'in
SDK'ları üzerinden, kısa süre sonra Pantrix Konsol'da görülsün diye var. Bu, Compose Multiplatform ile yazılanı: Android,
iOS, masaüstü ve web için tek kod, yanında da küçük bir sunucu. Raf iOS ve Raf Android aynı ekranları, sözleri, olayları ve
etiketleri taşıyan ayrı projeler.

Hiçbir şey satılmaz; gerçek kart, ad ya da adres istenmez.

## Ne durumda

| Bölüm | Durum |
| :--- | :--- |
| Keşfet, ürün, fotoğrafı, yorumları ve ölçüleri, sepete koyma | Dört platformda yazıldı |
| Bu sayfaların sorduklarıyla sunucu | Yazıldı |
| Sepet; adresleri, test kartları ve bankanın yanıtlarıyla ödeme; verilmiş sipariş | Dört platformda yazıldı |
| Arama; sıralaması ve süzgeciyle liste; listenin yanında ürün | Dört platformda yazıldı |
| Örnek müşteri olarak giriş (sepet misafirden ister); izni, kayıtlı kartları, dili ve görünümüyle hesap | Dört platformda yazıldı |
| Siparişler; her birinin kapıya kadar yolu ve içindekiler, yer olan pencerede öbürlerinin yanında | Dört platformda yazıldı |
| Depo: sunumu yapanın neyin ters gideceğini kurduğu yer; mağazada olan yedi senaryo, konsolda aranacak ad, kendi sunucun | Dört platformda yazıldı. SDK'nın denetleyicisine giden düğmesi denetleyiciyle gelecek |
| İlk açılışta izin sorusu | Yazıldı. İzin verilecek bir şey olan yerde sorulur: Android'de, iOS'ta ve masaüstünde, anahtarı olan bir derlemede |
| Ölçüm | Android'de, iOS'ta ve masaüstünde, kişi izin verince, Pantrix'in ortak kod SDK'sıyla. SDK tarayıcıda henüz bir şey yapmıyor |
| "Sorun bildir" | Henüz değil: SDK'nın geri bildirimiyle gelecek |

## İlk derlemeden önce: bir GitHub anahtarı

Pantrix UI, GitHub Packages'tan gelir; orası okumak için bile anahtar ister. Projeyi derleyecek kişi, tek yetkisi
`read:packages` olan bir kişisel erişim anahtarı (classic) üretir ve onu projeye değil, `~/.gradle/gradle.properties`'e yazar:

```properties
GitHubPackagesUsername=<GitHub adınız>
GitHubPackagesPassword=<anahtar>
```

Sunucu anahtar istemez: Pantrix olmadan derlenir.

Pantrix'in ortak kod SDK'sı henüz yayımlanmadı. `gradle/libs.versions.toml` içindeki `-local` ile biten sürümler, SDK'nın kendi
deposundaki `scripts/local-package.sh`'in koyduğu `~/.m2`'den gelir. Masaüstü uygulamasını akışlarla gezdiren eklenti de
oradadır: onu `compose-desktop-e2e`'nin `./gradlew :plugin:publishToMavenLocal` komutu koyar.

## Çalıştırma

JDK 21, AGP 9.5'i açan Android Studio ve Android SDK 37.2; C ile yazılmış tek bir işlev için onun NDK 28.2.13676358 ve
CMake 3.22.1'i, ki SDK'nın lisansları kabul edildiyse Gradle indirir; iOS için Xcode 27'li bir Mac.

Önce sunucu. `localhost:8190`'da, yalnız bu bilgisayarı dinler:

```bash
./gradlew :backend:app:bootRun
```

ya da Docker'da:

```bash
docker compose -f backend/compose.yaml up -d --build
```

Sonra bir uygulama:

| Uygulama | Nasıl | En az |
| :--- | :--- | :--- |
| Android | Emülatörde `./gradlew :app:androidApp:installDebug` | Android 11 (API 30) |
| iOS | `app/iosApp/iosApp.xcodeproj`'u açın, "Raf CMP"yi ve bir simülatör seçin, çalıştırın | iOS 18 |
| Masaüstü | `./gradlew :app:desktopApp:run` | macOS, Windows, Linux |
| Web, Wasm | `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`, sonra `localhost:8191` | WasmGC'si olan bir tarayıcı |
| Web, JS | `./gradlew :app:webApp:jsBrowserDevelopmentRun`, sonra `localhost:8192` | WebGL 2'si olan her tarayıcı |

Kendi iPhone'unuz imza için bir ekip ister: git'in görmediği `app/iosApp/Configuration/Local.xcconfig`'e
`DEVELOPMENT_TEAM = …` yazın.

**Başka bir sunucu.** Uygulamalar, bir adresle derlenmedikçe bu bilgisayara sorar: `-Praf.server=https://…`. Sunucunun
yolları ve yanıtları, herkese açık bir örnek veri API'si olan [DummyJSON](https://dummyjson.com)'ınkilerdir; adresi
değiştirmek yeter, yerine DummyJSON geçer:

```bash
./gradlew :app:desktopApp:run -Praf.server=https://dummyjson.com
```

Android'in yayın derlemesi yalnız HTTPS konuşur; onu konuşan bir sunucu ister.

## Ölçüm

Kişi evet demeden hiçbir şey ölçülmez, Pantrix'in SDK'sı başlatılmaz bile. İlk açılışta sorulur, yanıt hesaptan değiştirilir.

Olayların nereye gideceği, git'in saymadığı iki dosyada durur. İkisinin de yanında boş bir örneği var. Onlarsız uygulama hiçbir
şey ölçmez ve sormaz:

| Uygulama | Dosya | Örneği |
| :--- | :--- | :--- |
| Android ve masaüstü | `local.properties` | `local.example.properties` |
| iOS | `app/iosApp/Configuration/Local.xcconfig` | Yanındaki `Local.example.xcconfig` |

Depo'da yazılan bir sunucu, bir sonraki açılıştan başlayarak bunların yerine geçer. Yalnız bu bilgisayardaki bir sunucu
HTTPS'siz olabilir.

| Ne | Nasıl |
| :--- | :--- |
| Ekranlar | `Discover`, `Search`, `Cart`, `Orders`, `Account`, `Catalog`, `Product`, `Reviews`, `Ordered`, `Order`, `SignIn`, `Cards`, `Stockroom`. `Checkout` hiç bildirilmez |
| Basışlar | Her birini etiketiyle Pantrix UI bildirir. Hiçbir düğme elle ölçülmez |
| İstekler | Mağazanın sunucusuna gidenler; parolalar, anahtarlar ve kartın bilgileri maskeli. Fotoğraflarınki ölçülmez |
| Sonuçlar | `product_viewed`, `add_to_cart`, `checkout_started`, `payment_submitted`, `order_completed` |
| Üstesinden gelinen hatalar | Reddedilen kart, yanıt vermeyen banka, sunucunun yapamadığı arama |

SDK masaüstünde şimdilik ekranları, basışları ve sonuçları bildiriyor. İstekler, hatalar, çökmeler ve açılış süresi sonraki bir
sürümüyle gelecek.

Adlar Raf'ın üç projesinde aynıdır. Bir yayının çökmeleri, içindeki adlar konsola ulaşınca okunur: ortamda bir CI anahtarı,
`PANTRIX_CI_KEY`, varsa Android derlemesi R8'in eşlemesini, iOS derlemesi de dSYM'ini gönderir. Yoksa hiçbir şey gitmez ve ikisi de
yine derlenir.

Android'in yayını yalnız HTTPS konuşur. `./gradlew :app:androidApp:installRehearsal`, aynı uygulamayı yayındaki gibi küçültülmüş
hâliyle, bu bilgisayarla konuşabilir olarak bir emülatöre koyar.

## Neyle

| Konu | |
| :--- | :--- |
| Dil ve araçlar | Kotlin 2.5.0, AGP 9.5.3, Gradle 9.9.4, JDK 21, NDK 28.2 |
| Arayüz | Compose Multiplatform 1.13.0, Pantrix UI 1.1.0; Material yok |
| Gezinme ve durum | Navigation 3 1.2.0, tarayıcıda navigation3-browser 1.1.0 ile; lifecycle 2.11.0, MVI |
| Bağımlılıklar | Koin 4.2.2 |
| Ağ ve fotoğraflar | Ktor 3.6.3, kotlinx.serialization 1.13.0, coroutines 1.11.0, Coil 3.7.0 |
| Saklama | KSafe 3.3.2: dosyalar, tarayıcıda yerel depo; giriş anahtarları platformun kendi kasasıyla şifreli; veritabanı yok |
| Sunucu | Spring Boot 4.2.1; veritabanı yok, katalog bir dosya |
| Testler | kotlin.test, Turbine, Mokkery, Ktor'un `MockEngine`'i, Pantrix UI'ın `testing`'i, Roborazzi; uygulamanın bütünü için Maestro ve `desktop-e2e` |
| Denetimler | kotlinter ile ktlint, Pantrix UI'ın uygulama kurallarıyla detekt, Android lint, Kover |

Sürümler `gradle/libs.versions.toml`'da, sunucununkiler kendi dosyasında.

## Nasıl kurulu

Her katman ve mağazanın her parçası için bir modül. Bir modül yalnız burada yanında yazanı görür; bunu Gradle tutar.

| Modül | İçinde ne var | Neyi görür |
| :--- | :--- | :--- |
| `domain` | Ürünler, sepet, kullanım durumları, depoların arayüzleri. Yalnız Kotlin | Hiçbir şey |
| `core/network`, `core/storage` | Ktor; KSafe | Hiçbir şey |
| `core/analytics` | Neyin ölçülebileceği ve arkasında Pantrix'in SDK'sı | Hiçbir şey |
| `core/photo` | Native çökme senaryosu için C ile tek bir işlev | Hiçbir şey |
| `data` | Depoların kendisi: sunucu ve arkasında cihazdaki kopya; deponun mağazada yaptırdıkları | `domain`, ağ, saklama |
| `core/common` | MVI'ın temeli | `domain` |
| `core/designsystem` | Pantrix UI'ın bir ön ayarı olarak Raf'ın görünümü, raf, ekranların ortak parçaları, önizleme pencereleri | `domain`, Pantrix UI |
| `core/navigation` | Nerelere gidilebileceği ve her sayfanın adresi | `domain` |
| `feature/…` | Bir ekran: sözleşmesi, görünüm modeli, sayfası ve çizimi | `domain` ve `core`; başka bir özelliği asla |
| `core/testing` | Testlerin neyle yazıldığı | Onu yalnız testler görür |
| `app/shared` | Birleştirir: `di/` her arayüzün arkasındakini bağlar, `shell/`'de çubuklar ve gezinme var | Hepsini |
| `app/androidApp`, `iosApp`, `desktopApp`, `webApp` | Her platformda bir pencere, başka bir şey değil | `app/shared` |
| `backend` | Mağazanın sunucusu, ayrı bir Gradle derlemesi: uygulamayla hiçbir modülü paylaşmaz, yalnız kendi klasöründen derlenir | Hiçbir şey |

`build-plugins`'te her modül türü için bir eklenti var; böylece modülün kendi betiği yalnız neye gerek duyduğunu söyler.

- **MVI, Raf'ın öteki projelerindeki gibi.** Bir ekranın `State`, `Action` ve `Effect`'i olan bir `…Contract`'ı vardır.
  `…ViewModel`'i, `core/common`'daki `MviViewModel`'dir: her eylem ona söylenir, o da durumu değiştirir ya da bir etki
  gönderir. `…Page` ikisini `MviScreen` ile bağlar, `…Screen` bir durumu çizer, başka bir şey yapmaz.
- **Bir sayfanın klasörü** `pages/<sayfa>/`: kökünde sözleşme, görünüm modeli ve sayfa, `views/`'da önizlemeleriyle ekran,
  `views/components/`'ta parçaları.
- **Cihazdaki kopya.** Sunucuya ulaşılamadığında (bağlantı yok, zamanında yanıt yok, çok fazla istek, kesinti) yerine son
  yanıt geçer ve sayfa bunu söyler. Sunucu bir hatayla yanıt verirse hata gösterilir.
- **Ödeme bir provadır.** Banka, adını taşıdığı durumla yanıt veren bir adrestir: `http/200` evet, `http/402` hayır der.
  Kart formu, ödeme kuruluşlarının test için yayımladığı numaralardan başkasını almaz; karttan geriye son dört rakamı ve
  ayı saklanır. Reddedilen kart `4000 0000 0000 9995`. Ödeme bir kez gönderilir; yanıtı gelmeyen ödeme, cihazdan hiç
  çıkmayandan ayrılır.
- **Arama.** Sunucuya uygulamanın dilinde sorulur, mağazanın kendi adlarına da bakılır: DummyJSON yalnız İngilizcelerini
  bilir, hiçbir sunucu da `Narenciye sıkacağı`'nı `sikacagi` diye bulmaz. Gösterilen her zaman mağazanın 35 ürünüdür. Neyin
  çok satıldığını DummyJSON söylemez: "Çok satan" mağazanın kendi sırasıdır, `products.json`'daki `popular`.
- **Giriş.** DummyJSON'ın örnek müşterilerinden dördü. Uygulamanın içinde parola yoktur: örnek müşterininki gerektiği anda
  hesapla birlikte sunucudan gelir ve hiçbir yerde saklanmaz. Sunucunun anahtarları şifrelidir; şifreleyen anahtar
  Android'in Keystore'unda, Apple'ın Keychain'inde, bilgisayarın kendi kasasında ya da tarayıcının hiçbir betiğe vermediği
  yerdedir. Süreleri dolunca yenilenirler. Her müşterinin cihazda kendi sepeti ve siparişleri vardır; misafirin sepete
  koyduğu, kim girerse onunla gider.
- **Dil** hemen değişir. Android 13'ten sonra ve iOS'ta sistemin uygulama için tuttuğu dildir, sistem ayarlarında da
  görünür; başka yerde uygulama kendisi tutar. Açık mı koyu mu olduğu da hiçbir şey çizilmeden önce bilinir.
- **Siparişin yolunu** saat söyler, çünkü örnek bir mağazanın siparişini kimse getirmez: yarım saatte raftan çıkar, gününün
  sabahı dağıtıma çıkar, öğleden sonra kapıdadır. Saatler cihazda nasılsa öyle, 12 ya da 24 üzerinden yazılır.
- **Depo.** Neyin ters gideceği orada kurulur ve mağazada, kendi yerinde olur. Ekranların bundan haberi yoktur: her
  senaryonun `StagedScenarios.kt`'de bir türü vardır; ya sunucudan isteneni değiştirir ya da mağaza bir yere geldiğini
  `Stage`'e söyleyince orada iş görür. Sunucunun hataları gerçektir, DummyJSON'un kendi `?delay=` ve `/http/`'si. Yeni
  bir senaryo orada yeni bir tür, `Scenario`'da bir satır ve sözleridir. Kurulan, sonraki açılışta da kuruludur; deponun
  düğmesindeki nokta bunu söyler. Depo mağazanın üstünde durur ve tarayıcıda bir adresi vardır: `#stockroom`.
- **Çökme gerçektir.** Uygulamayı kimsenin yakalamadığı bir hata ya da C kodu kapatır: Android'de `libraf_photo`, iOS
  uygulamasında aynı dosya, masaüstünde Java'nın kendi C kodu, tarayıcıda WebAssembly. Tarayıcıda sayfa olduğu yerde
  durur ve yeniden yüklenince mağazanın ilk sayfasından başlar.
- **Cihazda kalanlar.** Müşteri, sepet, son aramalar, haber beklenen ürünler, yazılan adresler, mağazanın bildiği kartlar ve
  siparişler. Aramada ve listede ne varsa, Android uygulamayı kapatınca da tarayıcı sayfayı yenileyince de yerinde. Sunucuya
  kimin girdiği, ne arandığı, sepette ve siparişte ne olduğu söylenir, nereye gideceği söylenmez.
- **Cihaz değil, pencere.** Sayfa, içinde durduğu pencereye göre dizilir: dik ve yatay telefon; kapalı, açık, kitap gibi ve
  masada katlanan telefon; tablet; masaüstünün ve tarayıcının penceresi. Yer varsa ödeme, içinde yazılanla birlikte sepetin,
  ürün de listesinin yanında durur.
- **Fare ve klavye.** Basılabilen şey imleç üstündeyken belli olur ve ona Tab ile ulaşılır. Fare listedeki bir ürünün
  üstündeyken ürün oradan sepete konur; en yüksek fiyat ok tuşlarıyla da seçilir.
- **Web'de her sayfanın bir adresi var:** `#product?id=47`. Sayfa orada açılır, yenilenince yerini korur; tarayıcının Geri
  ve İleri'si sayfalar arasında gezer. Uygulama yüklenene kadar görünen düz HTML'dir; Raf'ı açamayan tarayıcıya da bu
  söylenir.
- **Üç dil.** İngilizce, Türkçe ve sağdan sola Arapça. Uygulamanın sözleri her modülün `…Words.kt`'sinde: temanın dilini
  izlerler ve tarayıcıda da ilk andan itibaren oradadırlar. Ürünlerin adları ve sözleri `products.json`'da, örnek müşteriler
  ve adresler `shop.json`'da; ikisi de `data/src/commonMain/composeResources/files/shared`'da. Raf'ın projelerinde aynı
  dosyalardır ve evleri bu projedir.

## Sunucu

| Yol | Ne yanıtlar |
| :--- | :--- |
| `GET /products/category/{category}` | Mağazanın o raftaki ürünleri: `kitchen-accessories` ya da `home-decoration`. `limit`, `skip`, `sortBy`, `order` ve `select` ile |
| `GET /products/search?q=` | `Accept-Language`'daki dilde adı böyle olan ürünleri; yine `limit`, `skip`, `sortBy`, `order` ve `select` ile |
| `GET /products/{id}` | Bir ürün |
| `GET /users/{id}` | Dört örnek müşteriden birini, girdiği parolayla. Parola sunucu başlarken üretilir ve hiçbir yere yazılmaz |
| `POST /auth/login` | Müşteriyi ve iki anahtarı: biri `expiresInMins` boyunca soranın kim olduğunu söyler, öteki yeni bir çift getirir |
| `GET /auth/me` | Bir anahtarın kimin olduğunu |
| `POST /auth/refresh` | Yeni bir anahtar çiftini |
| `PUT /carts/{id}` | Sepetin alacağı hâl. DummyJSON'daki gibi hiçbir şey saklanmaz |
| `POST /carts/add` | Bir sipariş. Hesaplanıp yanıtlanır, saklanmaz |
| `/http/{status}` | Adında yazan durumu: mağazanın bankası ve deponun aramayı düşürdüğü adres. Gönderilen okunmaz ve hiçbir günlüğe girmez |
| Hepsiyle `?delay=` | Aynı yanıtı o kadar milisaniye sonra, en çok 5000 |
| `GET /test` | Ayakta olduğunu |

Mağazanın 35 ürününü bilir, başkasını bilmez; adlarını `Accept-Language`'daki dilde söyler. Nerede dinleyeceğini `RAF_PORT`
ve `RAF_ADDRESS`, tarayıcının hangi adreslerden sorabileceğini `RAF_ORIGINS` söyler: başka bir şey denmedikçe bu
bilgisayarın her portu. En az 32 harflik bir `RAF_SECRET` verilirse (`openssl rand -hex 32`) giriş yapmış kişi, sunucu
yeniden başlayınca da girmiş kalır; bu sır projedeki hiçbir dosyaya yazılmaz. Fotoğraflar DummyJSON'ın kendi adresinden gelir.

## Bir değişikliği denetleme

```bash
scripts/check.sh
```

Üç dildeki sözleri okur; bu klasörün yanında duruyorlarsa Raf iOS ve Raf Android ile ortak olanları karşılaştırır; biçime ve
Pantrix UI'ın kurallarına bakar; sunucuyu sınar; uygulamanın testlerini masaüstünde, iOS simülatöründe ve Chrome'da
çalıştırır; her ekranı saklanan resmiyle karşılaştırır ve uygulamaları derler. `scripts/check.sh --read-only` biçimden sonra
durur. Değişmesi istenen bir resim `./gradlew recordRoborazziJvm` ile yeniden saklanır.

Uygulamanın bütünü `app/maestro` içindeki akışlarla gezilir: bir lamba alınır, bir kart reddedilir, arama yapılır, uygulama
kapanıp açılınca sepetin ve dilin yerinde olduğuna bakılır. Sunucunun açık olması gerekir. Telefonda Maestro çalıştırır;
masaüstünde aynı dosyaları `compose-desktop-e2e` çalıştırır, her birini kendi penceresinde ve kendi ev klasöründe:

```bash
./gradlew :app:desktopApp:desktopE2e
```

```bash
maestro test -e APP_ID=com.pantrixapp.raf.cmp app/maestro
```

`--flow=buy` masaüstünde yalnız birini, `--window=412x915` hepsini telefon düzeninde çalıştırır.

`products.json` ile `shop.json` burada değiştirilir; Raf iOS'taki, Raf Android'deki ve sunucudaki yerlerine
`scripts/copy-to-siblings.py --write` ile kopyalanır. Uygulamanın sürümü hem Gradle hem Xcode için `app/version.xcconfig`'de.

## Lisanslar

Yazı tipleri Bricolage Grotesque, Figtree, Readex Pro ve JetBrains Mono'nun temel harfleri; her biri SIL Open Font License ile.
Lisansları uygulamayla birlikte gider: `core/designsystem/src/commonMain/composeResources/files/licences`. Ürünlerin verisi
DummyJSON'ın, MIT Lisansı ile. Fotoğrafları DummyJSON'ın adresinden gösterilir ve burada tutulmaz, çünkü lisansları belirtilmemiş.

Depodaki Android ve Apple işaretlerinin çizgileri [Simple Icons](https://simpleicons.org)'tan, CC0 1.0; işaretlerin
kendileri sahiplerinindir. Neyin hangi platformda öyle olduğunu söylerler; sahiplerinin Raf'la bir ilgisi olduğunu değil.
Android robotu, Google'ın oluşturup paylaştığı çalışmadan çoğaltılmış ya da değiştirilmiştir ve
[Creative Commons 3.0 Atıf Lisansı](https://creativecommons.org/licenses/by/3.0/)'ndaki koşullarla kullanılır. Android,
Google LLC'nin ticari markasıdır. Apple ve Apple logosu, Apple Inc.'in ABD'de ve başka ülke ve bölgelerde tescilli ticari
markalarıdır.
