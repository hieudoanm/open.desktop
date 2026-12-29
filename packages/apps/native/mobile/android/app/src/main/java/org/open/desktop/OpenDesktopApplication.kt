package org.open.desktop

import android.app.Application
import org.open.desktop.data.AppContainer

class OpenDesktopApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
