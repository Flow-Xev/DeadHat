package app.deadhat.widget.core

import android.content.Context
import app.deadhat.widget.core.refresh.WidgetContentSync
import app.deadhat.widget.downloads.DownloadsSource
import app.deadhat.widget.onrepeat.OnRepeatSource
import app.deadhat.widget.playlist.PlaylistWidgetSource
import app.deadhat.widget.recent.RecentlyPlayedSource
import app.deadhat.widget.week.WeekSource
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Glance widgets can't use constructor injection (the framework instantiates them),
 * so Hilt singletons are reached through this entry point.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun recentlyPlayedSource(): RecentlyPlayedSource

    fun downloadsSource(): DownloadsSource

    fun onRepeatSource(): OnRepeatSource

    fun playlistWidgetSource(): PlaylistWidgetSource

    fun weekSource(): WeekSource

    fun widgetContentSync(): WidgetContentSync
}

fun widgetEntryPoint(context: Context): WidgetEntryPoint =
    EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
