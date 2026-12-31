package app.deadhat.ui.screens.settings.index

import app.deadhat.R
import app.deadhat.ui.components.settings.SettingEntry
import app.deadhat.ui.components.settings.SettingsDestination
import app.deadhat.widget.core.DeadHatWidgetEntry
import app.deadhat.widget.core.DeadHatWidgets

internal object WidgetsIndex {
    fun entryFor(widget: DeadHatWidgetEntry) =
        SettingEntry(
            key = "widgets.${widget.id}",
            title = widget.label,
            summary = widget.description,
            section = R.string.settings_widgets_add_header,
            keywords = R.string.settings_keywords_widgets,
            destination = SettingsDestination.WIDGETS,
        )

    val all = DeadHatWidgets.catalog.map(::entryFor)
}
