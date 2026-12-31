package app.deadhat.ui.components.support

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.deadhat.data.local.PlayerPreferences
import app.deadhat.ui.startup.LaunchPrompts
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SHOW_DELAY_MS = 1_500L

/** Decides once per activity whether to ask for support, and records the answer. */
@HiltViewModel
class SupportPromptViewModel
    @Inject
    constructor(
        private val preferences: PlayerPreferences,
        private val prompts: LaunchPrompts,
    ) : ViewModel() {
        private var evaluated = false
        private val _visible = MutableStateFlow(false)
        val visible: StateFlow<Boolean> = _visible.asStateFlow()

        fun evaluate() {
            if (evaluated) return
            evaluated = true
            viewModelScope.launch {
                delay(SHOW_DELAY_MS)
                if (!prompts.supportMayShow()) return@launch
                val now = System.currentTimeMillis()
                val decision =
                    SupportSchedule.decide(
                        nowMs = now,
                        firstLaunchMs = preferences.supportFirstLaunchTime.first(),
                        lastShownMs = preferences.supportPromptLastShownTime.first(),
                        disabled = preferences.supportPromptDisabled.first(),
                    )
                when (decision) {
                    SupportDecision.START_GRACE -> {
                        preferences.setSupportFirstLaunchTime(now)
                    }

                    SupportDecision.SHOW -> {
                        preferences.setSupportPromptShown(now)
                        _visible.value = true
                    }

                    SupportDecision.WAIT -> {
                        Unit
                    }
                }
            }
        }

        fun dismiss(dontAskAgain: Boolean) {
            _visible.value = false
            if (dontAskAgain) viewModelScope.launch { preferences.setSupportPromptDisabled(true) }
        }
    }
