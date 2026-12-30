# What Raf found in Pantrix UI Compose Multiplatform

What falls short in a Pantrix component Raf uses: of the drawing, or of its own documents. Each is fixed in the library
(`~/AndroidStudioProjects/pantrix-ui-cmp`), under its own rules and with the owner's yes. Until then Raf shows the nearest
thing the library has, and a comment there names the finding by its number. It goes as the fix lands. A closed finding is
dated here with the version that brought the fix, and never deleted.

A component the library does not have at all is no finding: Raf builds it in `core/designsystem` from Pantrix's parts.
Nor is what Raf can solve itself, with a component's own parameters and slots or a part beside it: it is solved at once.

All were read in the sources of the release Raf uses, 1.1.0, on 2026-12-30. The first six carry the numbers they have in
Raf Android, whose library has the same names: a fix is one for both.

| # | Component | What the drawing asks for | What there is in 1.1.0 | Meanwhile | State |
| ---: | :--- | :--- | :--- | :--- | :--- |
| 1 | `PantrixNavigationBar` | On a folding phone on a table the bar is wide: each place's name stands beside its icon, in a pill of 48 round both, and the places stand together in the middle, 12 apart | The name is under the icon, and each place has an equal share of the width. `NavigationBarStyle` says nothing otherwise, and has no `indicatorHoldsLabel` as `NavigationRailStyle` has | The bar of a phone, across the whole width | Open |
| 2 | `PantrixSidebar` | The rows stand 4 apart | They lie one on another. `SidebarStyle` has a row's height, and nothing for the room between two, which is `itemSpacing` in `NavigationRailStyle` | No gap | Open |
| 3 | `PantrixNavigationBar`, `PantrixNavigationRail` | A count stands on the icon's corner: its top 7 over the icon's in the bar, 9 in the rail | The count's top is level with the icon's (`levelWithTheTop` in `NavigationDestination.kt`), and it covers more of the icon. Neither `ItemBadge` nor the styles have a place for it | The count where the library has it | Open |
| 4 | `PantrixSnackbarHost` | An icon of what was done before the words, which are semibold, and a button on a ground of its own | `show` takes no icon, and `SnackbarStyle` and `SnackbarColors` have no place for any of it | The words and the button as the library draws them | Open |
| 5 | `PantrixFilledTextField` | What is wrong stands 6 under the box and 16 in, semibold | `FilledTextFieldStyle` has the typed text's role and weight, and nothing for the words under the box | The library's: from the box's edge, in its own type | Open |
| 6 | `PantrixDialog` | 24 inside its edges, 20 and 8 between its parts | `DialogStyle` has its widths, its icon and its shape, and no padding and no gap | The library's | Open |
| 7 | `PantrixSidebar` | A row's ground begins 16 from the sidebar's edge, and its icon 14 further in | `horizontalPadding` is the one number for both | 15 for both, so that the icons stand where they are drawn | Open |
| 8 | `PantrixSidebar` | A row under the pointer lies on the page's ground, and its name is in the ink of the text | The row is filled with a share of its content's colour, and the name stays as it is. `SidebarColors` has nothing for it | The library's | Open |
| 9 | `PantrixSidebar` | No line over the stockroom at the foot | A line is drawn over `footerItems` whatever the style says: `headerDivider` is the header's alone | The line in no colour at all, which takes the one over the footer with it: that one is drawn, and comes with the customer's name | Open |
| 10 | `PantrixBadge` | The number in a count weighs 800 | It is written in the theme's `caption`. `BadgeStyle` has no weight | `HeavyCounts` puts a theme of its own round the bars | Open |
| 11 | `PantrixCard` | Its document: `contentDescription` is "what a screen reader says for the card" | So it is on Android. On iOS Compose puts the texts in the card behind it, and VoiceOver says a product's name and price twice. Seen in a simulator's accessibility tree | A bay hides its words from the screen reader, which has them from the card | Open |
| 12 | `PantrixSheet` | At the side its title and its close button stand 24 from the top, as far as from its edges (DuoAcikFiltre, TabletFiltre) | They stand 16 from the top. `SheetStyle` has `horizontalPadding`, and nothing for the room over the title | The library's | Open |
