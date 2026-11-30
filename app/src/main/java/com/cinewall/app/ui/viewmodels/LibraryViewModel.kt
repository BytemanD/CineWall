package com.cinewall.app.ui.viewmodels

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cinewall.app.model.GlobalSnackBar
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.repository.MediaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.milliseconds

class LibraryViewModel(
    val mediaRep: MediaRepository,
    val configRep: ConfigRepository
) : ViewModel()  {


    private val _statusText = MutableStateFlow("")
    private val _scanning = MutableStateFlow(false)
    private val _scraping = MutableStateFlow(false)

    val status = _statusText.asStateFlow()
    val scanning = _scanning.asStateFlow()
    val scraping = _scraping.asStateFlow()

    suspend fun cleanStatus() {
        delay(2000.milliseconds)
        _statusText.value = ""
    }
    suspend fun scanAll() {
        _scanning.value = true
        try {
            _statusText.value = "开始扫描: 0%"
            val result = mediaRep.scanFolders()
            _statusText.value = "开始扫描: 100%"
//            GlobalSnackBar.show("扫描完成：新增 ${result.totalFound} 部，移除 ${result.totalFound} 部")
            if (configRep.autoScrapAfterScan.get().first() && result.totalFound > 0) {
                scrapeAllUnscraped()
            } else {
                cleanStatus()
            }
        } finally {
            _scanning.value = false
        }

    }
    suspend fun scrapeAllUnscraped() {
        _scraping.value = true
        try {
            _statusText.value = "开始刮削: 0%"
            mediaRep.scrapeAllUnscraped(updateProgress = { v ->
                _statusText.value = "刮削中: ${v}%"
            })
            _statusText.value = "刮削完成: 100%"
        } finally {
            _scraping.value = false
            cleanStatus()
        }
    }

    suspend fun clearMedia() {
        mediaRep.clearMedia()
        _statusText.value = "已清空媒体"
        cleanStatus()
    }
}