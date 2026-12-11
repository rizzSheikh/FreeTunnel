package com.droid.freetunnel.feature.servers.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.servers.ServerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ServersViewModel(
    private val repository: ServerRepository,
    private val selectedServer: SelectedServerStore,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val state = combine(repository.list, query) { list, query ->
        ServersUiState(list.loading, list.servers, query, list.error, list.updatedAt)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ServersUiState(loading = true))

    init {
        viewModelScope.launch { repository.load() }
    }

    fun onEvent(event: ServersUiEvent) {
        when (event) {
            is ServersUiEvent.Search -> query.value = event.query
            is ServersUiEvent.Select -> selectedServer.select(event.server)
            ServersUiEvent.Refresh -> viewModelScope.launch { repository.refresh() }
        }
    }
}
