package app.deadhat.ui.screens.settings.about

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.deadhat.R
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.ui.text.style.TextAlign
import app.deadhat.ui.components.shared.DeadHatLogo
import app.deadhat.ui.components.support.SupportDialog
import app.deadhat.utils.ProjectLinks
import app.deadhat.ui.components.settings.SettingsPage
import app.deadhat.ui.components.settings.nav
import app.deadhat.ui.screens.settings.index.AboutIndex

private enum class AboutDialog { CHANGELOG, DEVICE }

private val LogoSize = 144.dp
private val HeaderPadding = 24.dp
private val HeaderSpacing = 8.dp

/** The app's version, where to find and reach the project, and its licences. */
@Composable
internal fun AboutScreen(
    onBack: (() -> Unit)?,
    highlight: String?,
) {
    val uriHandler = LocalUriHandler.current
    var dialog by rememberSaveable { mutableStateOf<AboutDialog?>(null) }
    var showSupport by rememberSaveable { mutableStateOf(false) }
    val open = { url: String -> runCatching { uriHandler.openUri(url) } }

    SettingsPage(
        title = stringResource(R.string.settings_item_about_deadhat),
        onBack = onBack,
        highlight = highlight,
    ) {
        item("about.header") { AboutHeader() }
        group(key = "about.app", header = R.string.section_app) {
            nav(AboutIndex.changelog, icon = Icons.Outlined.History, showChevron = false, onClick = { dialog = AboutDialog.CHANGELOG })
        }
        group(key = "about.project", header = R.string.section_project) {
            nav(AboutIndex.source, icon = Icons.Outlined.Code, showChevron = false, onClick = { open(ProjectLinks.REPO) })
            nav(AboutIndex.releases, icon = Icons.Outlined.Download, showChevron = false, onClick = { open(ProjectLinks.RELEASES) })
            nav(AboutIndex.issues, icon = Icons.Outlined.BugReport, showChevron = false, onClick = { open(ProjectLinks.ISSUES) })
            nav(AboutIndex.share, icon = Icons.Outlined.FavoriteBorder, showChevron = false, onClick = { showSupport = true })
        }
        group(key = "about.legal", header = R.string.section_legal) {
            nav(AboutIndex.license, icon = Icons.Outlined.Description, showChevron = false, onClick = { open(ProjectLinks.LICENSE) })
            nav(AboutIndex.privacy, icon = Icons.Outlined.Lock, showChevron = false, onClick = { open(ProjectLinks.PRIVACY) })
            nav(AboutIndex.credits, icon = Icons.Outlined.Person, showChevron = false, onClick = { open(ProjectLinks.UPSTREAM) })
        }
        group(key = "about.device", header = R.string.section_device) {
            nav(
                AboutIndex.deviceInfo,
                value = "${Build.MANUFACTURER} ${Build.MODEL}",
                icon = Icons.Outlined.Smartphone,
                showChevron = false,
                onClick = { dialog = AboutDialog.DEVICE },
            )
        }
    }

    if (showSupport) SupportDialog(onDismiss = { showSupport = false })

    when (dialog) {
        AboutDialog.CHANGELOG -> ChangelogSheet(onDismiss = { dialog = null })
        AboutDialog.DEVICE -> DeviceInfoDialog(onDismiss = { dialog = null })
        null -> Unit
    }
}

@Composable
private fun AboutHeader() {
    val context = LocalContext.current
    val unknown = stringResource(R.string.unknown)
    val version =
        remember {
            runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }
                .getOrNull()
                ?.let { it.versionName to it.longVersionCode.toString() }
        }
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = HeaderPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HeaderSpacing),
    ) {
        DeadHatLogo(Modifier.width(LogoSize))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.about_tagline),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.v_version_template, version?.first ?: unknown, version?.second ?: "0"),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
