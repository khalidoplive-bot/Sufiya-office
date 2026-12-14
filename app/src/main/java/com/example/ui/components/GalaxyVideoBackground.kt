package com.example.ui.components

import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

@Composable
fun GalaxyVideoBackground(
modifier: Modifier = Modifier,
isPlaying: Boolean = true
) {
val context = LocalContext.current

val exoPlayer = remember(context) {
    ExoPlayer.Builder(context).build().apply {
        val videoUri = "android.resource://${context.packageName}/${com.example.R.raw.sufiya_background}"
        setMediaItem(MediaItem.fromUri(videoUri))
        repeatMode = Player.REPEAT_MODE_ONE
        volume = 0f
        prepare()
        playWhenReady = isPlaying
    }
}

DisposableEffect(exoPlayer, isPlaying) {
    exoPlayer.playWhenReady = isPlaying
    onDispose { }
}

DisposableEffect(exoPlayer) {
    onDispose {
        exoPlayer.release()
    }
}

Box(modifier = modifier.fillMaxSize()) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { viewContext ->
            PlayerView(viewContext).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                setShutterBackgroundColor(android.graphics.Color.BLACK)
                player = exoPlayer
            }
        },
        update = { playerView ->
            playerView.player = exoPlayer
        }
    )
}

}
