# Open items

A closed item is ticked and dated here, and never deleted.

## For the owner to say

- [x] **How Raf's three projects are kept the same.** This project is the home of `products.json` and `shop.json`, and a
  change to them begins here. `scripts/compare-siblings.py` reads the three beside each other: the two files byte for byte,
  and every word and tag this project has. It writes nothing, and the check of each of the three runs it. Closed 2026-12-30
  with the owner's yes.
- [x] What differs between the three is copied by hand. A script of this project could do it for the two files. Closed
  2026-12-31: `scripts/copy-to-siblings.py --write` copies them into Raf iOS, Raf Android and this project's backend, and
  without `--write` says what it would write. The words and the tags are still taken over by hand.
- [ ] The keyboard's mark round a bay is the shop's yellow. The boards have it in the shop's green everywhere (MasaOdak),
  and draw no bay with it: green on the shelf's dark wood cannot be seen.
- [ ] The app is called "Raf CMP" on a phone's home screen, where Raf iOS or Raf Android may stand beside it.
- [ ] The page for a browser that cannot open Raf has the drawing's two buttons, Android and iPhone, left out: there is no
  address yet they could lead to.
- [ ] No backend of Raf's is on the internet yet. A build that is handed out is given its server's address with
  `-Praf.server=https://…`. Without it an app asks this computer.

## Where the boards and the siblings differ

This project follows the board. The first four are in Raf Android's list too. All of it stays as it is, by the owner's word of
2026-12-31: that is the day each was closed on, where it has none of its own.

- [x] In a window with the places in a bar or a rail the way to the cart is not over the picture as well, and a wide
  product page has the search in its place. Raf iOS has both there. The sum in "Now in your cart" is 15, as drawn, and 18
  in Raf iOS.
- [x] "Free delivery over $50" has Arabic digits in Arabic, as the board and every other number have. Raf iOS says 50.
- [x] Raf iOS has no tag where the delivery's row, the photo and its zoom have one here and in Raf Android.
- [x] A phone on its side: YatayUrun has no rows for the delivery and for the reviews. They are kept in all three, since
  nothing else leads to the reviews.
- [x] A wide product page has no row for the delivery (MasaUrun), and shows none here. Both siblings do.
- [x] A folding phone on a table is drawn in a wide window (DuoMasa, FoldMasa). A phone that is folded across its long side
  is upright there, and so are the previews of the three projects. The product's price and its button then stand under each
  other, and not side by side.
- [x] On a table Raf Android keeps the bottom bar's room free in the upper half too, where the bar is not. Here the shelf
  reaches the fold. A tablet on its side is 1180 × 820, as its board is, and 1280 × 800 in Raf Android's previews.

- [x] In a wide window and on a table the checkout has the way back at the start of its steps, and no title: the owner's word
  of 2026-12-30, as in Raf Android. The boards have neither in both, and Raf iOS has both in a wide window.
- [x] On a table the checkout and the page of a placed order have no bar at the foot, as DuoMasaOdeme has none. Raf Android
  shows it there.
- [x] On a table the button stands beside "This page is not measured". The drawing says "This page is not measured, your card
  is masked" there, words none of the three has.
- [x] The rows of what is paid, in the checkout and on the page of a placed order, are 56 high, as drawn. Raf Android has 50.
- [x] A phone on its side and a fold held as a book keep the orders' chips and the way to the filter, which YatayListe,
  DuoKitap and FoldKitap leave out, and the outer screen of a folding phone has the way to the filter, which DuoKapaliListe
  does not. Nothing else would lead there. So it is in the three projects.
- [x] With a mouse on a product of a list it can be put in the cart from there, as MasaListe draws it. Neither sibling has
  it. What it says afterwards, "In your cart" for two seconds, is no board's.
- [x] Under "As the system" the account says "Follows the device", and both siblings "Follows the phone": a computer is none.
- [x] No board draws signing in in a wide window. Here it is one column in the middle of the desktop's and the web's, and two
  halves elsewhere, as in Raf Android.
- [x] In a wide window the orders keep the filter of a phone, which DuoAcikSiparis and MasaSiparis leave out: nothing else
  would tell those on their way from those that came. So it is in the three projects. Closed 2026-12-31 by the owner's word
  of the day before, said in Raf Android: the filter stays, and the two boards are to be made the same.
- [x] An order's number is in JetBrains Mono, as drawn, which a browser needs with the app. Both siblings have the system's
  own typeface there. An hour has a colon in Turkish, 08:42, as the system writes it in the siblings; the boards have a dot.
