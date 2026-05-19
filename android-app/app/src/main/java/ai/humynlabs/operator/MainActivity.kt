package ai.humynlabs.operator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ai.humynlabs.operator.ui.AppNavigation
import ai.humynlabs.operator.ui.theme.HumynOperatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HumynOperatorTheme {
                AppNavigation()
            }
        }
    }
}
