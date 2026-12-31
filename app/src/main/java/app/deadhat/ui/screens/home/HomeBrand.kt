package app.deadhat.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.deadhat.R

private val LogoSize = 28.dp

/**
 * The wordmark's own face, fixed whatever app font the user picks: Inter Tight ExtraBold (SIL Open
 * Font License 1.1), cut down to basic Latin. Tight, heavy and even, like YouTube's wordmark, and
 * sized to sit a step under the 28dp hat, so the mark leads.
 */
private val WordmarkFont = FontFamily(Font(R.font.deadhat_wordmark, FontWeight.ExtraBold))

/**
 * Home's left side, the way YouTube's is: the app mark followed by a tight, heavy wordmark in
 * ordinary case. Long-pressing either one switches Deep Flow.
 */
@Composable
internal fun HomeBrand(
    showLogo: Boolean,
    isDeepFlowActive: Boolean,
    iconSuffix: String?,
    deepFlowLabel: String,
    onToggleDeepFlow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(8.dp))
                .deepFlowLongPress(deepFlowLabel, onToggleDeepFlow)
                .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showLogo) {
            DeadHatHeaderLogoIcon(
                isDeepFlowActive = isDeepFlowActive,
                iconSuffix = iconSuffix,
                size = LogoSize,
            )
        }
        Text(
            text = stringResource(R.string.app_name),
            style =
                MaterialTheme.typography.titleLarge.copy(
                    fontFamily = WordmarkFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    letterSpacing = (-0.1).sp,
                    lineHeightStyle =
                        LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both,
                        ),
                ),
            maxLines = 1,
        )
    }
}