- [x] The stockroom's button once a server is saved, "Close Raf" as drawn, closes the app on Android and on the desktop. An
  iOS app may not: "Done" there, as in Raf iOS. A browser loads the page again: "Open Raf again".
- [x] Raf iOS has two sentences of a card's faults with their number in them, "it has 16 digits" and the test card's, and
  both siblings have the system write a day. They read the same, and are in the comparison's list of what is known.

## What the siblings do not have yet

Closed here on 2026-12-31, and as it was in Raf iOS and in Raf Android. Each is written in their own code.

- [ ] An order, and the cart it was paid from, are theirs who paid, also where they have signed out before the bank answers.
- [ ] The addresses in a customer's orders are in the language of today.
- [ ] A photo that did not come, and a shelf that is only the device's own, are asked for again while they are on the
  screen.
- [ ] "Tell me when it is back" is kept on the device.
- [ ] In Raf Android alone: the search, the list's order and its filter are there again after Android ended the app; the
  status bar's icons are dark over the product's picture; and the page under another one slides no more, which may leave
  it off its place on a fold that is opened meanwhile.

## Seen, and left for later

- [x] As Android ends the app behind another one, and as a browser's page is loaded anew, the place and the open pages
  come back, and what was searched for, the list's order and its filter do not. The last searches have the first. Closed
  2026-12-31: each page has a `PageMemory`, which is saved with it on Android and in the tab in a browser. A page that is
  opened anew begins anew.
- [x] A photo that did not come while the device was offline stays empty as the connection is back, until its page is
  opened again. Closed 2026-12-31: while it is on the screen it is asked for again after 3 seconds, 6, 12, and at the most
  48.
- [x] "No connection. You see the shelf as it was last" stays as the connection is back, until the page is drawn down or
  come back to. The photos under it come by themselves now, so the two do not agree. It is so on the first page, in a list
  and in the search. Seen 2026-12-31, and closed the same day: while the page is shown the server is asked again, as often
  as for a photo and without the wheel (`AskAgain`). A page that has nothing to show keeps its button.
- [x] A guest pays without signing in. The board that asks who the order is for (SepetGiris) comes with the page one signs in
  on, and so do a cart and orders for each customer. Closed 2026-12-31 with that page: the cart asks a guest in a sheet, and
  beside the cart in the checkout's place.
- [x] The question for consent at the first opening is drawn (Onay) and not written, and no step names it yet. It is of use
  once there is an SDK to be allowed. Until then the consent is off, and is given in the account. So it is in the three
  projects. Closed 2026-12-31 here, with the SDK. Raf iOS and Raf Android have it with theirs.
- [ ] The boards have the list of what is measured over the question (OnayNeler), and draw no way to it from there. The first
  two rows of the question open it. The boards draw the question on a phone alone: in the other windows it goes the way of
  the page to sign in on.
- [ ] "Report a problem" is drawn in the account, and "Write about this order" on an order's page, and neither is there:
  they are the SDK's own feedback, which comes with it. So it is in the three projects.
- [x] Whoever signs out while the bank is still asked has the order placed among a guest's, and not among theirs. What was
  bought stayed in their cart as well. Closed 2026-12-31: both are told whose they are as it is paid.
- [x] The words of a sample customer's first orders are in the language they were first looked at in: their addresses are kept
  with them. Closed 2026-12-31: one of the shop's own addresses is written in the language of today, in every order.
- [x] A server that is started again knows none of the keys it gave before: whoever was signed in is a guest again as the
  account is opened. DummyJSON does not have it so. A secret that outlives the server would have to be handed to it. Closed
  2026-12-31: `RAF_SECRET` is that. Without it the server makes one up each time, as before.
- [x] The app's version is in `gradle.properties` and, for iOS, in `app/iosApp/Configuration/Raf.xcconfig` once more. Closed
  2026-12-31: it is in `app/version.xcconfig` alone, which Xcode includes and Gradle reads.
- [x] "Follow the order" and "Look at your orders" lead to the place of the orders, which is not written yet. Closed
  2026-12-31 with it: "Follow the order" opens the order itself, among the others or beside them.
- [ ] In a browser, Back leaves the checkout without the question that is asked of the page's own way back. Nothing is lost:
  what was written is there again with Forward, until the page is loaded anew.
- [ ] In a browser's tab that was drawn twice a second, behind other windows, digits typed with spaces between them were
  mixed up in the card's number. At full speed none were, in either build. Looked into 2026-12-31 in the sources of Compose
  1.13: it is in any field there. `DomInputStrategy` keeps what is typed until the next frame, and `updateState` writes the
  text of the frame before over the browser's own meanwhile, so that the next letter is told in the wrong place. Raf can
  do nothing about it. It is to be told to JetBrains, on the owner's word.
