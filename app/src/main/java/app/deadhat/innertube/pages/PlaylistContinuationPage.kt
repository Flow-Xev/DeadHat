package app.deadhat.innertube.pages

import app.deadhat.innertube.models.SongItem

data class PlaylistContinuationPage(
    val songs: List<SongItem>,
    val continuation: String?,
)
