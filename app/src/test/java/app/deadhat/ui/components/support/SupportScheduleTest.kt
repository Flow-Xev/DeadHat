package app.deadhat.ui.components.support

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SupportScheduleTest {
    private val now = 10_000_000_000L

    @Test
    fun `the first run only starts the grace period`() {
        assertThat(
            SupportSchedule.decide(now, firstLaunchMs = 0, lastShownMs = 0, disabled = false),
        ).isEqualTo(SupportDecision.START_GRACE)
    }

    @Test
    fun `nothing is asked during the grace period`() {
        val firstLaunch = now - SupportSchedule.GRACE_MS + 1
        assertThat(SupportSchedule.decide(now, firstLaunch, 0, false)).isEqualTo(SupportDecision.WAIT)
    }

    @Test
    fun `after the grace period it asks, then waits out the interval`() {
        val firstLaunch = now - SupportSchedule.GRACE_MS
        assertThat(SupportSchedule.decide(now, firstLaunch, 0, false)).isEqualTo(SupportDecision.SHOW)
        assertThat(
            SupportSchedule.decide(now, firstLaunch, now - SupportSchedule.INTERVAL_MS + 1, false),
        ).isEqualTo(SupportDecision.WAIT)
        assertThat(SupportSchedule.decide(now, firstLaunch, now - SupportSchedule.INTERVAL_MS, false)).isEqualTo(SupportDecision.SHOW)
    }

    @Test
    fun `don't ask again is final`() {
        assertThat(SupportSchedule.decide(now, 1, 0, disabled = true)).isEqualTo(SupportDecision.WAIT)
    }
}
