# Raf CMP

Türkçesi: [README.tr.md](README.tr.md)

Raf ("shelf" in Turkish and Arabic) is a small home goods shop whose products really stand on shelves. It is a sample
app: whatever is done in it is to be seen in Pantrix Console shortly after, through Pantrix's SDKs. This is the one written
in Compose Multiplatform: one code for Android, iOS, the desktop and the web, and a small backend beside it. Raf iOS and Raf
Android are projects of their own, with the same screens, words, events and tags.

Nothing is sold, and no real card, name or address is asked for.

## Where it stands

| Part | State |
| :--- | :--- |
| Discover, a product, its photo, its reviews and measures, putting it in the cart | Written, on the four platforms |
| The backend, with what these pages ask for | Written |
| The cart, the checkout with its addresses, test cards and the bank's answers, an order that was placed | Written, on the four platforms |
| Search, the list with its orders and its filter, a product beside the list | Written, on the four platforms |
| Signing in as a sample customer, which the cart asks a guest for; the account, with consent, saved cards, language and appearance | Written, on the four platforms |
| The orders, each with its way to the door and what was in it, one beside the others where there is room | Written, on the four platforms |
| The stockroom, where a presenter sets what goes wrong: seven scenarios that happen in the shop, the name to look for in the console, one's own server | Written, on the four platforms. Its button to the SDK's inspector comes with the inspector |
| The question for consent at the first opening | Written. It is asked where there is something to allow: on Android, iOS and the desktop, in a build that has a key |
| Measuring | On Android, iOS and the desktop, with Pantrix's SDK for shared code, once the person allowed it. In a browser the SDK does nothing yet |
| "Report a problem" | Not yet: it comes with the SDK's feedback |

## Before the first build: a token of GitHub's

Pantrix UI comes from GitHub Packages, which asks for a token even to read. Whoever builds this project makes a personal
access token (classic) with the one right `read:packages`, and puts it in `~/.gradle/gradle.properties`, never in the
project:

```properties
GitHubPackagesUsername=<your GitHub name>
GitHubPackagesPassword=<the token>
```

The backend needs none: it is built without Pantrix.

Pantrix's SDK for shared code is not published yet. The versions named in `gradle/libs.versions.toml` end in `-local` and
come out of `~/.m2`, where `scripts/local-package.sh` of the SDK's own repository puts them. The plugin that takes the
desktop app through its flows is there as well: `./gradlew :plugin:publishToMavenLocal` of `compose-desktop-e2e` puts it.

## Running it

JDK 21, Android Studio with AGP 9.5 and Android's SDK 37.2, with its NDK 28.2.13676358 and CMake 3.22.1 for one function
in C, which Gradle fetches where the SDK's licences were accepted; for iOS a Mac with Xcode 27.

The backend first. It listens on `localhost:8190`, to this computer alone:

```bash
./gradlew :backend:app:bootRun
```

or, in Docker:

```bash
docker compose -f backend/compose.yaml up -d --build
```

Then an app:

| App | How | From |
| :--- | :--- | :--- |
| Android | `./gradlew :app:androidApp:installDebug`, on an emulator | Android 11 (API 30) |
| iOS | Open `app/iosApp/iosApp.xcodeproj`, choose "Raf CMP" and a simulator, run | iOS 18 |
| Desktop | `./gradlew :app:desktopApp:run` | macOS, Windows, Linux |
| Web, Wasm | `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`, then `localhost:8191` | A browser with WasmGC |
| Web, JS | `./gradlew :app:webApp:jsBrowserDevelopmentRun`, then `localhost:8192` | Any browser with WebGL 2 |

An iPhone of your own asks for a team to sign with: `DEVELOPMENT_TEAM = …` in `app/iosApp/Configuration/Local.xcconfig`,
which git ignores.

**Another server.** The apps ask this computer unless they are built with an address: `-Praf.server=https://…`. The
backend's paths and answers are [DummyJSON](https://dummyjson.com)'s, a public API of sample data, so that DummyJSON stands
in for it by the address alone:

```bash
./gradlew :app:desktopApp:run -Praf.server=https://dummyjson.com
```

A release build of Android speaks HTTPS alone, and so asks a server that does.

## Measuring

