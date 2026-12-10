package com.droid.freetunnel.feature.servers.viewmodel

import com.droid.freetunnel.core.model.Server

data class ServersUiState(
    val loading: Boolean = false,
    val servers: List<Server> = emptyList(),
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
