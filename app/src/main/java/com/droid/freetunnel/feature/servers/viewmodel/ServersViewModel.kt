package com.droid.freetunnel.feature.servers.viewmodel

import androidx.lifecycle.ViewModel
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.model.sampleServers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ServersViewModel(private val selectedServer: SelectedServerStore) : ViewModel() {

    private val _state = MutableStateFlow(
        ServersUiState(servers = sampleServers, updatedAt = System.currentTimeMillis()),
    )
    val state: StateFlow<ServersUiState> = _state.asStateFlow()

    fun onEvent(event: ServersUiEvent) {
        when (event) {
            is ServersUiEvent.Search -> _state.update { it.copy(query = event.query) }
            is ServersUiEvent.Select -> selectedServer.select(event.server)
        }
    }
}
