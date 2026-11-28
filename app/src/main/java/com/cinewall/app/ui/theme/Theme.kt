package com.cinewall.app.ui.theme

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import com.cinewall.app.ui.navigation.LoadingPage
import com.cinewall.app.ui.viewmodels.ConfigViewModel

/** 0 = 跟随系统, 1 = 明亮, 2 = 夜间 */
enum class ThemeMode(val value: Int) {
    SYSTEM(0), LIGHT(1), DARK(2)
}

/** 供权限状态等处读取当前配色的 success / danger 语义色 */
val LocalThemePalette = compositionLocalOf { ThemePalette.CLASSIC }

/** 使用 Compose for TV 的 MaterialTheme（非手机 Material3） */
@Composable
fun CineWallTheme(
    configViewModel: ConfigViewModel,
    forDarkMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val themeMode by configViewModel.themeMode.collectAsStateWithLifecycle()
    val themePalette by configViewModel.themePalette.collectAsState()
    val mode = ThemeMode.entries.getOrElse(
        if (forDarkMode) ThemeMode.DARK.value else themeMode) { ThemeMode.SYSTEM }
    val darkMode = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = ThemePalette.fromId(configViewModel.themePalette.collectAsState().value)
    Log.i("APP", "use theme：dark: $darkMode, Palette: ${themePalette}")

    var loaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        configViewModel.load()
        loaded = true
    }
    if (!loaded)
        LoadingPage()
    else
        CompositionLocalProvider(LocalThemePalette provides palette) {
            MaterialTheme(
                colorScheme = rememberThemeColorScheme(palette, darkMode),
                typography = CineWallTypography,
                content = content
            )
        }
}
