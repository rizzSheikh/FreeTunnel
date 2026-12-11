package com.droid.freetunnel.feature.servers.viewmodel

import com.droid.freetunnel.provider.Server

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
            it.countryName.contains(query, ignoreCase = true) ||
                it.countryCode.equals(query, ignoreCase = true)
        }
}
