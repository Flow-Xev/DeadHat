package app.deadhat.discord

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DiscordFossIsolationTest {
    @Test
    fun `foss classpath excludes functional Discord implementation`() {
        val forbiddenClasses =
            listOf(
                "app.deadhat.discord.DiscordTokenStore",
                "app.deadhat.discord.DiscordAuthTokens",
                "app.deadhat.discord.DiscordPlaybackSource",
                "app.deadhat.discord.DiscordPresenceCoordinator",
                "app.deadhat.discord.KizzyDiscordPresenceTransport",
                "app.deadhat.discord.KizzyGatewayProtocol",
            )

        forbiddenClasses.forEach { className ->
            assertThat(runCatching { Class.forName(className) }.isFailure).isTrue()
        }
    }

    @Test
    fun `foss runtime reports Discord unavailable`() {
        assertThat(DiscordPresenceRuntime.settingsState.value.isAvailable).isFalse()
        assertThat(DiscordPresenceRuntime.settingsState.value.isEnabled).isFalse()
        assertThat(DiscordPresenceRuntime.settingsState.value.summary)
            .isEqualTo(DiscordSettingsSummary.UNAVAILABLE)
    }
}
