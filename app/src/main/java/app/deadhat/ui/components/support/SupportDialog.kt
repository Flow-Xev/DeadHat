package app.deadhat.ui.components.support

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.deadhat.R
import app.deadhat.ui.components.shared.DeadHatAlertDialog
import app.deadhat.ui.components.shared.DeadHatLogo
import app.deadhat.utils.ProjectLinks

/** Free ways to help: star, report, share. [onNeverAgain] adds the opt-out for the launch prompt. */
@Composable
fun SupportDialog(
    onDismiss: () -> Unit,
    onNeverAgain: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val shareText = stringResource(R.string.support_share_text, ProjectLinks.REPO)
    val open = { url: String ->
        runCatching { uriHandler.openUri(url) }
        onDismiss()
    }
    DeadHatAlertDialog(
        onDismissRequest = onDismiss,
        icon = { DeadHatLogo(Modifier.width(96.dp)) },
        title = { Text(stringResource(R.string.support_popup_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.support_popup_message))
                Button(onClick = { open(ProjectLinks.REPO) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.support_star))
                }
                OutlinedButton(onClick = { open(ProjectLinks.ISSUES) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.support_report))
                }
                OutlinedButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
                        runCatching { context.startActivity(Intent.createChooser(send, null)) }
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.support_share)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.support_later)) } },
        dismissButton = onNeverAgain?.let { never -> { TextButton(onClick = never) { Text(stringResource(R.string.support_never)) } } },
    )
}
