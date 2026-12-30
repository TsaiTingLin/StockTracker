package com.tsaiting.stocktracker

import android.app.Application
import com.tsaiting.stocktracker.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class StockTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@StockTrackerApplication)
            modules(appModule)
        }
    }
}
