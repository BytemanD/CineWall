package com.cinewall.app.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.repository.MediaRepository
import com.cinewall.app.ui.components.HeadlineText
import com.cinewall.app.ui.navigation.CineWallNavHost
import com.cinewall.app.ui.navigation.LoadingPage
import com.cinewall.app.ui.viewmodels.ConfigViewModel
import com.cinewall.app.ui.theme.CineWallTypography
import com.cinewall.app.ui.theme.LocalThemePalette
import com.cinewall.app.ui.theme.ThemeMode
import com.cinewall.app.ui.theme.ThemePalette
import com.cinewall.app.ui.theme.rememberThemeColorScheme


@Composable
fun Application(
    repository: MediaRepository,
    configRepository: ConfigRepository,
    configViewModel: ConfigViewModel = ConfigViewModel(configRepository),
) {
    val themeMode by configViewModel.themeMode.collectAsState(null)
//    val themeMode = null)
    val themePalette by configViewModel.themePalette.collectAsState(null)
    val allMedia  by repository.getAllMedia().collectAsState(null)

    fun state(): String {
        return if (themeMode == null || themePalette == null) "init"
        else if (allMedia == null) "loading"
        else "ready"
    }
    val themeState by configViewModel.themeMode.collectAsStateWithLifecycle(
        initialValue = null // 关键：初始值设为 null，代表“未知/加载中”
    )

    val mode = ThemeMode.entries.getOrElse(themeMode ?: 0) { ThemeMode.DARK }
    val darkMode = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = ThemePalette.fromId(themePalette)
    Log.i("APP", "use theme：dark: $darkMode, Palette: $themePalette")

    if(allMedia == null)
        LoadingPage()
    else
        CineWallNavHost(
            repository = repository,
            configRepository = configRepository,
            configViewModel = configViewModel
        )

//    CompositionLocalProvider(LocalThemePalette provides palette) {
//        MaterialTheme(
//            colorScheme = rememberThemeColorScheme(palette, darkMode),
//            typography = CineWallTypography,
//        ) {
//            if (themeMode == null || themePalette == null)
//                Box(
//                    Modifier.fillMaxSize().background(Color.Black)
//                ) {
//                    HeadlineText("xxxxxxxxxxxx")
//                }
//            else if(allMedia == null)
//                LoadingPage()
//            CineWallNavHost(
//                repository = repository,
//                configRepository = configRepository,
//                configViewModel = configViewModel
//            )
//        }
//    }
}