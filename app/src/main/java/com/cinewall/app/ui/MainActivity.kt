package com.cinewall.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import com.cinewall.app.config.ConfigLoader
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.repository.LocalMediaRepository
import com.cinewall.app.repository.MediaRepository
import com.cinewall.app.ui.navigation.CineWallNavHost
import com.cinewall.app.ui.navigation.LoadingPage
import com.cinewall.app.ui.screen.WelcomeScreen
import com.cinewall.app.ui.theme.LocalThemePalette
import com.cinewall.app.ui.theme.ThemeMode
import com.cinewall.app.ui.theme.ThemePalette
import com.cinewall.app.ui.theme.getSizedTypography
import com.cinewall.app.ui.theme.rememberThemeColorScheme
import com.cinewall.app.ui.viewmodels.ConfigViewModel
import com.cinewall.app.utils.StoragePermissions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        var isThemeReady = false

        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !isThemeReady }

        setContent {
            RequestMediaPermissionsIfNeeded()
            val configRepository = ConfigRepository(this.applicationContext)

            val themeMode by configRepository.themeMode.get().collectAsStateWithLifecycle(null)
            val themePalette by configRepository.themePalette.get().collectAsStateWithLifecycle(null)
            val textSizeAlias by configRepository.textSize.get().collectAsStateWithLifecycle(null)
            val textSize = ConfigLoader.CONF.ui.textSizes[textSizeAlias] ?: 1.0f
            val completeOnboarding by configRepository.completeOnboarding.get().collectAsStateWithLifecycle(null)

            if (themeMode != null && themePalette != null && completeOnboarding != null) {
                val mode = ThemeMode.entries.getOrElse(themeMode!!) { ThemeMode.DARK }
                val darkMode =
                    when (mode) {
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    }
                val palette = ThemePalette.fromId(themePalette)

                CompositionLocalProvider(
                    LocalThemePalette provides palette,
                ) {
                    MaterialTheme(
                        colorScheme = rememberThemeColorScheme(palette, darkMode),
                        typography = getSizedTypography(textSize),
                    ) {
                        SideEffect {
                            isThemeReady = true
                        }
                        Application(
                            LocalMediaRepository(applicationContext.applicationContext),
                            ConfigRepository(applicationContext.applicationContext),
                        )
                    }
                }
            } else {
                Box(
                    Modifier.fillMaxSize().background(Color.Black),
                ) { }
            }
        }
    }
}

/** 首次启动申请读取媒体文件权限；所有文件访问在设置页引导用户跳转系统设置 */
@Composable
private fun RequestMediaPermissionsIfNeeded() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions(),
        ) { /* 结果会在设置页状态中刷新 */ }

    val needed = remember { !StoragePermissions.hasMediaPermissions(context) }
    LaunchedEffect(needed) {
        if (needed) launcher.launch(StoragePermissions.mediaPermissions())
    }
}

@Composable
fun Application(
    repository: MediaRepository,
    configRepository: ConfigRepository,
    configViewModel: ConfigViewModel = ConfigViewModel(configRepository, repository),
) {
    val allMedia by repository.getAllMedia().collectAsState(null)
    val completeOnboarding by configRepository.completeOnboarding.get().collectAsStateWithLifecycle(false)

    if (!completeOnboarding) {
        WelcomeScreen(configRepository)
        return
    }

    if (allMedia == null) {
        LoadingPage()
        return
    }
    CineWallNavHost(
        mediaRepository = repository,
        configRepository = configRepository,
        configViewModel = configViewModel,
    )
}
