package app.deadhat.innertube.models.body

import app.deadhat.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class UpdateCommentBody(
    val context: Context,
    val commentText: String,
    val updateCommentParams: String,
)

@Serializable
data class CommentActionBody(
    val context: Context,
    val actions: List<String>,
)
