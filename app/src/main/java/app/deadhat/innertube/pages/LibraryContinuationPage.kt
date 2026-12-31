package app.deadhat.innertube.pages

import app.deadhat.innertube.models.YTItem

data class LibraryContinuationPage(
    val items: List<YTItem>,
    val continuation: String?,
)