- [ ] On an open folding phone the page of a placed order is higher than its window: the order's number and what was paid are
  scrolled to. No board draws it there.

- [ ] The account's tests in a browser stop halfway now and then, in either build and with no test that fails: Karma says
  that Chrome crashed. On this computer something also closes every Google Chrome without a window 32 seconds after it was
  opened, by macOS's own way to quit an app; a Chrome made for tests stays open, and the account's tests stopped there as
  well. `scripts/check.sh` runs what did not end once more. The cause was not found. Seen 2026-12-31. With the tests of the
  question for consent the module takes longer than those 32 seconds in JS, so that `scripts/check.sh` takes a Chrome made
  for tests where there is one (2027-01-01): all of them end there.
- [ ] The Arabic of the app's and the products' words was not read by a native speaker. The words are Raf iOS's.
- [ ] A photo's empty room is cut away as far as its shadow, which falls to one side of some products: they stand off the
  middle by half of it. The black mug touches the edge of its picture on a tablet's page. It is one rule in the three
  projects.
- [x] In the dark the status bar's icons are light, and stand over the product's picture, whose colours are light in the
  dark too. No board draws the status bar. Closed 2026-12-31: on Android they are dark over the picture, and light as the
  page is scrolled past it (`LightUnderStatusBar`). iOS 27 chooses them by what is under them. The app opens on iOS 18 too,
  and no version before 27 was at hand to see it on.
- [x] A press on "Tell me when it is back" is kept by the page alone, and is forgotten as it is closed, as in the siblings.
  Closed 2026-12-31: it is kept on the device until the server has the product again. Nobody is told then: nothing is
  drawn for it.
- [x] The customer's name at the foot of a wide window's sidebar is drawn and not there: no one can sign in yet. Closed
  2026-12-31 with the page one signs in on.
- [x] The red dot on the stockroom's button, drawn while something is set to go wrong, comes with the stockroom. Closed
  2026-12-31 with it. In the column of an iPhone Duo and in the sidebar, where no board has it, it is there too.
- [ ] The stockroom's button "Inspector" is drawn and not there: it opens the SDK's own, and comes with it. So it is in the
  three projects.
- [x] The server written in the stockroom is kept, encrypted, and read by nothing yet. `ShopData.server` is what the SDK is
  to be started with. So it is in the three projects. Closed 2026-12-31 here: it takes the place of the one the app was built
  for (`MeasuringTargets`).
- [ ] Pantrix's SDK is named by versions that end in `-local`. They are in this computer's `~/.m2` alone, so that the project
  is built on no other one until they are published.
- [ ] So is the plugin that takes the desktop app through the flows of `app/maestro`, `com.developersancho.desktop-e2e`: it
  is in `~/.m2` alone. It was run on macOS, and on Windows and Linux not yet.
- [x] In a wide window the checkout stands beside the cart, and what is done in it is told as done on `Cart`. The card's
  parts are masked there too. Closed 2027-01-01: once the card's step is come to it is the checkout there as well, and
  nothing is told of it. It is so on a phone that is opened; on the desktop the checkout is a page of its own.
- [ ] Google's and Apple's marks in the stockroom's steps. The readme has what their owners ask to be said. Apple gives no
  licence for its logo without a written agreement: whether they stay is to be said before the app is handed out. They tell
  of Android and iOS alone, as drawn, on the desktop and on the web too.
- [ ] In a browser an app does not close: after a crash its page stands still, and no board draws what is said then. On the
  desktop Compose tells of a crash in a small window of its own, "Error", and the app closes as that is closed. After the
  native crash Java leaves a file where it was started, `hs_err_pid….log`.
- [x] Compose leaves a page off its place that was sliding out as its window changed size and it was called back. An
  iPhone Duo that was opened while an order's page came in had the orders half under the places at the side. Here the
  page under another slides no more, it fades alone. Raf Android slides it in the same way, and was not looked at. Seen
  2026-12-31, and closed with it the same day for this project.
- [x] On the desktop a library prints that it found no SLF4J logger. It is harmless. Closed 2026-12-31: SLF4J is told to
  say nothing below an error.
- [x] The desktop's own window was opened and asked the server, and was not looked at: macOS does not let the tool that
  wrote it see the screen. Its pages are drawn by the tests, in the same Skia. Seen 2026-12-30. Closed 2027-01-01: the app was
  walked from within its own process, from the question for consent to an order and the account, and its window was drawn to
  a picture there. It is as the boards have it.