package com.cinewall.app.ui.player

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.media3.ui.compose.material3.Player
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.material3.PlayerDefaults.BottomControls
import androidx.media3.ui.compose.state.rememberProgressStateWithTickInterval
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.cinewall.app.ui.components.BodyText
import com.cinewall.app.ui.components.DefaultBtn
import com.cinewall.app.ui.components.IconBtn
import com.cinewall.app.ui.components.LabelText
import com.cinewall.app.ui.components.TextSize
import com.cinewall.app.ui.components.TitleText
import com.cinewall.app.ui.components.bindBackKeyEvent

import com.cinewall.app.ui.viewmodels.PlayerViewModel
import com.cinewall.app.ui.viewmodels.ScaleMode

/** 只负责把 ExoPlayer 的PlayerView挂到 Compose 树上，控制逻辑全部在 PlayerController。 */
@Composable
fun VideoPlayerNew(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier
) {
    Player(
        player = viewModel.controller.player,
        modifier = Modifier.fillMaxSize(),
        showControls = viewModel.showControl.collectAsState().value,
        contentScale = when (viewModel.playerScale.collectAsState().value) {
            ScaleMode.FIT -> ContentScale.Fit
            ScaleMode.ZOOM -> ContentScale.Crop
            ScaleMode.FILL -> ContentScale.FillBounds
        },
        centerControls = {  _, visible ->
//            if (visible) {
//                CenterToast(viewModel)
//            }
        },
        topControls = { _, visible ->
            AnimatedVisibility (
                visible = visible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(initialOffsetY = { fullHeight -> -fullHeight },),
                exit = slideOutVertically(targetOffsetY = { fullHeight -> -fullHeight })
//                enter = fadeIn(),
//                exit = fadeOut()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        TitleText(viewModel.media.title, size = TextSize.Large, color = Color.White )
                        if (viewModel.episodes.isNotEmpty() && viewModel.media.fileName.isNotBlank()) {
                            LabelText(viewModel.media.fileName, color = Color.White)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconBtn(Icons.Default.Menu, { viewModel.togglePanel() })
                    }
                }
            }
        },
        bottomControls = { _, visible ->
            AnimatedVisibility (
                visible = visible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(),   // 默认入场：淡入
                exit = fadeOut()    // 默认出场：淡出
            ) {
                BottomControls(viewModel)
            }
        }
    )
}