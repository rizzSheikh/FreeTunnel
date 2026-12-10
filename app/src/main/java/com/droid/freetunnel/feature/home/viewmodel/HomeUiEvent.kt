package com.droid.freetunnel.feature.home.viewmodel

sealed interface HomeUiEvent {
    data object Connect : HomeUiEvent
    data object Disconnect : HomeUiEvent
}
