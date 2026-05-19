package ai.humynlabs.operator.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ai.humynlabs.operator.HumynApp
import ai.humynlabs.operator.ui.screens.HomeScreen
import ai.humynlabs.operator.ui.screens.LoginScreen
import ai.humynlabs.operator.ui.screens.eod.EodScreen
import ai.humynlabs.operator.ui.screens.mount.MountFlow
import ai.humynlabs.operator.ui.screens.sdtag.SdTagFlow

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val MOUNT = "mount"
    const val SD_TAG = "sd-tag"
    const val EOD = "eod"
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val app = LocalContext.current.applicationContext as HumynApp
    val token by app.authRepository.tokenFlow.collectAsState(initial = null)

    val startDestination = if (token.isNullOrBlank()) Routes.LOGIN else Routes.HOME

    NavHost(navController = nav, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onLogout = {
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onMountCamera = { nav.navigate(Routes.MOUNT) },
                onTagSdCard = { nav.navigate(Routes.SD_TAG) },
                onEodSummary = { nav.navigate(Routes.EOD) },
            )
        }
        composable(Routes.MOUNT) {
            MountFlow(onClose = { nav.popBackStack() })
        }
        composable(Routes.SD_TAG) {
            SdTagFlow(onClose = { nav.popBackStack() })
        }
        composable(Routes.EOD) {
            EodScreen(onClose = { nav.popBackStack() })
        }
    }
}
