package com.pantrixapp.raf.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixapp.raf.core.designsystem.parts.CustomerMark
import com.pantrixapp.raf.core.designsystem.parts.LocalStockroomAlert
import com.pantrixapp.raf.core.designsystem.parts.RafLogo
import com.pantrixapp.raf.core.designsystem.parts.StockroomAlert
import com.pantrixapp.raf.core.designsystem.parts.StockroomButton
import com.pantrixapp.raf.core.designsystem.parts.StockroomCapsule
import com.pantrixapp.raf.core.designsystem.parts.color
import com.pantrixapp.raf.core.designsystem.theme.RafIcons
import com.pantrixapp.raf.core.designsystem.theme.heavier
import com.pantrixapp.raf.core.designsystem.theme.raf
import com.pantrixapp.raf.core.designsystem.theme.strongBody
import com.pantrixapp.raf.core.designsystem.theme.strongFootnote
import com.pantrixapp.raf.core.designsystem.theme.type
import com.pantrixapp.raf.core.navigation.Place
import com.pantrixapp.raf.core.navigation.Route
import com.pantrixapp.raf.core.navigation.Router
import com.pantrixapp.raf.domain.Customer
import com.pantrixui.components.elements.badge.BadgeColors
import com.pantrixui.components.elements.badge.ItemBadge
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.navigation.common.NavigationColors
import com.pantrixui.components.navigation.common.NavigationIndicator
import com.pantrixui.components.navigation.common.NavigationItem
import com.pantrixui.components.navigation.common.NavigationLabels
import com.pantrixui.components.navigation.navigationbar.NavigationBarOrientation
import com.pantrixui.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.components.navigation.sidebar.SidebarColors
import com.pantrixui.components.navigation.sidebar.SidebarGroup
import com.pantrixui.components.navigation.sidebar.SidebarItem
import com.pantrixui.foundation.adaptive.isShort
import com.pantrixui.foundation.theme.PantrixTheme

/**
 * The places along the bottom of a narrow window, and under the pages of a phone on a table.
 *
 * Pantrix UI finding 1: on a table the names stand beside the icons in the drawing, and under them here.
 */
@Composable
internal fun AppBar(router: Router, cartCount: Int, insets: PaddingValues) {
    PantrixNavigationBar(
        items = navigationItems(cartCount),
        selected = router.markedPlace.key,
        onSelect = router::select,
        labelStyle = labelStyle(),
        colors = navigationColors(),
        insets = insets,
        tagKey = MAIN
    )
}

/**
 * The places in the column an iPhone Duo keeps at the side of its outer screen, by their icons alone, with the
 * stockroom over them.
 */
@Composable
internal fun AppColumn(router: Router, cartCount: Int) {
    Column(
        Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StockroomCapsule({ router.open(Route.Stockroom) })
        PantrixNavigationBar(
            items = navigationItems(cartCount),
            selected = router.markedPlace.key,
            onSelect = router::select,
            orientation = NavigationBarOrientation.Vertical,
            style = NavigationBarStyle(
                indicator = NavigationIndicator.Pill,
                indicatorHeight = 44.dp,
                uprightIndicatorWidth = 44.dp
            ),
            colors = navigationColors(),
            tagKey = MAIN
        )
    }
}

/** What the places' names are written in. The counts beside them are heavier. */
@Composable
@ReadOnlyComposable
private fun labelStyle() = type.caption.copy(fontWeight = FontWeight.SemiBold)

/** The places at the side of a wider window: with their names beside the icons where there is room for them. */
@Composable
internal fun AppSide(router: Router, state: AppState, insets: PaddingValues) {
    val window = PantrixTheme.window
    if (window.size.width >= SidebarFrom && !window.isShort) {
        Sidebar(router, state, insets)
    } else {
        Rail(router, state.cartCount, insets, isShort = window.isShort)
    }
}

@Composable
private fun Rail(router: Router, cartCount: Int, insets: PaddingValues, isShort: Boolean) {
    PantrixNavigationRail(
        items = navigationItems(cartCount),
        selected = router.markedPlace.key,
        onSelect = router::select,
        labelStyle = labelStyle(),
        style = if (isShort) shortRail(insets) else null,
        colors = navigationColors(),
        header = if (isShort) null else ({ RafLogo(height = 26.dp) }),
        insets = insets,
        // Drawn 18 from the foot, where the logo is 22 from the top. One number stands for both.
        footer = if (isShort) {
            null
        } else {
            (
                {
                    StockroomButton({ router.open(Route.Stockroom) }, Modifier.offset(y = 4.dp))
                }
            )
        },
        alignment = if (isShort) Alignment.CenterVertically else Alignment.Top,
        labels = if (isShort) NavigationLabels.Never else NavigationLabels.Always,
        tagKey = MAIN
    )
}

