package com.cinewall.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinewall.app.repository.ConfigRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ConfigViewModel(val rep: ConfigRepository) : ViewModel() {

    // —— 应用配置 ——
    private val _autoSubtitle = MutableStateFlow<Boolean>(rep.autoSubtitle.default)
    val autoSubtitle: StateFlow<Boolean> = _autoSubtitle
    private val _autoScanAfterStarted = MutableStateFlow<Boolean>(rep.autoScanAfterStarted.default)
    val autoScanAfterStarted: StateFlow<Boolean> = _autoScanAfterStarted
    private val _autoScrapAfterScan = MutableStateFlow<Boolean>(rep.autoScrapAfterScan.default)
    val autoScrapAfterScan: StateFlow<Boolean> = _autoScrapAfterScan
    private val _autoScrollDelay = MutableStateFlow<Int>(rep.autoScrollDelay.default)
    val autoScrollDelay: StateFlow<Int> = _autoScrollDelay

    // —— 主题配置 ——
    val themeMode: StateFlow<Int> = rep.themeMode.get().stateIn(
        viewModelScope, SharingStarted.Eagerly, rep.themeMode.default
    )
    val themePalette: StateFlow<String> =  rep.themePalette.get().stateIn(
        viewModelScope, SharingStarted.Eagerly, rep.themePalette.default
    )

//

    // —— 刮削配置 ——
    private val _tmdbLanguage = MutableStateFlow<String>(rep.tmdbLanguage.default)
    val tmdbLanguage: StateFlow<String> = _tmdbLanguage

    // —— 播放器设置 ——
    private val _playbackAutoNext = MutableStateFlow<Boolean>(rep.playbackAutoNext.default)
    val playbackAutoNext: StateFlow<Boolean> = _playbackAutoNext
    private val _playbackRememberSpeed = MutableStateFlow<Boolean>(rep.playbackRememberSpeed.default)
    val playbackRememberSpeed: StateFlow<Boolean> = _playbackRememberSpeed
    private val _playbackSpeed = MutableStateFlow<Float>(rep.playbackSpeed.default)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed
    private val _playbackLongPressSpeed = MutableStateFlow<Float>(rep.playbackLongPressSpeed.default)
    val playbackLongPressSpeed: StateFlow<Float> = _playbackLongPressSpeed
    private val _playbackSeekStepSeconds = MutableStateFlow<Int>(rep.playbackSeekStepSeconds.default)
    val playbackSeekStepSeconds: StateFlow<Int> = _playbackSeekStepSeconds
    private val _playbackScaleMode = MutableStateFlow<String>(rep.playbackScaleMode.default)
    val playbackScaleMode: StateFlow<String> = _playbackScaleMode
    private val _playbackShowCurrentTime = MutableStateFlow<Boolean>(rep.playbackShowCurrentTime.default)
    val playbackShowCurrentTime: StateFlow<Boolean> = _playbackShowCurrentTime
    private val _playbackShowProgressInfo = MutableStateFlow<Boolean>(rep.playbackShowProgressInfo.default)
    val playbackShowProgressInfo: StateFlow<Boolean> = _playbackShowProgressInfo

    // —— 更新方法 ——

    fun updateAutoSubtitle(value: Boolean) {
        viewModelScope.launch {
            rep.autoSubtitle.set(value)
            _autoSubtitle.value = value
        }
    }
    fun updateAutoScanAfterStarted(value: Boolean) {
        viewModelScope.launch {
            rep.autoScanAfterStarted.set(value)
            _autoScanAfterStarted.value = value
        }
    }
    fun updateAutoScrapAfterScan(value: Boolean) {
        viewModelScope.launch {
            rep.autoScrapAfterScan.set(value)
            _autoScrapAfterScan.value = value
        }
    }
    fun updateAutoScrollDelay(value: Int) {
        viewModelScope.launch {
            rep.autoScrollDelay.set(value)
            _autoScrollDelay.value = value
        }
    }

    fun updateThemeMode(value: Int) {
        viewModelScope.launch { rep.themeMode.set(value) }
    }
    fun updateThemePalette(value: String) {
        viewModelScope.launch { rep.themePalette.set(value) }
    }

    fun updateTmdbLanguage(value: String) {
        viewModelScope.launch {
            rep.tmdbLanguage.set(value)
            _tmdbLanguage.value = value
        }
    }

    fun updatePlaybackAutoNext(value: Boolean) {
        viewModelScope.launch {
            rep.playbackAutoNext.set(value)
            _playbackAutoNext.value = value
        }
    }
    fun updatePlaybackRememberSpeed(value: Boolean) {
        viewModelScope.launch {
            rep.playbackRememberSpeed.set(value)
            _playbackRememberSpeed.value = value
        }
    }
    fun updatePlaybackSpeed(value: Float) {
        viewModelScope.launch {
            rep.playbackSpeed.set(value)
            _playbackSpeed.value = value
        }
    }
    fun updatePlaybackLongPressSpeed(value: Float) {
        viewModelScope.launch {
            rep.playbackLongPressSpeed.set(value)
            _playbackLongPressSpeed.value = value
        }
    }
    fun updatePlaybackSeekStepSeconds(value: Int) {
        viewModelScope.launch {
            rep.playbackSeekStepSeconds.set(value)
            _playbackSeekStepSeconds.value = value
        }
    }
    fun updatePlaybackScaleMode(value: String) {
        viewModelScope.launch {
            rep.playbackScaleMode.set(value)
            _playbackScaleMode.value = value
        }
    }
    fun updatePlaybackShowCurrentTime(value: Boolean) {
        viewModelScope.launch {
            rep.playbackShowCurrentTime.set(value)
            _playbackShowCurrentTime.value = value
        }
    }
    fun updatePlaybackShowProgressInfo(value: Boolean) {
        viewModelScope.launch {
            rep.playbackShowProgressInfo.set(value)
            _playbackShowProgressInfo.value = value
        }
    }

    suspend fun load() {
//        先加载一些配置
        themeMode.first()
        themePalette.first()
        delay(3000.milliseconds)
    }
}
