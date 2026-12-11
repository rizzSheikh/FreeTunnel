package com.droid.freetunnel.core.servers

import com.droid.freetunnel.provider.Server
import kotlinx.coroutines.flow.StateFlow

/** What the app currently knows about the available servers. */
data class ServerList(
    /** Lowest ping first. */
    val servers: List<Server> = emptyList(),
    val loading: Boolean = false,
    /** Why the last fetch failed, or null if it didn't. */
    val error: String? = null,
    /** When [servers] was fetched, or 0 if never. */
    val updatedAt: Long = 0,
)

interface ServerRepository {
    val list: StateFlow<ServerList>

    /** Fetches only if nothing has been fetched yet. */
    suspend fun load()

    /** Fetches again, keeping the current servers if that fails. */
    suspend fun refresh()
}
