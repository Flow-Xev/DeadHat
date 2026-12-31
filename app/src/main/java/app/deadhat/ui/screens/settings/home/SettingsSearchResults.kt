package app.deadhat.ui.screens.settings.home

import android.content.res.Resources
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.deadhat.BuildConfig
import app.deadhat.R
import app.deadhat.ui.components.settings.SettingEntry
import app.deadhat.ui.components.settings.SettingsDestination
import app.deadhat.ui.components.settings.SettingsListScope
import app.deadhat.ui.components.shared.DeadHatEmptyState
import app.deadhat.ui.components.shared.DeadHatNavRow
import app.deadhat.ui.screens.settings.index.SearchableSetting
import app.deadhat.ui.screens.settings.index.SettingsIndex

private const val BREADCRUMB_SEPARATOR = " › "

/** Every option this build and device can show, with its strings resolved for the current locale. */
@Composable
internal fun rememberSearchableSettings(): List<SearchableSetting> {
    val resources = LocalContext.current.resources
    val configuration = LocalConfiguration.current
    return remember(configuration) {
        SettingsIndex.all
            .filter { it.availability.isAvailable(githubFeatures = BuildConfig.UPDATER_ENABLED, sdk = Build.VERSION.SDK_INT) }
            .map { it.resolve(resources) }
    }
}

private fun SettingEntry.resolve(resources: Resources): SearchableSetting {
    val pageTitles =
        destination.path
            .filter { it != SettingsDestination.HOME }
            .map { resources.getString(it.titleRes) }
    val sectionTitle = section?.let(resources::getString)
    val crumbs = (pageTitles + listOfNotNull(sectionTitle)).ifEmpty { listOf(resources.getString(R.string.settings_title)) }
    return SearchableSetting(
        entry = this,
        title = resources.getString(title),
        summary = summary?.let(resources::getString),
        keywords =
            keywords
                ?.let(resources::getString)
                ?.split(',')
                ?.map(String::trim)
                ?.filter(String::isNotEmpty)
                .orEmpty(),
        breadcrumb = crumbs.joinToString(BREADCRUMB_SEPARATOR),
    )
}

/** The ranked results for a settings search, or an empty state when nothing matches. */
internal fun SettingsListScope.searchResults(
    query: String,
    results: List<SearchableSetting>,
    onResultClick: (SettingEntry) -> Unit,
) {
    if (results.isEmpty()) {
        item("search#empty") {
            DeadHatEmptyState(
                title = stringResource(R.string.settings_search_no_results, query),
                icon = Icons.Outlined.SearchOff,
            )
        }
        return
    }
    group(key = "search#results") {
        results.forEach { result ->
            row(result.entry.key) { shape ->
                DeadHatNavRow(
                    title = result.title,
                    supportingText = result.breadcrumb,
                    onClick = { onResultClick(result.entry) },
                    shape = shape,
                )
            }
        }
    }
}