Nothing is measured before the person says yes, and Pantrix's SDK is not even begun. Asked at the first opening, the answer
is changed in the account.

Where the events go stands in two files git ignores, each beside an empty example. Without them the app measures nothing
and does not ask:

| App | File | Example |
| :--- | :--- | :--- |
| Android and the desktop | `local.properties` | `local.example.properties` |
| iOS | `app/iosApp/Configuration/Local.xcconfig` | `Local.example.xcconfig` beside it |

A server that is written in the stockroom takes their place, from the next opening on. Only one on this computer may do
without HTTPS.

| What | How |
| :--- | :--- |
| Pages | `Discover`, `Search`, `Cart`, `Orders`, `Account`, `Catalog`, `Product`, `Reviews`, `Ordered`, `Order`, `SignIn`, `Cards`, `Stockroom`. `Checkout` is never told of |
| Presses | Pantrix UI tells of each by its tag. No button is measured by hand |
| Requests | Those to the shop's server, with passwords, keys and the card's parts masked. The photos' are not |
| Results | `product_viewed`, `add_to_cart`, `checkout_started`, `payment_submitted`, `order_completed` |
| Failures that were dealt with | A card that was turned down, a bank that did not answer, a search the server failed at |

On the desktop the SDK tells of pages, presses and results so far. Requests, failures, crashes and the time the app takes to
open come with a later version of it.

The names are the same in Raf's three projects. A release's crashes can be read once its names are at the console: with a
CI's key in the environment, `PANTRIX_CI_KEY`, the Android build sends R8's mapping and the iOS build its dSYM. Without it
nothing is sent and both are built all the same.

An Android release speaks HTTPS alone. `./gradlew :app:androidApp:installRehearsal` puts the same app on an emulator, shrunk
as it is handed out, that may speak to this computer.

## With what

| About | |
| :--- | :--- |
| Language and tools | Kotlin 2.5.0, AGP 9.5.3, Gradle 9.9.4, JDK 21, NDK 28.2 |
| UI | Compose Multiplatform 1.13.0, Pantrix UI 1.1.0; no Material |
| Navigation and state | Navigation 3 1.2.0, in the browser with navigation3-browser 1.1.0; lifecycle 2.11.0, MVI |
| Dependencies | Koin 4.2.2 |
| Network and photos | Ktor 3.6.3, kotlinx.serialization 1.13.0, coroutines 1.11.0, Coil 3.7.0 |
| Storage | KSafe 3.3.2: files, and a browser's local storage; the keys of a sign-in encrypted by the platform's own vault; no database |
| Backend | Spring Boot 4.2.1, with no database: the catalogue is a file |
| Tests | kotlin.test, Turbine, Mokkery, Ktor's `MockEngine`, Pantrix UI's `testing`, Roborazzi; Maestro and `desktop-e2e` for the whole app |
| Checks | ktlint by kotlinter, detekt with Pantrix UI's rules for an app, Android lint, Kover |

The versions are in `gradle/libs.versions.toml`, and the backend's in its own.

## How it is built

A module for each layer and each part of the shop. A module sees only what stands beside it here, and Gradle holds it to
that.

| Module | What is in it | What it sees |
| :--- | :--- | :--- |
| `domain` | The products, the cart, the use cases, the repositories' interfaces. Kotlin alone | Nothing |
| `core/network`, `core/storage` | Ktor; KSafe | Nothing |
| `core/analytics` | What may be measured, and Pantrix's SDK behind it | Nothing |
| `core/photo` | One function in C, for the scenario of a native crash | Nothing |
| `data` | The repositories: the server, and the device's copy behind it; what the stockroom has happen | `domain`, network, storage |
| `core/common` | The base of MVI | `domain` |
| `core/designsystem` | Raf's look as one preset of Pantrix UI, the shelf, the parts screens share, the previews' windows | `domain`, Pantrix UI |
| `core/navigation` | Where one can go, and the address of each page | `domain` |
| `feature/…` | A screen: its contract, its view model, its page and its drawing | `domain` and `core`; never another feature |
| `core/testing` | What the tests are written with | Tests alone see it |
| `app/shared` | Puts it together: `di/` binds what stands behind each interface, `shell/` has the bars and the navigation | All |
| `app/androidApp`, `iosApp`, `desktopApp`, `webApp` | A window on each platform, and nothing else | `app/shared` |
| `backend` | The shop's server, a Gradle build of its own: it shares no module with the app, and can be built from its folder alone | Nothing |

