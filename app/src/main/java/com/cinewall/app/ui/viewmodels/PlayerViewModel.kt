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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import com.cinewall.app.model.MediaItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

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
    val media: MediaItem,
    val episodes: List<MediaItem> = emptyList(),
) : ViewModel()  {

    private val _toastMessage = MutableStateFlow("")
    val toastMessage = _toastMessage.asStateFlow()


    fun cleanToastMessage() {
        _toastMessage.value = ""
    }

    private val _rootFocus = MutableStateFlow(FocusRequester())
    val rootFocus = _rootFocus.asStateFlow()

    private val _controlFocus = MutableStateFlow(FocusRequester())
    val controlFocus = _controlFocus.asStateFlow()
    private val _menuFocus = MutableStateFlow(FocusRequester())
    val menuFocus = _menuFocus.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()


    private val _showPanel = MutableStateFlow(false)
    private val _showControl = MutableStateFlow(true)

    val showPanel = _showPanel.asStateFlow()
    val showControl = _showControl.asStateFlow()

    fun openPanel() { _showPanel.value = true }
    fun closePanel() { _showPanel.value = false;
        rootFocus.value.requestFocus() }
    fun openControl() { _showControl.value = true }
    fun closeControl() { _showControl.value = false; rootFocus.value.requestFocus() }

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
    private val _playbackSpeed = rep.playbackSpeed.get().stateIn(
        viewModelScope, SharingStarted.Eagerly, rep.playbackSpeed.default
    )
    private val playbackRememberSpeed = rep.playbackRememberSpeed.get().stateIn(
        viewModelScope, SharingStarted.Eagerly, rep.playbackRememberSpeed.default
    )
    val playerSpeeds = ConfigLoader.CONF.player.speeds
    private val _playerSpeed = MutableStateFlow(_playbackSpeed.value)
    val playerSpeed = _playerSpeed.asStateFlow()

    fun setSpeed(speed: Float) {
        Log.i("PlayerViewModel", "set speed: ${speed}")
        _playerSpeed.value = speed
        controller.setSpeed(speed)
        _toastMessage.value = "播放速度: ${speed}x"
//        LaunchedEffect(Unit) { }
        Log.i("PlayerViewModel", "playbackRememberSpeed.value: ${playbackRememberSpeed.value}")
        if (playbackRememberSpeed.value) {
            viewModelScope.launch {
                Log.i("PlayerViewModel", "rep.playbackSpeed.set: ${speed}")
                rep.playbackSpeed.set(speed) }
        }
    }

     fun cycleSpeed() {
        val currentIndex = playerSpeeds.indexOf(playerSpeed.value).let {
            if (it >= 0) it else playerSpeeds.indexOf(1.0f)
        }
        val next = playerSpeeds[(currentIndex + 1) % playerSpeeds.size]
    }

    val scaleModes = ScaleMode.entries
    private val _playerScale = MutableStateFlow(ScaleMode.FIT)
    val playerScale = _playerScale.asStateFlow()

    fun setScale(mode: ScaleMode) {
        Log.i("PlayerViewModel", "set scale: ${mode}")
        controller.setScaleMode(mode)
        _playerScale.value = mode
        _toastMessage.value = "画面: ${mode.label}"
    }
    fun cycleScale() {
        val currentIndex = scaleModes.indexOf(playerScale.value)
        val next = scaleModes[(currentIndex + 1) % scaleModes.size]
        setScale(next)
    }

    fun togglePause() {
        controller.playPause()
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
        }
    }
    init {
        controller.player.addListener(playerListener)
        _playerSpeed.value = _playbackSpeed.value
        Log.i("PlayerViewModel", "_playbackSpeed.value: ${_playbackSpeed.value}")
    }

    override fun onCleared() {
        super.onCleared()
        controller.player.removeListener(playerListener)
    }
}


class PlayerViewModelFactory(
    private val configRepository: ConfigRepository,
    private val controller: PlayerController,
    private val media: MediaItem,
    private val episodes: List<MediaItem> = emptyList(),

) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlayerViewModel::class.java)) {
            return PlayerViewModel(configRepository, controller, media,
                episodes=episodes) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}