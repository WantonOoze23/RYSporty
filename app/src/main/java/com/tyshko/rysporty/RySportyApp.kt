package com.tyshko.rysporty

import android.app.Application
import com.tyshko.data.BuildConfig
import com.tyshko.data.di.dataModules
import com.tyshko.rysporty.di.appModule
import com.tyshko.rysporty.di.domainModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class RySportyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.NONE)
            androidContext(this@RySportyApp)
            modules(dataModules + domainModule + appModule)
        }
    }
}
