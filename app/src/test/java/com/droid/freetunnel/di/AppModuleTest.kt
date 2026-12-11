package com.droid.freetunnel.di

import android.content.Context
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.junit.Test
import org.koin.test.verify.verify

class AppModuleTest {
    @Test
    fun everyDependencyIsDeclared() {
        // HttpClient's engine and config are built inside its definition, not injected.
        appModule.verify(extraTypes = listOf(Context::class, HttpClientEngine::class, HttpClientConfig::class))
    }
}
