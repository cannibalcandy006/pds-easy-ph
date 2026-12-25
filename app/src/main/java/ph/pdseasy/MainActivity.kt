package ph.pdseasy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ph.pdseasy.ui.PdsNav
import ph.pdseasy.ui.theme.PdsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PdsTheme { PdsNav(application as PdsApp) }
        }
    }
}
