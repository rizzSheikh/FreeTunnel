package com.droid.freetunnel.feature.home.viewmodel

import com.droid.freetunnel.provider.Server
import com.droid.freetunnel.core.vpn.Traffic
import com.droid.freetunnel.core.vpn.VpnState

data class HomeUiState(
    val vpn: VpnState = VpnState.Disconnected,
    val traffic: Traffic = Traffic(),
    val selected: Server? = null,
    val isFastest: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
)