`build-plugins` has a plugin for each kind of module, so that a module's own script says what it needs and no more.

- **MVI, as in Raf's other projects.** A screen has a `…Contract` with its `State`, `Action` and `Effect`. Its
  `…ViewModel` is a `MviViewModel` of `core/common`: it is told each action, and changes the state or sends an effect. Its
  `…Page` connects the two with `MviScreen`, and its `…Screen` draws a state and nothing else.
- **A page's folder** is `pages/<page>/`: the contract, the view model and the page at its root, the screen with its
  previews in `views/`, its parts in `views/components/`.
- **The device's copy.** Where the server is away (no connection, no answer in time, too many requests, an outage) the
  last answer stands in for it, and the page says so. Where the server answers with a failure, the failure is shown.
- **Paying is a rehearsal.** The bank is an address that answers with the status it names: `http/200` says yes, and
  `http/402` no. The card's form takes the numbers payment providers publish for tests and no other, and what is kept of a
  card is its last four digits and its month. `4000 0000 0000 9995` is the one that is turned down. A payment is sent once:
  one that brought no answer is told apart from one that never left the device.
- **Search.** The server is asked in the app's language, and the shop's own names are looked through as well: DummyJSON
  knows English ones alone, and no server finds `sikacagi` in `Narenciye sıkacağı`. What is shown is always the shop's 35.
  DummyJSON does not say what sells: "Best selling" is an order of the shop's own, `popular` in `products.json`.
- **Signing in.** Four of DummyJSON's sample customers. The app has no password in it: a sample's comes from the server with
  the account as it is needed, and is kept nowhere. The server's keys are encrypted, under a key of Android's Keystore, of
  Apple's Keychain, of the vault of a computer's system, or one of the browser's that no script can take out. They are
  renewed as their hour is over. Each customer has a cart and orders of their own on the device; what a guest put in the
  cart goes along to whoever signs in.
- **The language** changes at once. On Android from 13 on and on iOS it is the one the system keeps for the app, in its
  settings too; elsewhere the app keeps it itself. So does it hold whether it is light or dark, before anything is drawn.
- **An order's way** is told by the clock, since no one brings an order of a sample shop: off the shelf within half an
  hour, out in the morning of its day, and at the door after noon. The hours are counted to 12 or to 24 as the device has
  it.
- **The stockroom.** What goes wrong is set there and happens in the shop, in its own place. The screens know nothing of
  it: a type for each scenario, in `StagedScenarios.kt`, changes what the server is asked, or acts where the shop tells
  the `Stage` it has come to a mark. The server's failures are real ones, by DummyJSON's own `?delay=` and `/http/`. A new
  scenario is a new type there, an entry of `Scenario` and its words. What is set is still set at the next opening, and a
  dot on the stockroom's button says so. It stands over the shop, and has an address in a browser, `#stockroom`.
- **A crash is a real one.** The app closes by an exception nothing catches, or in C: `libraf_photo` on Android, the same
  file in the iOS app, Java's own C code on the desktop, and WebAssembly in a browser, whose page then stands still and
  begins at the shop's first page as it is loaded again.
- **What stays on the device.** The customer, the cart, the last searches, the products that are waited for, the addresses
  that were written, the cards the shop knows and the orders. What stands in the search and in a list is there again after
  Android ended the app and after a browser loaded its page anew. The server is told who signs in, what is looked for and what is in the cart and in an order,
  and never where it goes.
- **The window, not the device.** A page is laid out by the window it is in: a phone upright and on its side, a folding
  phone closed, open, as a book and on a table, a tablet, a desktop's window and a browser's. Where there is room the
  checkout stands beside the cart, with what was written in it, and a product beside its list.
- **Pointer and keyboard.** What is pressed says so under a pointer, and is reached by Tab. With a mouse on a product of a
  list it goes into the cart from there, and the highest price is set with the arrow keys too.
- **On the web every page has an address,** `#product?id=47`: it opens there, keeps its place as it is loaded again, and
  the browser's Back and Forward go through the pages. What stands there before the app has loaded is plain HTML, and a
  browser that cannot open Raf is told so.
