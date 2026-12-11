package com.droid.freetunnel.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.servers.ServerRepository
import com.droid.freetunnel.core.vpn.VpnController
import com.droid.freetunnel.core.vpn.VpnState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val vpn: VpnController,
    private val servers: ServerRepository,
    private val selectedServer: SelectedServerStore,
) : ViewModel() {

    val state = combine(vpn.state, vpn.traffic, selectedServer.selected, servers.list) { vpnState, traffic, picked, list ->
        val fastest = list.servers.firstOrNull()
        // While a tunnel is up or coming up, show its server, whatever is picked.
        val shown = when (vpnState) {
            is VpnState.Connected -> vpnState.server
            is VpnState.Connecting -> vpnState.server
            else -> picked ?: fastest
        }
        HomeUiState(
            vpn = vpnState,
            traffic = traffic,
            selected = shown,
            // By address: a refresh changes the ping of the same server.
            isFastest = shown != null && shown.ip == fastest?.ip,
            loading = list.loading,
            error = list.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(loading = true))

    init {
        viewModelScope.launch { servers.load() }
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.Connect ->
                (selectedServer.selected.value ?: servers.list.value.servers.firstOrNull())?.let(vpn::connect)
            HomeUiEvent.Disconnect -> vpn.disconnect()
            HomeUiEvent.Retry -> viewModelScope.launch { servers.refresh() }
        }
    }
}
