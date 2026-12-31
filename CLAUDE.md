# Raf CMP

The Compose Multiplatform one of Raf's three sample shops: Android, iOS, the desktop and the web from one code, and a small
backend of its own. `README.md` says what it is, how it is built and what is written so far; the plan and the reasons are
in the console's repository, `docs/plans/sdk-demo`, and the drawing is on the design canvas it names. Raf Android,
`~/AndroidStudioProjects/pantrix-raf-android`, is the nearest: a screen here is its counterpart, and Raf iOS,
`~/AndroidStudioProjects/pantrix-raf-ios`, has every screen written.

## How I want you to work

You are my eyes on the code. If something catches your attention while reading code or logs — a bug, a risk, a smell,
something surprising — flag it, even if it is unrelated to the task at hand. I will never see it unless you tell me.

- **Something small inside the work at hand** is fixed at once. Anything outside it goes into `docs/OPEN_ITEMS.md` and
  gets a line in the report. A closed item is ticked and dated there, never deleted.
- **When the owner only asks a question, answer it;** do not start work.
- **One step at a time.** What was asked is done, handed over, and that is where it stops: the next screen or step
  begins when the owner says so. An answer to one half of a question is no yes to its other half.
- **Quiet output.** Every tool result is read again on every later turn, so it is kept short: Gradle runs with `-q` and
  prints what failed, a page is read as text before a picture is taken of it, and a picture is a small one.
- **Never `./gradlew --stop`:** it stops the IDE's daemon too. Stop only the emulators, simulators, containers and servers
  you started.

## The owner's rules

- **The owner commits.** Never a git command that writes; read-only git is fine. Every development ends with the
  `commit` skill's proposal (`.claude/skills/commit`), unasked: one line, `[TYPE][Summary]`, and the new files to add.
- **Reports to the owner in Turkish.** Code, comments and commit messages in English; the readme in both.
- **The design leads.** A screen is written from its board, every part and state in each window the board draws, and its
  render is laid beside it, part by part, before it is handed over. The design is not changed for the library.
- **Shared with Raf iOS and Raf Android:** the automation tags, the events' names, the words, and `products.json` and
  `shop.json`, whose home is this project. A change to one of them is a change to the three.
  `scripts/compare-siblings.py` reads them beside each other. The siblings themselves are only read from here;
  `scripts/copy-to-siblings.py --write`, which copies the two files there, is the owner's to run.
- **The backend and the app share no module.** Everything of the backend is under `backend/`, a Gradle build of its own
  with its own versions. The two speak over HTTP alone. Its paths and its answers are DummyJSON's, so that DummyJSON can
  stand in for it by the address alone: one that DummyJSON does not have is asked of the owner first.
- **No key, no password, no real person's data.** The customers are DummyJSON's samples, and a card is a test card. The
  token for GitHub Packages is in `~/.gradle/gradle.properties`: it is never printed and never written here.
- **No photo of a product in the repository.** Tests and previews draw a stand-in, `PhotoSource.Drawn`.
- **The stack is the owner's.** A library is added or taken away on their word.

## Findings

- **In Pantrix UI:** `docs/PANTRIX_FINDINGS.md` and the report. A finding is a Pantrix component Raf uses that falls short
  of the drawing or of its own documents: a role, a slot, a size, a behaviour, a bug.
  - **What Raf can solve itself, it solves at once,** without asking: with the component's own parameters, slots and
    styles, or a part of Raf's own beside it. It is written in `core/designsystem`, once, and is no finding.
  - **What is wrong or missing in the library is fixed there** (`~/AndroidStudioProjects/pantrix-ui-cmp`), under its own
    rules, with the owner's yes. It is never a workaround hidden here: what Raf shows meanwhile names the finding in a
    comment, and goes as the fix lands.
- **A component the library does not have at all** is no finding. Raf builds it once, in `core/designsystem`, from
  Pantrix's parts, as the shelf is.
