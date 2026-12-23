
package com.example.sewu_data

import android.app.Application
import com.example.sewu_data.data.di.AppContainer

class SewuDataApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = AppContainer(this)
    }
}
