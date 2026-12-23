package com.altoscroll

import android.app.Application
import com.altoscroll.di.AppContainer

class AltoScrollApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
