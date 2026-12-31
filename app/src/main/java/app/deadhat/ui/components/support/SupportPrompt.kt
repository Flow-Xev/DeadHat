package app.deadhat.ui.components.support

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Shows the support popup now and then; [enabled] keeps it away from onboarding, the player and PiP. */
@Composable
fun SupportPromptHost(enabled: Boolean) {
    val activity = LocalContext.current as? ComponentActivity ?: return
    val viewModel: SupportPromptViewModel = hiltViewModel(activity)
    val visible by viewModel.visible.collectAsStateWithLifecycle()
    LaunchedEffect(enabled) { if (enabled) viewModel.evaluate() }
    if (!visible) return
    SupportDialog(
        onDismiss = { viewModel.dismiss(dontAskAgain = false) },
        onNeverAgain = { viewModel.dismiss(dontAskAgain = true) },
    )
}
