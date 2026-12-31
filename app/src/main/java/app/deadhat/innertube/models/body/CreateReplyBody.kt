package app.deadhat.innertube.models.body

import app.deadhat.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class CreateReplyBody(
    val context: Context,
    val commentText: String,
    val createReplyParams: String? = null,
)
