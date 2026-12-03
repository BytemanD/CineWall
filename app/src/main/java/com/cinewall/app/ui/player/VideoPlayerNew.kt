package com.cinewall.app.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.media3.ui.compose.material3.Player
import androidx.media3.ui.compose.material3.PlayerDefaults.BottomControls
import com.cinewall.app.ui.components.IconBtn
import com.cinewall.app.ui.components.LabelText
import com.cinewall.app.ui.components.TextSize
import com.cinewall.app.ui.components.TitleText
import com.cinewall.app.ui.viewmodels.PlayerViewModel
import com.cinewall.app.ui.viewmodels.ScaleMode

/** 只负责把 ExoPlayer 的PlayerView挂到 Compose 树上，控制逻辑全部在 PlayerController。 */
@Composable
fun VideoPlayerNew(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    Player(
        player = viewModel.controller.player,
        modifier = Modifier.fillMaxSize(),
        showControls = viewModel.showControl.collectAsState().value,
        contentScale =
            when (viewModel.playerScale.collectAsState().value) {
                ScaleMode.FIT -> ContentScale.Fit
                ScaleMode.ZOOM -> ContentScale.Crop
                ScaleMode.FILL -> ContentScale.FillBounds
            },
        centerControls = { _, visible ->
//            if (visible) {
//                CenterToast(viewModel)
//            }
        },
        topControls = { _, visible ->
            AnimatedVisibility(
                visible = visible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(initialOffsetY = { fullHeight -> -fullHeight }),
                exit = slideOutVertically(targetOffsetY = { fullHeight -> -fullHeight }),
//                enter = fadeIn(),
//                exit = fadeOut()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        TitleText(viewModel.media.title, size = TextSize.Large, color = Color.White)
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
            AnimatedVisibility(
                visible = visible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn(), // 默认入场：淡入
                exit = fadeOut(), // 默认出场：淡出
            ) {
                BottomControls(viewModel)
            }
        },
    )
}
