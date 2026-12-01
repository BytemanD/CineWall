package com.cinewall.app.ui.player

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView

/** 只负责把 ExoPlayer 的PlayerView挂到 Compose 树上，控制逻辑全部在 PlayerController。 */
@Composable
fun VideoPlayerNew(
    controller: PlayerController,
    modifier: Modifier = Modifier
) {
    Log.i("VideoPlayer", "player.hashCode: ${controller.player.hashCode()}")
    AndroidView(
        factory = { context ->
            PlayerView(context).apply {
                controller.bind(this)
            }
        },
        modifier = modifier.fillMaxSize()
    )
}
