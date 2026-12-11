package com.droid.freetunnel.feature.home.viewmodel

sealed interface HomeUiEvent {
    data object Connect : HomeUiEvent
    data object Disconnect : HomeUiEvent
    data object Retry : HomeUiEvent
}
