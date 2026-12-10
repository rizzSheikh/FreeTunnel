package com.droid.freetunnel.feature.servers.viewmodel

import com.droid.freetunnel.core.model.Server

sealed interface ServersUiEvent {
    data class Search(val query: String) : ServersUiEvent
    data class Select(val server: Server) : ServersUiEvent
}
