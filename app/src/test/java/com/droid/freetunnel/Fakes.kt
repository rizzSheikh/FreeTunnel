package com.droid.freetunnel

import com.droid.freetunnel.core.servers.ServerList
import com.droid.freetunnel.core.servers.ServerRepository
import com.droid.freetunnel.core.vpn.Traffic
import com.droid.freetunnel.core.vpn.VpnController
import com.droid.freetunnel.core.vpn.VpnState
import com.droid.freetunnel.provider.Server
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

fun server(name: String, pingMs: Int? = 10, country: String = "Japan", code: String = "JP") =
    Server("$name.example.net", "ip-$name", pingMs, country, code, "config-$name")

class FakeServerRepository(initial: ServerList = ServerList()) : ServerRepository {
    override val list = MutableStateFlow(initial)
    var loads = 0
    var refreshes = 0
    override suspend fun load() {
        loads++
    }

    override suspend fun refresh() {
        refreshes++
    }
}

class FakeVpnController : VpnController {
    override val state = MutableStateFlow<VpnState>(VpnState.Disconnected)
    override val traffic = MutableStateFlow(Traffic())
    var connectedTo: Server? = null
    var disconnects = 0
    override fun connect(server: Server) {
        connectedTo = server
    }

    override fun disconnect() {
        disconnects++
    }
}

/** ViewModels launch on Dispatchers.Main, which doesn't exist on the JVM. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())
    override fun finished(description: Description) = Dispatchers.resetMain()
}
