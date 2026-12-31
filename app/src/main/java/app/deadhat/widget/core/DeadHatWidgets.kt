package app.deadhat.widget.core

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import app.deadhat.BuildConfig
import app.deadhat.R
import app.deadhat.widget.core.theme.lastWidgetPreviewStamp
import app.deadhat.widget.core.theme.lastWidgetThemeSignature
import app.deadhat.widget.core.theme.widgetThemeSignatureFlow
import app.deadhat.widget.core.theme.writeWidgetPreviewStamp
import app.deadhat.widget.core.theme.writeWidgetThemeSignature
import app.deadhat.widget.downloads.DownloadsWidget
import app.deadhat.widget.downloads.DownloadsWidgetReceiver
import app.deadhat.widget.nowplaying.NowPlayingWidget
import app.deadhat.widget.nowplaying.NowPlayingWidgetReceiver
import app.deadhat.widget.onrepeat.OnRepeatWidget
import app.deadhat.widget.onrepeat.OnRepeatWidgetReceiver
import app.deadhat.widget.playlist.PlaylistWidget
import app.deadhat.widget.playlist.PlaylistWidgetReceiver
import app.deadhat.widget.quickactions.QuickActionsWidget
import app.deadhat.widget.quickactions.QuickActionsWidgetReceiver
import app.deadhat.widget.recent.RecentlyPlayedWidget
import app.deadhat.widget.recent.RecentlyPlayedWidgetReceiver
import app.deadhat.widget.recognize.RecognizeWidget
import app.deadhat.widget.recognize.RecognizeWidgetReceiver
import app.deadhat.widget.turntable.TurntableWidget
import app.deadhat.widget.turntable.TurntableWidgetReceiver
import app.deadhat.widget.week.WeekWidget
import app.deadhat.widget.week.WeekWidgetReceiver
import kotlin.reflect.KClass

/** Registry of every DeadHat widget: re-renders them on theme changes, publishes previews, lists them in Settings. */
object DeadHatWidgets {
    /**
     * Re-renders every placed widget whenever the app's palette actually changes.
     *
     * The baseline is persisted rather than positional. Glance turns each `updateAll` into one
     * `SessionWorker` per placed instance, and a session lives about fifty seconds registering a
     * global snapshot write observer that taxes every frame the app draws in that window — so a
     * launch that re-renders widgets for nothing is expensive, and ten to twenty of them was the
     * measured cost of a `drop(1)` that could only ever mean "first value I have seen this
     * process", never "same as last time".
     *
     * Persisting it also closes the opposite hole: a theme change made while this Activity is not
     * alive (the TV appearance settings) used to be swallowed by that same `drop(1)`.
     */
    suspend fun observeThemeChanges(context: Context) {
        val appContext = context.applicationContext
        var lastSignature = appContext.lastWidgetThemeSignature()
        widgetThemeSignatureFlow(appContext).collect { signature ->
            val persisted = signature.persistedForm()
            publishPreviewsIfStale(appContext, persisted)
            if (persisted == lastSignature) return@collect
            lastSignature = persisted
            appContext.writeWidgetThemeSignature(persisted)
            updateAll(appContext)
        }
    }

    suspend fun updateAll(context: Context) {
        catalog.forEach { it.widget().updateAll(context) }
    }

    /**
     * Re-renders the picker previews (Android 15+) after an update or a palette change. The platform
     * rate-limits the call, so it runs once per version and theme, never on every launch.
     */
    private suspend fun publishPreviewsIfStale(
        context: Context,
        themeSignature: String,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        val stamp = "${BuildConfig.VERSION_CODE}|$themeSignature"
        if (context.lastWidgetPreviewStamp() == stamp) return
        val manager = GlanceAppWidgetManager(context)
        val published =
            catalog.all { entry ->
                try {
                    manager.setWidgetPreviews(entry.receiver) == GlanceAppWidgetManager.SET_WIDGET_PREVIEWS_RESULT_SUCCESS
                } catch (e: IllegalArgumentException) {
                    // Some devices (notably certain Android 15/16 builds) reject a correctly
                    // declared Glance receiver as "not a valid AppWidget provider" when the
                    // preview API is invoked. Preview failure must not crash the app.
                    Log.w(TAG, "Widget preview skipped for ${entry.receiver.simpleName}: ${e.message}")
                    true
                }
            }
        Log.i(TAG, "Widget previews published: $published")
        if (published) context.writeWidgetPreviewStamp(stamp)
    }

    private const val TAG = "DeadHatWidgets"

    val catalog: List<DeadHatWidgetEntry> =
        listOf(
            DeadHatWidgetEntry(
                id = "now_playing",
                receiver = NowPlayingWidgetReceiver::class,
                widget = ::NowPlayingWidget,
                label = R.string.widget_now_playing_label,
                description = R.string.widget_now_playing_description,
                icon = R.drawable.ic_widget_music,
            ),
            DeadHatWidgetEntry(
                id = "turntable",
                receiver = TurntableWidgetReceiver::class,
                widget = ::TurntableWidget,
                label = R.string.widget_turntable_label,
                description = R.string.widget_turntable_description,
                icon = R.drawable.ic_music_note,
            ),
            DeadHatWidgetEntry(
                id = "on_repeat",
                receiver = OnRepeatWidgetReceiver::class,
                widget = ::OnRepeatWidget,
                label = R.string.widget_on_repeat_label,
                description = R.string.widget_on_repeat_description,
                icon = R.drawable.ic_repeat,
            ),
            DeadHatWidgetEntry(
                id = "playlist",
                receiver = PlaylistWidgetReceiver::class,
                widget = ::PlaylistWidget,
                label = R.string.widget_playlist_label,
                description = R.string.widget_playlist_description,
                icon = R.drawable.ic_widget_library,
            ),
            DeadHatWidgetEntry(
                id = "week",
                receiver = WeekWidgetReceiver::class,
                widget = ::WeekWidget,
                label = R.string.widget_week_label,
                description = R.string.widget_week_description,
                icon = R.drawable.ic_widget_history,
            ),
            DeadHatWidgetEntry(
                id = "continue_watching",
                receiver = RecentlyPlayedWidgetReceiver::class,
                widget = ::RecentlyPlayedWidget,
                label = R.string.widget_recently_played_label,
                description = R.string.widget_recently_played_description,
                icon = R.drawable.ic_widget_history,
            ),
            DeadHatWidgetEntry(
                id = "downloads",
                receiver = DownloadsWidgetReceiver::class,
                widget = ::DownloadsWidget,
                label = R.string.widget_downloads_label,
                description = R.string.widget_downloads_description,
                icon = R.drawable.ic_widget_download,
            ),
            DeadHatWidgetEntry(
                id = "quick_actions",
                receiver = QuickActionsWidgetReceiver::class,
                widget = ::QuickActionsWidget,
                label = R.string.widget_quick_actions_label,
                description = R.string.widget_quick_actions_description,
                icon = R.drawable.ic_widget_search,
            ),
            DeadHatWidgetEntry(
                id = "recognize",
                receiver = RecognizeWidgetReceiver::class,
                widget = ::RecognizeWidget,
                label = R.string.widget_recognize_label,
                description = R.string.widget_recognize_description,
                icon = R.drawable.ic_widget_mic,
            ),
        )
}

/** One widget as Settings lists it: what to pin, and how to describe it. */
class DeadHatWidgetEntry(
    val id: String,
    val receiver: KClass<out GlanceAppWidgetReceiver>,
    val widget: () -> GlanceAppWidget,
    @StringRes val label: Int,
    @StringRes val description: Int,
    @DrawableRes val icon: Int,
)
