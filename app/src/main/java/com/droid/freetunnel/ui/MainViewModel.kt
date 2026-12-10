package com.droid.freetunnel.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.droid.freetunnel.data.Server
import com.droid.freetunnel.data.ServerRepository
import com.droid.freetunnel.vpn.VpnController

data class ServersUi(
    val loading: Boolean = false,
    val servers: List<Server> = emptyList(),
    val selected: Server? = null,
    val query: String = "",
    val error: String? = null,
    val updatedAt: Long = 0,
) {
    val filtered: List<Server>
        get() = if (query.isBlank()) servers
        else servers.filter {
            it.countryLong.contains(query, ignoreCase = true) ||
                it.countryShort.equals(query, ignoreCase = true)
        }
}

class MainViewModel(
    private val repo: ServerRepository,
    val vpn: VpnController,
) : ViewModel() {

    private val _ui = MutableStateFlow(ServersUi())
    val ui: StateFlow<ServersUi> = _ui.asStateFlow()

    init { refresh() }

    fun refresh(force: Boolean = false) = viewModelScope.launch {
        _ui.update { it.copy(loading = true, error = null) }
        runCatching { repo.servers(force) }
            .onSuccess { list ->
                _ui.update { s ->
                    s.copy(
                        loading = false, servers = list,
                        selected = s.selected ?: list.firstOrNull(),
                        updatedAt = repo.lastUpdatedMillis,
                    )
                }
            }
            .onFailure { e ->
                _ui.update { it.copy(loading = false, error = e.message ?: "Could not load servers") }
            }
    }

    fun search(q: String) = _ui.update { it.copy(query = q) }
    fun select(server: Server) = _ui.update { it.copy(selected = server) }

    fun connectSelected() {
        val server = _ui.value.selected ?: repo.fastest() ?: return
        vpn.connect(server)
    }

    fun disconnect() = vpn.disconnect()
}
