/*
 * DeadHat loading states.
 */

package app.deadhat.ui.components.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Full-surface loading state. Only ever composed while a surface has nothing else to show, so the
 * branded loader runs while it is on screen and leaves the tree with it.
 */
@Composable
fun DeadHatLoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        DeadHatLoader(dimension = 64.dp)
    }
}

/**
 * Inline loading row for a feed continuation or a paged list tail.
 */
@Composable
fun DeadHatFeedProgress(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        DeadHatLoader(dimension = 40.dp)
    }
}
