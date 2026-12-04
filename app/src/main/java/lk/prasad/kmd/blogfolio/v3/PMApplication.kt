package lk.prasad.kmd.blogfolio.v3

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PMApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Application-level initialization can go here
    }
}
