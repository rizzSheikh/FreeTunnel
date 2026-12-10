package com.droid.freetunnel.feature.servers

import com.droid.freetunnel.feature.servers.viewmodel.ServersViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val serversModule = module {
    viewModelOf(::ServersViewModel)
}