- **Three languages.** English, Turkish and Arabic, from the right. The app's words are each module's `…Words.kt`: they
  follow the theme's language, and are there at the first moment in a browser too. The products' names and words are in
  `products.json`, and the sample customers and addresses in `shop.json`, both in
  `data/src/commonMain/composeResources/files/shared`. They are the same files in Raf's projects, and this one is their home.

## The backend

| Path | What it answers |
| :--- | :--- |
| `GET /products/category/{category}` | The shop's products of one: `kitchen-accessories` or `home-decoration`. With `limit`, `skip`, `sortBy`, `order` and `select` |
| `GET /products/search?q=` | The products that are called so in the language of `Accept-Language`, with the same `limit`, `skip`, `sortBy`, `order` and `select` |
| `GET /products/{id}` | One product |
| `GET /users/{id}` | One of the four sample customers, with the password they come in with. It is made as the server begins, and is written nowhere |
| `POST /auth/login` | The customer and two keys: one says who asks, for `expiresInMins`, and the other brings a new pair |
| `GET /auth/me` | Who a key belongs to |
| `POST /auth/refresh` | A new pair of keys |
| `PUT /carts/{id}` | The cart as it would be. Nothing is kept, as at DummyJSON |
| `POST /carts/add` | An order. It is worked out and answered, and not kept |
| `/http/{status}` | The status that is named: the shop's bank, and what the stockroom has a search fail with. What is sent along is not read, and stands in no log |
| `?delay=` with any of them | The same answer so many milliseconds later, up to 5000 |
| `GET /test` | That it is there |

It has the shop's 35 products and no other, and names them in the language of `Accept-Language`. `RAF_PORT` and
`RAF_ADDRESS` say where it listens, and `RAF_ORIGINS` which addresses a browser may ask from: any port of this computer,
unless it is said otherwise. With a `RAF_SECRET` of at least 32 letters, `openssl rand -hex 32`, whoever is signed in stays
so as the server is started again; it is kept in no file of the repository. The photos come from DummyJSON's own address.

## Checking a change

```bash
scripts/check.sh
```

It reads the words in three languages, lays what is shared beside Raf iOS and Raf Android where they stand next to this
folder, reads the format and Pantrix UI's rules, tests the backend, runs the app's tests on the desktop, in an iOS simulator
and in Chrome, lays every screen beside the picture that is kept of it, and builds the apps. `scripts/check.sh --read-only`
stops after the format. A picture that was meant to change is kept anew with `./gradlew recordRoborazziJvm`.

The whole app is taken through the flows in `app/maestro`: a lamp is bought, a card is turned down, something is searched
for, the cart and the language are there again after the app was closed. They need the backend. Maestro runs them on a phone,
and `compose-desktop-e2e` runs the same files on the desktop, each in a window and a home folder of its own:

```bash
./gradlew :app:desktopApp:desktopE2e
```

```bash
maestro test -e APP_ID=com.pantrixapp.raf.cmp app/maestro
```

`--flow=buy` runs one of them on the desktop, and `--window=412x915` all of them in a phone's layout.

`products.json` and `shop.json` are changed here, and copied to where Raf iOS, Raf Android and the backend have them with
`scripts/copy-to-siblings.py --write`. The app's version is in `app/version.xcconfig`, for Gradle and for Xcode.

## Licences

The typefaces are Bricolage Grotesque, Figtree, Readex Pro and the basic letters of JetBrains Mono, each under the SIL
Open Font License, which goes with the app in `core/designsystem/src/commonMain/composeResources/files/licences`. The
products' data is DummyJSON's, under the MIT License. Their photos are shown from DummyJSON's address and are not kept
here, since their licence is not stated.

The outlines of Android's and Apple's marks in the stockroom are from [Simple Icons](https://simpleicons.org), CC0 1.0;
the marks themselves are their owners'. They say what is so on which platform, and not that their owners have anything to
do with Raf. The Android robot is reproduced or modified from work created and shared by Google and used according to
terms described in the [Creative Commons 3.0 Attribution License](https://creativecommons.org/licenses/by/3.0/). Android
is a trademark of Google LLC. Apple and the Apple logo are trademarks of Apple Inc., registered in the U.S. and other
countries and regions.
