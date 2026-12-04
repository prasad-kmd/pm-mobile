package lk.prasad.kmd.blogfolio.v3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import lk.prasad.kmd.blogfolio.v3.core.auth.AdminAuthStateHolder
import lk.prasad.kmd.blogfolio.v3.core.designsystem.theme.PMTheme
import lk.prasad.kmd.blogfolio.v3.ui.shell.PMApp
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authStateHolder: AdminAuthStateHolder

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PMTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PMApp(authStateHolder = authStateHolder)
                }
            }
        }
    }
}
