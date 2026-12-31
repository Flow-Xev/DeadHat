package app.deadhat.ui.components.shared.quickactions

import androidx.annotation.StringRes
import app.deadhat.data.local.LikedVideoInfo
import app.deadhat.data.local.entity.PlaylistVideoCrossRef
import app.deadhat.data.model.Video
import app.deadhat.player.RemovedQueueEntry

/**
 * A confirmation for the app's snackbar: [text] formatted with [arg], or [plainText] already
 * resolved by a screen, and an [undo] when the action has one.
 */
data class QuickActionMessage(
    @StringRes val text: Int = 0,
    val arg: String? = null,
    val undo: QuickActionUndo? = null,
    val plainText: String? = null,
)

/** How to put an action back. Each carries the state to restore, not the state that was set. */
sealed interface QuickActionUndo {
    data class WatchLater(
        val video: Video,
        val saved: Boolean,
    ) : QuickActionUndo

    data class Subscription(
        val channelId: String,
        val channelName: String,
        val channelThumbnail: String,
        val subscribed: Boolean,
    ) : QuickActionUndo

    data class ChannelBlock(
        val channelId: String,
        val youtubeUndoToken: String? = null,
    ) : QuickActionUndo

    data class PlaylistRemoval(
        val entries: List<PlaylistVideoCrossRef>,
    ) : QuickActionUndo

    /** Likes taken off the Liked videos or Liked music page. */
    data class Unlike(
        val likes: List<LikedVideoInfo>,
    ) : QuickActionUndo

    /** Files moved to the system trash; putting them back needs the system's consent, asked by the host. */
    data class RestoreFromTrash(
        val contentUris: List<String>,
    ) : QuickActionUndo

    /** A video swiped out of the player's queue. */
    data class QueueRemoval(
        val entry: RemovedQueueEntry,
    ) : QuickActionUndo

    /** A download queued because the viewer opened the video. */
    data class AutoDownload(
        val videoId: String,
    ) : QuickActionUndo
}
