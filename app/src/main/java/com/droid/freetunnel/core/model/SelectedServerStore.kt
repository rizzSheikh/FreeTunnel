package com.droid.freetunnel.core.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The server picked on the Servers screen and shown on Home. */
class SelectedServerStore {
    private val _selected = MutableStateFlow(sampleServers.first())
    val selected: StateFlow<Server> = _selected.asStateFlow()

    fun select(server: Server) {
        _selected.value = server
    }
}