/** Pantrix UI finding 2: the rows stand 4 apart in the drawing, and one on another here. */
@Composable
private fun Sidebar(router: Router, state: AppState, insets: PaddingValues) {
    var expanded by rememberSaveable { mutableStateOf(emptySet<String>()) }
    val marked = router.markedPlace
    val line = PantrixTheme.colors.divider
    PantrixSidebar(
        groups = listOf(
            SidebarGroup(
                Place.entries.map {
                    val icon = if (it == marked) it.chosenIcon else it.icon
                    SidebarItem(it.key, it.title(), icon, badge = badgeOf(it, state.cartCount))
                }
            )
        ),
        selected = marked.key,
        onSelect = router::select,
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.drawWithContent {
            drawContent()
            // What parts it from the page, as the rail has a line of its own.
            val end = if (layoutDirection == LayoutDirection.Ltr) size.width - 1.dp.toPx() else 0f
            drawRect(line, topLeft = Offset(end, 0f), size = Size(1.dp.toPx(), size.height))
        },
        adaptive = false,
        colors = SidebarColors(
            container = PantrixTheme.colors.surface,
            content = PantrixTheme.colors.textSecondary,
            selectedContainer = PantrixTheme.colors.neutral.container,
            selectedContent = PantrixTheme.colors.primary.color,
            // The library's line lies over the stockroom, and the drawing's under it, over the customer: Pantrix UI
            // finding 9.
            divider = Color.Transparent
        ),
        header = { RafLogo(Modifier.padding(start = 28.dp, top = 26.dp, bottom = 18.dp), height = 34.dp) },
        // The stockroom is no place of its own: it opens over the one that is open.
        footerItems = listOf(
            SidebarItem(
                STOCKROOM,
                appWords.current.stockroom,
                RafIcons.Sliders,
                badge = LocalStockroomAlert.current?.let { alertBadge(it) }
            )
        ),
        footer = state.customer?.let { customer -> { SignedIn(customer) } },
        insets = insets,
        textStyle = type.strongBody,
        tagKey = MAIN
    )
}

/** Who is in the shop, at the foot of the places. */
@Composable
private fun SignedIn(customer: Customer) {
    // The library's own line would be over the stockroom too: Pantrix UI finding 9.
    PantrixHorizontalDivider(Modifier.padding(horizontal = PantrixTheme.spacing.lg))
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 28.dp, top = 10.dp, end = 28.dp, bottom = 22.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CustomerMark(customer, size = 36.dp)
        Column {
            PantrixText(
                customer.name,
                style = type.strongFootnote,
                color = PantrixTheme.colors.textPrimary,
                maxLines = 1
            )
            PantrixText(
                appWords.current.sampleCustomer,
                style = type.footnote.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

private fun Router.select(key: String) {
    if (key == STOCKROOM) open(Route.Stockroom) else Place.of(key)?.let(::select)
}

@Composable
private fun navigationItems(cartCount: Int): List<NavigationItem> =
    Place.entries.map { NavigationItem(it.key, it.title(), it.icon, it.chosenIcon, badgeOf(it, cartCount)) }

@Composable
private fun badgeOf(place: Place, cartCount: Int): ItemBadge? {
    if (place != Place.Cart || cartCount == 0) return null
    return ItemBadge(
        contentDescription = appWords.current.products(cartCount, PantrixTheme.strings.number(cartCount)),
        count = cartCount.toLong(),
        colors = PantrixTheme.raf.count
    )
}

/** A dot, as on the stockroom's button on a page. */
@Composable
private fun alertBadge(alert: StockroomAlert) = ItemBadge(
    contentDescription = appWords.current.set,
    colors = BadgeColors(container = alert.color, content = PantrixTheme.colors.surface)
)

@Composable
private fun navigationColors() = NavigationColors(
    container = PantrixTheme.colors.surface,
    selectedContainer = PantrixTheme.colors.neutral.container,
    selectedContent = PantrixTheme.colors.primary.color,
    selectedTint = PantrixTheme.colors.primary.color,
    divider = PantrixTheme.colors.divider
)

@Composable
internal fun Place.title(): String = when (this) {
    Place.Discover -> appWords.current.discover
    Place.Search -> appWords.current.search
    Place.Cart -> appWords.current.cart
    Place.Orders -> appWords.current.orders
    Place.Account -> appWords.current.account
}

private val Place.icon: ImageVector
    get() = when (this) {
        Place.Discover -> RafIcons.Home
        Place.Search -> RafIcons.Search
        Place.Cart -> RafIcons.Bag
        Place.Orders -> RafIcons.Box
        Place.Account -> RafIcons.Person
    }

private val ChosenIcons = Place.entries.associateWith { it.icon.heavier() }
private val Place.chosenIcon: ImageVector get() = ChosenIcons.getValue(this)

private const val MAIN = "main"
private const val STOCKROOM = "stockroom"

/** From this width on the places are written beside their icons. */
private val SidebarFrom = 1088.dp

/** The rail of a phone on its side: the icons alone, from its top to its foot. */
@Composable
private fun shortRail(insets: PaddingValues): NavigationRailStyle {
    val count = Place.entries.size
    val height = PantrixTheme.window.size.height - insets.calculateTopPadding() - insets.calculateBottomPadding()
    val left = height - ShortEdge * 2 - ShortItem * count
    return NavigationRailStyle(
        width = 76.dp,
        indicatorWidth = 56.dp,
        indicatorHeight = ShortItem,
        itemMinHeight = ShortItem,
        itemSpacing = (left / (count - 1)).coerceAtLeast(0.dp),
        verticalPadding = ShortEdge
    )
}

private val ShortItem = 52.dp
private val ShortEdge = 12.dp
