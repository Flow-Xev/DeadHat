package app.deadhat.innertube.models.body

import app.deadhat.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class SubscribeBody(
    val channelIds: List<String>,
    val context: Context,
    // The YouTube TV app always sends this field, empty when no notification level is chosen.
    val params: String? = null,
)
