package app.deadhat.ui.screens.channel

import android.os.Build
import app.deadhat.BuildConfig
import app.deadhat.innertube.YouTube
import app.deadhat.innertube.models.YouTubeClient
import app.deadhat.innertube.update.effectiveVersion

internal fun buildChannelRequestErrorLog(
    operation: String,
    channelId: String,
    error: Throwable,
    query: String? = null,
): String {
    val locale = YouTube.locale
    return buildString {
        appendLine("FLOW CHANNEL REQUEST ERROR")
        appendLine("Operation: $operation")
        appendLine("App: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
        appendLine("WEB client: ${YouTubeClient.WEB.effectiveVersion}")
        appendLine("Locale: hl=${locale.hl}, gl=${locale.gl}")
        appendLine("Visitor data present: ${!YouTube.visitorData.isNullOrBlank()}")
        appendLine("Channel: $channelId")
        query?.let { appendLine("Query: $it") }
        appendLine()
        append(error.stackTraceToString())
    }
}
