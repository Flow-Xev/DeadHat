package app.deadhat.innertube.models.body

import app.deadhat.innertube.models.Context
import kotlinx.serialization.Serializable

/** A request that carries nothing but the client context: account lists, history pause/resume/clear. */
@Serializable
data class AccountContextBody(
    val context: Context,
)
