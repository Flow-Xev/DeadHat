package app.deadhat.ui.components.layout.navigation

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.deadhat.R
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = Application::class, qualifiers = "w411dp-h891dp")
class DeadHatNavigationBarTest {
    @get:Rule
    val rule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val selections = mutableListOf<DeadHatTab>()

    private fun label(tab: DeadHatTab) = context.getString(tab.labelRes)

    private fun setBar(
        tabs: List<DeadHatTab>,
        selected: DeadHatTab,
    ) {
        rule.setContent {
            MaterialTheme {
                DeadHatNavigationBar(tabs = tabs, selectedTab = selected, onTabSelected = { selections += it })
            }
        }
    }

    @Test
    fun `the selected tab is announced as selected and the others are not`() {
        setBar(DeadHatTab.entries.take(5), selected = DeadHatTab.Music)

        rule.onNodeWithText(label(DeadHatTab.Music)).assertIsSelected()
        rule.onNodeWithText(label(DeadHatTab.Home)).assertIsNotSelected()
    }

    @Test
    fun `each tab is announced once`() {
        setBar(DeadHatTab.entries.take(5), selected = DeadHatTab.Home)

        rule
            .onNodeWithText(label(DeadHatTab.Home))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    @Test
    fun `five tabs fit the bar without an overflow`() {
        setBar(DeadHatTab.entries.take(5), selected = DeadHatTab.Home)

        rule.onAllNodesWithText(context.getString(R.string.nav_more)).assertCountEquals(0)
    }

    @Test
    fun `tabs past the fourth move behind More and still navigate`() {
        setBar(DeadHatTab.entries, selected = DeadHatTab.Home)

        rule.onAllNodesWithText(label(DeadHatTab.Library)).assertCountEquals(0)
        rule.onNodeWithText(context.getString(R.string.nav_more)).performClick()
        rule.onNodeWithText(label(DeadHatTab.Explore)).performClick()

        assertThat(selections).containsExactly(DeadHatTab.Explore)
    }

    @Test
    fun `More reads as selected while an overflow tab is current`() {
        setBar(DeadHatTab.entries, selected = DeadHatTab.Search)

        rule.onNodeWithText(context.getString(R.string.nav_more)).assertIsSelected()
    }
}
