package com.example.testapp2

import android.app.Application
import com.example.testapp2.di.DependencyProvider

class MatatuApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize dependencies
        DependencyProvider.init(this)
    }
}
