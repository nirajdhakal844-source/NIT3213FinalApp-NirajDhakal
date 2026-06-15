package com.example.nit3213finalapp

import android.app.Application
import com.example.nit3213finalapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class NIT3213Application : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@NIT3213Application)
            modules(appModule)
        }
    }
}