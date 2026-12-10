package com.droid.freetunnel

import android.app.Application
import com.droid.freetunnel.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class FreeTunnelApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@FreeTunnelApp)
            modules(appModule)
        }
    }
}
