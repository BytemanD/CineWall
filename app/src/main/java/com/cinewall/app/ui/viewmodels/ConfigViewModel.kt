package com.cinewall.app.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.cinewall.app.config.ConfigLoader
import com.cinewall.app.model.GlobalSnackBar
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.repository.MediaRepository
import com.cinewall.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConfigViewModel(
    val rep: ConfigRepository,
    val mediaRepository: MediaRepository) : ViewModel() {
    val themeModes =
        listOf(
            "跟随系统" to ThemeMode.SYSTEM.value,
            "明亮" to ThemeMode.LIGHT.value,
            "夜间" to ThemeMode.DARK.value,
        )
    val speeds = ConfigLoader.CONF.player.speeds.map { speed -> "${speed}x" to speed }

    // —— 主题配置 ——
    val themeMode =
        rep.themeMode.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.themeMode.default,
        )
    val themePalette =
        rep.themePalette.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.themePalette.default,
        )

    // —— 应用配置 ——
    val autoScanAfterStarted =
        rep.autoScanAfterStarted.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.autoScanAfterStarted.default,
        )
    val autoScrapAfterScan =
        rep.autoScrapAfterScan.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.autoScrapAfterScan.default,
        )
    val autoScrollDelay =
        rep.autoScrollDelay.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.autoScrollDelay.default,
        )

    // —— 刮削配置 ——
    val tmdbLanguage =
        rep.tmdbLanguage.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.tmdbLanguage.default,
        )

    // —— 播放器设置 ——
    val autoSubtitle: StateFlow<Boolean> =
        rep.autoSubtitle.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.autoSubtitle.default,
        )
    val playbackAutoNext =
        rep.playbackAutoNext.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackAutoNext.default,
        )
    val playbackRememberSpeed =
        rep.playbackRememberSpeed.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackRememberSpeed.default,
        )
    val playbackSpeed =
        rep.playbackSpeed.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackSpeed.default,
        )
    val playbackLongPressSpeed =
        rep.playbackLongPressSpeed.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackLongPressSpeed.default,
        )
    val playbackSeekStepSeconds =
        rep.playbackSeekStepSeconds.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackSeekStepSeconds.default,
        )
    val playbackScaleMode =
        rep.playbackScaleMode.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackScaleMode.default,
        )
    val playbackShowCurrentTime =
        rep.playbackShowCurrentTime.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackShowCurrentTime.default,
        )
    val playbackShowProgressInfo =
        rep.playbackShowProgressInfo.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackShowProgressInfo.default,
        )

    // —— 更新方法 ——

    fun updateAutoSubtitle(value: Boolean) {
        viewModelScope.launch { rep.autoSubtitle.set(value) }
    }

    fun updateAutoScanAfterStarted(value: Boolean) {
        viewModelScope.launch { rep.autoScanAfterStarted.set(value) }
    }

    fun updateAutoScrapAfterScan(value: Boolean) {
        viewModelScope.launch { rep.autoScrapAfterScan.set(value) }
    }

    fun updateAutoScrollDelay(value: Int) {
        viewModelScope.launch { rep.autoScrollDelay.set(value) }
    }

    fun updateThemeMode(value: Int) {
        viewModelScope.launch { rep.themeMode.set(value) }
    }

    fun updateThemePalette(value: String) {
        viewModelScope.launch { rep.themePalette.set(value) }
    }

    fun updateTmdbLanguage(value: String) {
        viewModelScope.launch { rep.tmdbLanguage.set(value) }
    }

    fun updatePlaybackAutoNext(value: Boolean) {
        viewModelScope.launch {
            rep.playbackAutoNext.set(value)
        }
    }

    fun updatePlaybackRememberSpeed(value: Boolean) {
        viewModelScope.launch {
            rep.playbackRememberSpeed.set(value)
        }
    }

    fun updatePlaybackSpeed(value: Float) {
        viewModelScope.launch {
            rep.playbackSpeed.set(value)
        }
    }

    fun updatePlaybackLongPressSpeed(value: Float) {
        viewModelScope.launch {
            rep.playbackLongPressSpeed.set(value)
        }
    }

    fun updatePlaybackSeekStepSeconds(value: Int) {
        viewModelScope.launch {
            rep.playbackSeekStepSeconds.set(value)
        }
    }

    fun updatePlaybackScaleMode(value: String) {
        viewModelScope.launch {
            rep.playbackScaleMode.set(value)
        }
    }

    fun updatePlaybackShowCurrentTime(value: Boolean) {
        viewModelScope.launch {
            rep.playbackShowCurrentTime.set(value)
        }
    }

    fun updatePlaybackShowProgressInfo(value: Boolean) {
        viewModelScope.launch {
            rep.playbackShowProgressInfo.set(value)
        }
    }

    val textSizes = ConfigLoader.CONF.ui.textSizes
    val textSize =
        rep.textSize.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.textSize.default,
        )

    fun updateTextSize(alias: String) {
        val size = textSizes[alias]
        if (size == null) {
            GlobalSnackBar.show("invalid text size alias: $alias")
            return
        }
        viewModelScope.launch { rep.textSize.set(alias) }
    }

    fun scrapeAll() {
        viewModelScope.launch {
            GlobalSnackBar.show("开始重新刮削")
            val count = mediaRepository.scrapeAll(force = true)
            GlobalSnackBar.show("重新刮削完成：$count 部")

        }
    }

    val completeOnboarding = rep.completeOnboarding.get().stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )
    fun resetCompleteOnboarding() {
        viewModelScope.launch {
            rep.completeOnboarding.set(false)
        }
    }
}
