package com.droid.freetunnel.di

import android.content.Context
import org.junit.Test
import org.koin.test.verify.verify

class AppModuleTest {
    @Test
    fun everyDependencyIsDeclared() {
        appModule.verify(extraTypes = listOf(Context::class))
    }
}
