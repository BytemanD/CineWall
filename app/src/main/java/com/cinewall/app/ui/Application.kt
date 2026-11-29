package com.cinewall.app.ui

import android.util.Log
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.repository.MediaRepository
import com.cinewall.app.ui.navigation.CineWallNavHost
import com.cinewall.app.ui.navigation.LoadingPage
import com.cinewall.app.ui.viewmodels.ConfigViewModel
import com.cinewall.app.ui.theme.ThemeMode
import com.cinewall.app.ui.theme.ThemePalette


@Composable
fun Applicationx(
    repository: MediaRepository,
    configRepository: ConfigRepository,
    configViewModel: ConfigViewModel = ConfigViewModel(configRepository),
) {
    val themeMode by configViewModel.themeMode.collectAsState(null)
    val themePalette by configViewModel.themePalette.collectAsState(null)
    val allMedia  by repository.getAllMedia().collectAsState(null)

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

}