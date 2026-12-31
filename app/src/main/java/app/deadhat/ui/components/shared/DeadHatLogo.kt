/*
 * DeadHat logo.
 */

package app.deadhat.ui.components.shared

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import app.deadhat.R

/** The DeadHat mark (blood-red fedora + play triangle), drawn in its own colours. Size it by width. */
@Composable
fun DeadHatLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.deadhat_splash_logo),
        contentDescription = null,
        modifier = modifier.aspectRatio(1f),
    )
}
