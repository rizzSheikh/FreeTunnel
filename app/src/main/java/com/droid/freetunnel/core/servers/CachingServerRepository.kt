package com.droid.freetunnel.core.servers

import com.droid.freetunnel.provider.ServerProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException

/** Keeps the last fetched list in memory. */
class CachingServerRepository(private val provider: ServerProvider) : ServerRepository {

    private val _list = MutableStateFlow(ServerList())
    override val list: StateFlow<ServerList> = _list.asStateFlow()

    // Home and Servers both load on start; only one of them should hit the network.
    private val mutex = Mutex()

    override suspend fun load() = mutex.withLock { if (_list.value.updatedAt == 0L) fetch() }

    override suspend fun refresh() = mutex.withLock { fetch() }

    private suspend fun fetch() {
        _list.update { it.copy(loading = true, error = null) }
        try {
            val servers = provider.fetchServers()
                .distinctBy { it.host to it.ip }
                .sortedBy { it.pingMs ?: Int.MAX_VALUE }
            _list.update { it.copy(servers = servers, updatedAt = System.currentTimeMillis()) }
        } catch (e: IOException) {
            _list.update { it.copy(error = e.message ?: e.javaClass.simpleName) }
        } finally {
            _list.update { it.copy(loading = false) }
        }
    }
}
