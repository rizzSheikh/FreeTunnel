package com.droid.freetunnel.feature.home

import com.droid.freetunnel.FakeServerRepository
import com.droid.freetunnel.FakeVpnController
import com.droid.freetunnel.MainDispatcherRule
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.servers.ServerList
import com.droid.freetunnel.core.vpn.VpnState
import com.droid.freetunnel.feature.home.viewmodel.HomeUiEvent
import com.droid.freetunnel.feature.home.viewmodel.HomeViewModel
import com.droid.freetunnel.server
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val fast = server("fast", 5)
    private val slow = server("slow", 200)
    private val repository = FakeServerRepository(ServerList(listOf(fast, slow), updatedAt = 1))
    private val vpn = FakeVpnController()
    private val selected = SelectedServerStore()

    private fun TestScope.viewModel() = HomeViewModel(vpn, repository, selected).also {
        it.state.launchIn(backgroundScope + UnconfinedTestDispatcher(testScheduler))
    }

    @Test fun loadsOnStartAndShowsTheFastestServer() = runTest {
        val viewModel = viewModel()
        assertEquals(1, repository.loads)
        assertEquals(fast, viewModel.state.value.selected)
        assertEquals(true, viewModel.state.value.isFastest)
    }

    @Test fun aPickedServerWins() = runTest {
        val viewModel = viewModel()
        selected.select(slow)
        assertEquals(slow, viewModel.state.value.selected)
        assertEquals(false, viewModel.state.value.isFastest)
    }

    @Test fun connectUsesTheShownServer() = runTest {
        val viewModel = viewModel()
        viewModel.onEvent(HomeUiEvent.Connect)
        assertEquals(fast, vpn.connectedTo)
        selected.select(slow)
        viewModel.onEvent(HomeUiEvent.Connect)
        assertEquals(slow, vpn.connectedTo)
    }

    @Test fun connectWithNoServersDoesNothing() = runTest {
        repository.list.value = ServerList(error = "offline")
        val viewModel = viewModel()
        viewModel.onEvent(HomeUiEvent.Connect)
        assertNull(vpn.connectedTo)
        assertNull(viewModel.state.value.selected)
        assertEquals("offline", viewModel.state.value.error)
    }

    @Test fun showsTheServerOfTheActiveConnection() = runTest {
        val viewModel = viewModel()
        selected.select(fast)
        vpn.state.value = VpnState.Connected(slow, sinceMillis = 1)
        assertEquals(slow, viewModel.state.value.selected)
        vpn.state.value = VpnState.Disconnected
        assertEquals(fast, viewModel.state.value.selected)
    }

    @Test fun showsVpnStateAndForwardsDisconnectAndRetry() = runTest {
        val viewModel = viewModel()
        vpn.state.value = VpnState.Connecting(fast)
        assertEquals(VpnState.Connecting(fast), viewModel.state.value.vpn)
        viewModel.onEvent(HomeUiEvent.Disconnect)
        viewModel.onEvent(HomeUiEvent.Retry)
        assertEquals(1, vpn.disconnects)
        assertEquals(1, repository.refreshes)
    }
}
