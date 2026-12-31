package app.deadhat.ui.screens.settings.index

import app.deadhat.R
import app.deadhat.ui.components.settings.SettingEntry
import app.deadhat.ui.components.settings.SettingsDestination

internal object AboutIndex {
    private val page = SettingsDestination.ABOUT

    private fun entry(
        key: String,
        title: Int,
        section: Int,
        summary: Int? = null,
    ) = SettingEntry(
        key = "about.$key",
        title = title,
        summary = summary,
        section = section,
        keywords = R.string.settings_keywords_about,
        destination = page,
    )

    val changelog = entry("changelog", R.string.about_changelog, R.string.section_app, R.string.whats_new_in_deadhat)
    val source = entry("source", R.string.about_source, R.string.section_project)
    val releases = entry("releases", R.string.about_releases, R.string.section_project)
    val issues = entry("issues", R.string.support_report, R.string.section_project)
    val share = entry("share", R.string.settings_item_support, R.string.section_project)
    val license = entry("license", R.string.about_license, R.string.section_legal)
    val privacy = entry("privacy", R.string.about_privacy, R.string.section_legal)
    val credits = entry("credits", R.string.about_credits, R.string.section_legal)
    val deviceInfo = entry("device_info", R.string.about_device_info, R.string.section_device)

    val all = listOf(changelog, source, releases, issues, share, license, privacy, credits, deviceInfo)
}
