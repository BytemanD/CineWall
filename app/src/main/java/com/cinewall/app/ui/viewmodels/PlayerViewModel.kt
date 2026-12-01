package com.cinewall.app.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import com.cinewall.app.config.ConfigLoader
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.ui.player.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.annotation.OptIn
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

//@OptIn(markerClass = UnstableApi.class)
@OptIn(UnstableApi::class)
enum class ScaleMode(val label: String, val value: Int) {
    FIT("适应画面", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    FILL("铺满屏幕", AspectRatioFrameLayout.RESIZE_MODE_FILL),
    ZOOM("裁剪填充", AspectRatioFrameLayout.RESIZE_MODE_ZOOM);

    companion object {
        fun from(value: String?): ScaleMode = ScaleMode.entries.find { it.name == value } ?: FIT
    }
}

class PlayerViewModel(
    val rep: ConfigRepository,
    val controller: PlayerController,
) : ViewModel()  {

    private val _showPanel = MutableStateFlow(false)
    private val _showControl = MutableStateFlow(false)

    val showPanel = _showPanel.asStateFlow()
    val showControl = _showControl.asStateFlow()

    fun openPanel() { _showPanel.value = true }
    fun closePanel() { _showPanel.value = false }
    fun openControl() { _showControl.value = true }
    fun closeControl() { _showControl.value = false }

    fun showControlOrPanel(): Boolean {
        return showPanel.value || showControl.value
    }

    fun togglePanel() {
        if (showPanel.value) {
            closePanel()
        } else {
            openPanel()
            closeControl()
        }
    }
    fun toggleControl() {
        if (showControl.value) {
            closeControl()
        } else {
            openControl()
            closePanel()
        }
    }
    val _playerSpeedSaved = rep.playbackSpeed.get().stateIn(
        viewModelScope, SharingStarted.Eagerly, rep.playbackSpeed.default
    )
    val playerSpeeds = ConfigLoader.CONF.player.speeds
    private val _playerSpeed = MutableStateFlow(_playerSpeedSaved.value)
    val playerSpeed = _playerSpeed.asStateFlow()

    fun setSpeed(speed: Float) {
        Log.i("PlayerViewModel", "set speed: ${speed}")
        _playerSpeed.value = speed
        controller.setSpeed(speed)
//        rep.playbackSpeed.set(speed)
    }

    fun cycleSpeed() {
        val currentIndex = playerSpeeds.indexOf(playerSpeed.value).let {
            if (it >= 0) it else playerSpeeds.indexOf(1.0f)
        }
        val next = playerSpeeds[(currentIndex + 1) % playerSpeeds.size]
        setSpeed(next)
    }

    val scaleModes = ScaleMode.entries
    private val _playerScale = MutableStateFlow(ScaleMode.FIT)
    val playerScale = _playerScale.asStateFlow()

    fun setScale(mode: ScaleMode) {
        Log.i("PlayerViewModel", "set scale: ${mode}")
        controller.setScaleMode(mode)
        _playerScale.value = mode
    }
    fun cycleScale() {
        val currentIndex = scaleModes.indexOf(playerScale.value)
        val next = scaleModes[(currentIndex + 1) % scaleModes.size]
        setScale(next)
    }
}


class PlayerViewModelFactory(
    private val configRepository: ConfigRepository,
    private val controller: PlayerController
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlayerViewModel::class.java)) {
            return PlayerViewModel(configRepository, controller) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}