package app.deadhat.ai

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Gives the Compose shell the app-wide [DeadHatAiController]. The chat itself outlives this ViewModel. */
@HiltViewModel
class DeadHatAiViewModel
    @Inject
    constructor(
        val controller: DeadHatAiController,
    ) : ViewModel()
