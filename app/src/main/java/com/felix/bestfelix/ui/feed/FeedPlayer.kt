package com.felix.bestfelix.ui.feed

import android.graphics.Color as AndroidColor
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

/**
 * Un seul lecteur pour tout le fil : on lui change sa vidéo au changement de page plutôt que
 * d'en instancier un par page. Au-delà de deux ou trois décodeurs vidéo simultanés, les
 * téléphones d'entrée de gamme rendent la main.
 */
@Composable
fun rememberFeedPlayer(): ExoPlayer {
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context)
            .setAudioAttributes(AudioAttributes.DEFAULT, /* handleAudioFocus = */ true)
            // Un casque débranché met en pause au lieu de hurler dans le haut-parleur.
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                // Les vidéos courtes tournent en boucle : c'est le propre d'un fil.
                repeatMode = Player.REPEAT_MODE_ONE
            }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}

/** La dernière erreur de lecture, remise à zéro dès qu'une autre vidéo passe à l'antenne. */
@Composable
fun rememberPlayerError(player: ExoPlayer): PlaybackException? {
    var error by remember { mutableStateOf<PlaybackException?>(null) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(exception: PlaybackException) {
                error = exception
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                error = null
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    return error
}

/**
 * Avancement de la vidéo entre 0 et 1, rafraîchi quatre fois par seconde — assez pour une
 * ligne de progression, trop peu pour peser sur la batterie.
 */
@Composable
fun rememberProgress(player: ExoPlayer, playing: Boolean, key: Any?): Float {
    val progress by produceState(initialValue = 0f, player, playing, key) {
        while (true) {
            val duration = player.duration
            value = if (duration > 0 && duration != C.TIME_UNSET) {
                (player.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(250)
        }
    }
    return progress
}

/** La surface vidéo. Seule la page courante en porte une. */
@OptIn(UnstableApi::class)
@Composable
fun FeedSurface(
    player: ExoPlayer,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            PlayerView(context).apply {
                useController = false
                setShutterBackgroundColor(AndroidColor.BLACK)
                // FIT : on ne rogne pas la vidéo de quelqu'un pour remplir l'écran.
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        },
        update = { view -> view.player = player },
        onReset = { view -> view.player = null },
        onRelease = { view -> view.player = null },
    )
}

/** Met la vidéo [uri] à l'antenne et la lance. */
@Composable
fun PlayCurrent(player: ExoPlayer, uri: String?, muted: Boolean) {
    LaunchedEffect(uri) {
        if (uri == null) {
            player.stop()
            player.clearMediaItems()
            return@LaunchedEffect
        }
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.play()
    }
    LaunchedEffect(muted) {
        player.volume = if (muted) 0f else 1f
    }
}
