package app.deadhat.ui.components.layout.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import app.deadhat.R
import app.deadhat.data.local.DEFAULT_NAV_TAB_ORDER

/**
 * A root destination of the app's primary navigation.
 *
 * [id] is what `navTabOrder` and `defaultNavTabIndex` persist, so it must never be renumbered.
 */
enum class DeadHatTab(
    val id: Int,
    val route: String,
    @StringRes val labelRes: Int,
) {
    Home(0, "home", R.string.nav_home),
    Shorts(1, "shorts", R.string.nav_shorts),
    Music(2, "music", R.string.nav_music),
    Subscriptions(3, "subscriptions", R.string.nav_subs),
    Library(4, "library", R.string.nav_library),
    Search(5, "search", R.string.nav_search),
    Explore(6, "categories", R.string.nav_explore),
    ;

    companion object {
        fun fromId(id: Int): DeadHatTab? = entries.firstOrNull { it.id == id }
    }
}

@Composable
fun DeadHatTab.icon(selected: Boolean): ImageVector =
    when (this) {
        DeadHatTab.Home -> ImageVector.vectorResource(if (selected) R.drawable.ic_nav_home_filled else R.drawable.ic_nav_home)
        DeadHatTab.Shorts -> ImageVector.vectorResource(if (selected) R.drawable.ic_shorts_filled else R.drawable.ic_shorts)
        DeadHatTab.Music -> if (selected) Icons.Filled.MusicNote else Icons.Outlined.MusicNote
        DeadHatTab.Subscriptions -> if (selected) Icons.Filled.Subscriptions else Icons.Outlined.Subscriptions
        DeadHatTab.Library -> if (selected) Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary
        DeadHatTab.Search -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
        DeadHatTab.Explore -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    }

data class NavigationVisibility(
    val home: Boolean = true,
    val shorts: Boolean = true,
    val music: Boolean = true,
    val search: Boolean = false,
    val categories: Boolean = false,
)

/**
 * The tabs to show, in the user's order. Subscriptions and Library cannot be hidden: every root
 * destination carries Notifications and Settings in its top bar, so one must always exist.
 */
fun visibleDeadHatTabs(
    order: List<Int>,
    visibility: NavigationVisibility,
): List<DeadHatTab> {
    val enabled =
        buildSet {
            if (visibility.home) add(DeadHatTab.Home)
            if (visibility.shorts) add(DeadHatTab.Shorts)
            if (visibility.music) add(DeadHatTab.Music)
            add(DeadHatTab.Subscriptions)
            add(DeadHatTab.Library)
            if (visibility.search) add(DeadHatTab.Search)
            if (visibility.categories) add(DeadHatTab.Explore)
        }
    return (order + DEFAULT_NAV_TAB_ORDER)
        .distinct()
        .mapNotNull(DeadHatTab::fromId)
        .filter(enabled::contains)
}

fun resolveDefaultDeadHatTab(
    preferredId: Int,
    order: List<Int>,
    visibility: NavigationVisibility,
): DeadHatTab {
    val visible = visibleDeadHatTabs(order, visibility)
    return visible.firstOrNull { it.id == preferredId } ?: visible.first()
}
