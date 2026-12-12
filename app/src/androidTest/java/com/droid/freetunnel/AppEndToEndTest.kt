package com.droid.freetunnel

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.droid.freetunnel.core.datastore.AppPreferences
import com.droid.freetunnel.core.vpn.Traffic
import com.droid.freetunnel.core.vpn.VpnController
import com.droid.freetunnel.core.vpn.VpnState
import com.droid.freetunnel.di.appModule
import com.droid.freetunnel.provider.Server
import com.droid.freetunnel.provider.ServerProvider
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import java.io.IOException

/**
 * The real activity, navigation, screens, ViewModels and repository. Only the network, the VPN
 * tunnel and the preferences file are replaced, so runs are repeatable and keep the app's data.
 */
class AppEndToEndTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = instrumentation.targetContext.applicationContext
    private val testContext = object : ContextWrapper(app) {
        override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
            super.getSharedPreferences("e2e_$name", mode)
    }

    private val provider = FakeProvider()
    private val vpn = FakeVpn()
    private var activity: ActivityScenario<MainActivity>? = null

    @Before
    fun setUp() {
        // Answers both system prompts Home would otherwise show on Connect.
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentation.uiAutomation.grantRuntimePermission(app.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        val allowVpn = instrumentation.uiAutomation.executeShellCommand("appops set ${app.packageName} ACTIVATE_VPN allow")
        ParcelFileDescriptor.AutoCloseInputStream(allowVpn).use { it.readBytes() } // waits for it to finish

        testContext.getSharedPreferences("freetunnel", Context.MODE_PRIVATE).edit().clear().commit()
        stopKoin()
        startKoin {
            allowOverride(true)
            androidContext(app)
            modules(
                appModule,
                module {
                    single<ServerProvider> { provider }
                    single<VpnController> { vpn }
                    single { AppPreferences(testContext) }
                },
            )
        }
    }

    @After
    fun tearDown() {
        activity?.close()
    }

    @Test
    fun onboardingIsShownOnlyUntilAccepted() {
        launch()
        click(text(R.string.onboarding_accept))
        await(text(R.string.status_not_protected))

        activity?.close()
        launch()

        await(text(R.string.status_not_protected))
    }

    @Test
    fun connectsToTheFastestServerAndDisconnects() {
        launchAtHome()
        await(hasText(japan.host))

        click(button(R.string.action_connect))
        await(text(R.string.status_protected))
        await(hasText(string(R.string.new_ip, japan.ip)))

        click(button(R.string.action_disconnect))
        await(text(R.string.status_not_protected))
    }

    @Test
    fun serverPickedFromTheListIsTheOneConnected() {
        launchAtHome()
        click(tab(R.string.tab_servers))
        click(hasText(korea.host))

        await(text(R.string.status_not_protected))
        click(button(R.string.action_connect))

        await(hasText(string(R.string.new_ip, korea.ip)))
    }

    @Test
    fun searchFiltersTheServerList() {
        launchAtHome()
        click(tab(R.string.tab_servers))
        await(hasText(japan.host))

        compose.onNode(hasSetTextAction()).performTextInput("kor")

        await(hasText(korea.host))
        compose.onNode(hasText(japan.host)).assertDoesNotExist()
    }

    @Test
    fun retryLoadsServersAfterAFailure() {
        provider.failure = IOException("offline")
        launchAtHome()
        await(hasText(string(R.string.servers_load_failed_retry, "offline")))

        provider.failure = null
        click(hasText(string(R.string.servers_load_failed_retry, "offline")))

        await(hasText(japan.host))
    }

    @Test
    fun settingsTabListsItsEntries() {
        launchAtHome()
        click(tab(R.string.tab_settings))

        await(text(R.string.always_on))
        compose.onNode(text(R.string.privacy_logs)).assertIsDisplayed()
        compose.onNode(text(R.string.source_code)).assertIsDisplayed()
    }

    private fun launch() {
        activity = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun launchAtHome() {
        launch()
        click(text(R.string.onboarding_accept))
        await(text(R.string.status_not_protected))
    }

    private fun string(id: Int, vararg args: Any) = app.getString(id, *args)
    private fun text(id: Int) = hasText(string(id))
    private fun tab(id: Int) = text(id) and isSelectable()
    private fun button(id: Int) = text(id) and hasClickAction() and !isSelectable()

    private fun await(matcher: SemanticsMatcher) {
        compose.waitUntil(5_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun click(matcher: SemanticsMatcher) {
        await(matcher)
        compose.onNode(matcher).performClick()
    }
}

private fun server(country: String, code: String, ip: String, ping: Int) = Server(
    host = "${code.lowercase()}.example.net", ip = ip, pingMs = ping,
    countryName = country, countryCode = code, openVpnConfig = "",
)

private val japan = server("Japan", "JP", "203.0.113.10", 10)
private val korea = server("Korea", "KR", "203.0.113.20", 50)

private class FakeProvider : ServerProvider {
    var failure: IOException? = null
    override suspend fun fetchServers() = failure?.let { throw it } ?: listOf(korea, japan)
}

private class FakeVpn : VpnController {
    override val state = MutableStateFlow<VpnState>(VpnState.Disconnected)
    override val traffic = MutableStateFlow(Traffic())

    override fun connect(server: Server) {
        state.value = VpnState.Connected(server, System.currentTimeMillis())
    }

    override fun disconnect() {
        state.value = VpnState.Disconnected
    }
}