- **In Pantrix's SDKs:** `docs/SDK_FINDINGS.md` of the Kotlin Multiplatform SDK
  (`~/MyProjects/pantrix-all/projects/sdk/kmp/pantrix-sdk-kmp`) and the report, never `docs/OPEN_ITEMS.md`. Read their
  sources to learn what they send, never the data in the console.

## Writing a screen

- A screen is written with the skill `pantrix-ui` (`.claude/skills`): the library's components, parameters and rules. No
  name or parameter is guessed. It is the skill of the version in `gradle/libs.versions.toml`, out of that release's zip:
  as the version moves, so does the skill.
- **MVI, as in the console:** `pages/<page>/` holds the `…Contract` (`State`, `Action`, `Effect`), the `…ViewModel` (a
  `MviViewModel`) and the `…Page` (`MviScreen`); `views/` the `…Screen`, which draws a state alone, its `…Arrangement`,
  its `…Previews` and its `…Sample`; `views/components/` its parts.
- **The owner looks at the screens in Android Studio's previews.** They are in `commonMain`, with a `…Sample` that names
  every state: one preview for each state, light and dark, one for each of the other languages, and "Windows" for each of
  the boards' windows, the desktop's and the web's too, with `RafPreview` and `BoardWindow`. The whole app with its bars is
  in `app/shared/…/shell/AppPreviews.kt`. The shrinkers take them out of what is handed out.
- A view model's constructor starts nothing: what the screen begins with is in `onStart`, and what is done on coming back
  in `onReturn`. The state is changed by `setState` alone. What is loaded is a `LoadState` filled by `load`, a flow is
  followed by `observe`, other work goes through `launchLatest`.
- Closing a page cancels its work. What must be finished all the same, such as writing the cart, is finished in the
  repository.
- The window chooses the layout, never the platform, in one `…Arrangement` for each screen, which a test reads. Inside a
  pane of Pantrix's, `PantrixTheme.window` is the pane.
- A page reads the bars' room itself, with `insideBars`: a picture goes behind the status bar. A pane takes the room of the
  sides it reaches and of no other: an iPhone Duo keeps a strip at one side. Beside its column a page ends where the column
  does, with `narrowEnd` and `narrowFoot`.
- What a page is to find again after Android ended the app, or a browser loaded it anew, it writes into its `PageMemory`.
- Every page has an address, in `core/navigation/Addresses.kt`: the web opens it there, and Back and Forward go by it.
- Words are Kotlin, each module's `…Words.kt`: an interface, and an object for English, Turkish and Arabic. They follow the
  theme's language and are there at the first moment in a browser, which Compose's `strings.xml` are not. A number in them
  is written by `PantrixTheme.strings`, so that Arabic has its own digits.
- Colours, type, gaps and corners come from the theme, `PantrixTheme.raf` for what no role stands for.
- A module comes with the first thing that is in it. A feature sees `domain` and `core`, never another feature.
- What only one platform can do is an `expect` in `app/shared` or `core`, as small as can be. No `if` on the platform
  stands in a screen.

## Tests

- Tests of what is drawn stand in `skikoTest`, which the desktop, iOS and both browsers run, and the pictures in `jvmTest`.
  Android's own drawing is seen on an emulator.
- What a browser alone has is tested in `webTest`.
- A name in backticks has no comma in a test that iOS runs, and one in `skikoTest` is written_like_this.
- A test of `skikoTest` gives back what `screenTest` gave it: a browser waits for that. One with a body in braces says
  `: TestResult`, which the desktop would not miss.
- Mocks are Mokkery's.

## Checks

`scripts/check.sh`, a few minutes, and `scripts/check.sh --read-only`, under a minute. Say what ran, on what, and what did
not.

A new endpoint, or a type that is read out of JSON, is tried in the release build on an emulator as well: R8 takes away
what no test sees missing. `./gradlew :app:androidApp:assembleRelease -Praf.server=https://dummyjson.com` leaves an unsigned
app; a copy signed with the debug key goes on an emulator. The backend's answers are laid beside DummyJSON's live ones.
