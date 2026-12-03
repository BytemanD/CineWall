package com.cinewall.app.ui.viewmodels

import android.util.Log
import androidx.annotation.OptIn
import androidx.compose.ui.focus.FocusRequester
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import com.cinewall.app.config.ConfigLoader
import com.cinewall.app.model.MediaItem
import com.cinewall.app.repository.ConfigRepository
import com.cinewall.app.ui.player.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
enum class ScaleMode(val label: String, val value: Int) {
    FIT("适应画面", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    FILL("铺满屏幕", AspectRatioFrameLayout.RESIZE_MODE_FILL),
    ZOOM("裁剪填充", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    ;

    companion object {
        fun from(value: String?): ScaleMode = ScaleMode.entries.find { it.name == value } ?: FIT
    }
}

class PlayerViewModel(
    val rep: ConfigRepository,
    val controller: PlayerController,
    val media: MediaItem,
    val episodes: List<MediaItem> = emptyList(),
) : ViewModel() {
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

    fun openPanel() {
        _showPanel.value = true
    }

    fun closePanel() {
        _showPanel.value = false
        rootFocus.value.requestFocus()
    }

    fun openControl() {
        _showControl.value = true
    }

    fun closeControl() {
        _showControl.value = false
        rootFocus.value.requestFocus()
    }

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

    private val playbackRememberSpeed =
        rep.playbackRememberSpeed.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackRememberSpeed.default,
        )
    val playerSpeeds = ConfigLoader.CONF.player.speeds
    val playerLongPressSpeeds = ConfigLoader.CONF.player.longPressSpeeds
    private val _playerSpeed = MutableStateFlow(rep.playbackSpeed.default)
    private val _longPressSpeed = MutableStateFlow(rep.playbackLongPressSpeed.default)
    val playerSpeed = _playerSpeed.asStateFlow()
    val playerLongPressSpeed = _longPressSpeed.asStateFlow()
    private var speedLoaded = false

    /**
     * 读取 DataStore 里实际保存的速度。
     *
     * [rep.playbackSpeed] 是异步 Flow，不能直接用默认值初始化播放器；
     * 否则首次进入时 DataStore 还没发出数据，播放器会先按 1.0x prepare。
     * 只在 ViewModel 生命周期内读取一次，切集时继续沿用当前速度。
     */
    suspend fun loadPersistedSpeed(): Float {
        if (speedLoaded) return _playerSpeed.value
        val speed = rep.playbackSpeed.get().first()
        _playerSpeed.value = speed
        _longPressSpeed.value = rep.playbackLongPressSpeed.get().first()
        speedLoaded = true
        Log.i("PlayerViewModel", "load persisted speed: $speed")
        return speed
    }

    fun setSpeed(speed: Float) {
        Log.i("PlayerViewModel", "set speed: $speed")
        _playerSpeed.value = speed
        controller.setSpeed(speed)
        _toastMessage.value = "播放速度: ${speed}x"
        Log.i("PlayerViewModel", "playbackRememberSpeed.value: ${playbackRememberSpeed.value}")
        if (playbackRememberSpeed.value) {
            viewModelScope.launch {
                Log.i("PlayerViewModel", "rep.playbackSpeed.set: $speed")
                rep.playbackSpeed.set(speed)
            }
        }
    }

    fun setTempSpeed() {
        Log.i("PlayerViewModel", "setTempSpeed: ${playerLongPressSpeed.value}")
        controller.setSpeed(playerLongPressSpeed.value)
        _toastMessage.value = "播放速度: ${playerLongPressSpeed.value}x"
    }

    fun unsetTempSpeed() {
        Log.i("PlayerViewModel", "unsetTempSpeed: ${playerSpeed.value}")
        controller.setSpeed(playerSpeed.value)
        _toastMessage.value = "播放速度: ${playerSpeed.value}x"
    }

    fun cycleSpeed() {
        val currentIndex =
            playerSpeeds.indexOf(playerSpeed.value).let {
                if (it >= 0) it else playerSpeeds.indexOf(1.0f)
            }
        val next = playerSpeeds[(currentIndex + 1) % playerSpeeds.size]
        setSpeed(next)
    }

    val scaleModes = ScaleMode.entries
    private val _playerScale = MutableStateFlow(ScaleMode.FIT)
    val playerScale = _playerScale.asStateFlow()

    fun setScale(mode: ScaleMode) {
        Log.i("PlayerViewModel", "set scale: $mode")
        _playerScale.value = mode
//        controller.setScaleMode(mode)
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

    private val playerListener =
        object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
            }
        }

    init {
        controller.player.addListener(playerListener)
    }

    override fun onCleared() {
        super.onCleared()
        controller.player.removeListener(playerListener)
    }

    fun setLongPressSpeed(speed: Float) {
        Log.i("PlayerViewModel", "setLongPressSpeed: $speed")
        _longPressSpeed.value = speed
        _toastMessage.value = "长按播放速度: ${speed}x"
        viewModelScope.launch {
            rep.playbackLongPressSpeed.set(speed)
        }
    }

    val showCurrentTime =
        rep.playbackShowCurrentTime.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackShowCurrentTime.default,
        )
    val showProgressInfo =
        rep.playbackShowProgressInfo.get().stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            rep.playbackShowProgressInfo.default,
        )

    fun toggleShowCurrentTime() {
        viewModelScope.launch { rep.playbackShowCurrentTime.set(!showCurrentTime.value) }
    }

    fun toggleShowProgressInfo() {
        viewModelScope.launch { rep.playbackShowProgressInfo.set(!showProgressInfo.value) }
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
            return PlayerViewModel(
                configRepository,
                controller,
                media,
                episodes = episodes,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
