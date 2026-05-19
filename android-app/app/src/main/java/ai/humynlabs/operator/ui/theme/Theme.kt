package ai.humynlabs.operator.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val HumynColorScheme = lightColorScheme(
    primary = HumynOrange,
    onPrimary = HumynWhite,
    primaryContainer = HumynOrangeTint,
    onPrimaryContainer = HumynBlack,

    secondary = HumynBlack,
    onSecondary = HumynWhite,
    secondaryContainer = HumynGrey100,
    onSecondaryContainer = HumynBlack,

    background = HumynWhite,
    onBackground = HumynBlack,
    surface = HumynWhite,
    onSurface = HumynBlack,
    surfaceVariant = HumynGrey100,
    onSurfaceVariant = HumynGrey600,
    outline = HumynGrey200,
    outlineVariant = HumynGrey200,

    error = HumynOrange,
    onError = HumynWhite,
)

@Composable
fun HumynOperatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // unused — V1 is light-only by brand
    content: @Composable () -> Unit,
) {
    val colorScheme = HumynColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HumynTypography,
        content = content,
    )
}
