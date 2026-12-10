package com.droid.freetunnel.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.model.sampleServers
import com.droid.freetunnel.vpn.VpnController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val vpn: VpnController,
    private val selectedServer: SelectedServerStore,
) : ViewModel() {

    val state = combine(vpn.state, vpn.traffic, selectedServer.selected) { vpnState, traffic, server ->
        HomeUiState(vpnState, traffic, server, isFastest = server == sampleServers.first())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.Connect -> vpn.connect(selectedServer.selected.value)
            HomeUiEvent.Disconnect -> vpn.disconnect()
        }
    }
}
