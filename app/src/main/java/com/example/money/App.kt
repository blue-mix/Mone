package com.example.money

import android.app.Application
import com.example.money.data.seedDefaultCategoriesIfNeeded
import com.example.money.data.seedDefaultKeywordMappingsIfEmpty
import com.example.money.di.appModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@App)
            modules(appModule)
        }

        CoroutineScope(Dispatchers.IO).launch {
            seedDefaultCategoriesIfNeeded(applicationContext)
            seedDefaultKeywordMappingsIfEmpty(applicationContext)
        }
    }
}