package app.deadhat.innertube.models.body

import app.deadhat.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class LikeBody(
    val context: Context,
    val target: Target,
) {
    @Serializable
    sealed class Target {
        @Serializable
        data class VideoTarget(
            val videoId: String,
        ) : Target()

        @Serializable
        data class PlaylistTarget(
            val playlistId: String,
        ) : Target()
    }
}
