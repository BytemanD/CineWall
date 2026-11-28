package com.cinewall.app.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.cinewall.app.model.*

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")


class ConfigRepository(context: Context) {

    // 播放配置（Application 生命周期）
    val autoSubtitle = context.settingsDataStore.boolPrefsOption("autoSubtitle", false)
    val autoScanAfterStarted = context.settingsDataStore.boolPrefsOption("autoScanAfterStarted", false)
    val autoScrapAfterScan = context.settingsDataStore.boolPrefsOption("autoScrapAfterScan", false)
    val autoScrollDelay = context.settingsDataStore.intPrefsOption("autoScrollDelay", 5000)

    // 主题配置
    val themeMode = context.settingsDataStore.intPrefsOption("theme_mode", 0)
    val themePalette = context.settingsDataStore.stringPrefsOption("theme_palette", "classic")

    // 刮削配置
    val tmdbLanguage = context.settingsDataStore.stringPrefsOption("tmdb_language", "zh-CN")

    // 播放器设置
    val playbackAutoNext = context.settingsDataStore.boolPrefsOption("playback_autoNext", true)
    val playbackRememberSpeed = context.settingsDataStore.boolPrefsOption("playback_rememberSpeed", true)
    val playbackSpeed = context.settingsDataStore.floatPrefsOption("playback_speed", 1.0f)
    val playbackLongPressSpeed = context.settingsDataStore.floatPrefsOption("playback_longPressSpeed", 2.0f)
    val playbackSeekStepSeconds = context.settingsDataStore.intPrefsOption("playback_seekStepSeconds", 10)
    val playbackScaleMode = context.settingsDataStore.stringPrefsOption("playback_scaleMode", "FIT")
    val playbackShowCurrentTime = context.settingsDataStore.boolPrefsOption("playback_showCurrentTime", true)
    val playbackShowProgressInfo = context.settingsDataStore.boolPrefsOption("playback_showProgressInfo", true)
}
