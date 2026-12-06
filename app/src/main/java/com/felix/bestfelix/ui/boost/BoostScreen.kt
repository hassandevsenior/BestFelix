package com.felix.bestfelix.ui.boost

import android.graphics.Color as AndroidColor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.felix.bestfelix.domain.model.BoostVideo
import com.felix.bestfelix.ui.components.EmptyState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Mes vidéos « boost », à faire défiler verticalement comme un fil TikTok.
 * Une seule instance d'ExoPlayer, attachée à la page affichée ; la vidéo tourne en boucle.
 */
@Composable
fun BoostScreen(
    onBack: () -> Unit,
    viewModel: BoostViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<BoostVideo?>(null) }

    val pickVideos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
    ) { uris -> viewModel.import(uris.map(Uri::toString)) }
    val onAdd = {
        pickVideos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }

    val pagerState = rememberPagerState { state.videos.size }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is BoostEvent.Imported -> {
                    // Les nouvelles vidéos sont en tête de liste : on y remonte.
                    if (event.added > 0) scope.launch { pagerState.animateScrollToPage(0) }
                    snackbarHostState.showSnackbar(importMessage(event.added, event.failed))
                }
            }
        }
    }

    val showFeed = state.videos.isNotEmpty()
    LightSystemBarIcons(enabled = showFeed)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (showFeed) Color.Black else MaterialTheme.colorScheme.background),
    ) {
        when {
            state.loading -> Unit
            !showFeed -> Surface(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    BoostTopBar(
                        position = null,
                        importing = state.importing,
                        onBack = onBack,
                        onAdd = onAdd,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                    EmptyState(
                        icon = Icons.Outlined.VideoLibrary,
                        title = "Tes vidéos qui te boostent",
                        message = "Ajoute les vidéos qui te rappellent tes objectifs et te poussent à l'action. " +
                            "Elles sont copiées dans l'appli : elles restent là même si tu les effaces de ta galerie.",
                        actionLabel = "Ajouter des vidéos",
                        onAction = onAdd,
                    )
                }
            }
            else -> BoostFeed(
                videos = state.videos,
                pagerState = pagerState,
                importing = state.importing,
                onBack = onBack,
                onAdd = onAdd,
                onEdit = { editing = it },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 72.dp),
        )
    }

    editing?.let { video ->
        BoostVideoSheet(
            video = video,
            onDismiss = { editing = null },
            onSave = viewModel::update,
            onDelete = viewModel::delete,
        )
    }
}

@Composable
private fun BoostFeed(
    videos: List<BoostVideo>,
    pagerState: androidx.compose.foundation.pager.PagerState,
    importing: Int,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (BoostVideo) -> Unit,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val player = remember {
        ExoPlayer.Builder(context)
            // Prend le focus audio : la musique en cours se met en pause pendant la vidéo.
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true,
            )
            .build()
            .apply { repeatMode = Player.REPEAT_MODE_ONE }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    var userPaused by remember { mutableStateOf(false) }
    val current = videos.getOrNull(pagerState.settledPage)

    // Nouvelle page affichée : on charge sa vidéo et on la lance depuis le début.
    LaunchedEffect(current?.id) {
        userPaused = false
        if (current == null) {
            player.stop()
            player.clearMediaItems()
        } else {
            player.setMediaItem(MediaItem.fromUri(Uri.fromFile(File(current.filePath))))
            player.prepare()
            player.playWhenReady = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
    }

    // Pause quand l'appli passe en arrière-plan ou quand je tape sur la vidéo.
    LifecycleResumeEffect(player, userPaused) {
        if (!userPaused) player.play()
        onPauseOrDispose { player.pause() }
    }

    VerticalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        key = { index -> videos[index].id },
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        val video = videos[page]
        val isCurrent = page == pagerState.settledPage
        BoostPage(
            video = video,
            player = if (isCurrent) player else null,
            paused = isCurrent && userPaused,
            onTogglePause = { if (isCurrent) userPaused = !userPaused },
            onEdit = { onEdit(video) },
        )
    }

    BoostTopBar(
        position = "${pagerState.currentPage + 1} / ${videos.size}",
        importing = importing,
        onBack = onBack,
        onAdd = onAdd,
        contentColor = Color.White,
        modifier = Modifier.statusBarsPadding(),
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun BoostPage(
    video: BoostVideo,
    player: Player?,
    paused: Boolean,
    onTogglePause: () -> Unit,
    onEdit: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(onTogglePause) { detectTapGestures(onTap = { onTogglePause() }) },
    ) {
        // Première image en fond : la page n'est jamais noire pendant le défilement.
        VideoThumbnail(filePath = video.filePath, modifier = Modifier.fillMaxSize())

        if (player != null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        setShutterBackgroundColor(AndroidColor.TRANSPARENT)
                        keepScreenOn = true
                    }
                },
                update = { view -> view.player = player },
                onRelease = { view -> view.player = null },
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (paused) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "En pause",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(88.dp),
            )
        }

        // Titre et raison en bas, sur un dégradé pour rester lisibles sur n'importe quelle image.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 48.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    video.why?.let { why ->
                        Text(
                            text = why,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Modifier la vidéo",
                        tint = Color.White,
                    )
                }
            }
            if (player != null) PlaybackProgress(player = player)
        }
    }
}

@Composable
private fun PlaybackProgress(player: Player) {
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(player) {
        while (true) {
            val duration = player.duration
            progress = if (duration > 0) (player.currentPosition.toFloat() / duration).coerceIn(0f, 1f) else 0f
            delay(200)
        }
    }
    LinearProgressIndicator(
        progress = { progress },
        color = Color.White,
        trackColor = Color.White.copy(alpha = 0.25f),
        drawStopIndicator = {},
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp),
    )
}

@Composable
private fun VideoThumbnail(filePath: String, modifier: Modifier = Modifier) {
    val frame by produceState<ImageBitmap?>(initialValue = null, filePath) {
        value = withContext(Dispatchers.IO) { firstFrame(filePath) }
    }
    frame?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier,
        )
    }
}

private fun firstFrame(filePath: String): ImageBitmap? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(filePath)
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            retriever.getScaledFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 720, 1280)
        } else {
            retriever.getFrameAtTime(0)
        }
        bitmap?.asImageBitmap()
    } catch (error: Exception) {
        null
    } finally {
        runCatching { retriever.release() }
    }
}

@Composable
private fun BoostTopBar(
    position: String?,
    importing: Int,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retour",
                tint = contentColor,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Boost",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
            )
            if (position != null) {
                Text(
                    text = position,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor.copy(alpha = 0.8f),
                )
            }
        }
        if (importing > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    color = contentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (importing == 1) "Copie…" else "Copie de $importing vidéos…",
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor,
                )
            }
        }
        IconButton(onClick = onAdd) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Ajouter des vidéos",
                tint = contentColor,
            )
        }
    }
}

/** Icônes de la barre d'état en blanc sur le fond noir du fil, rétablies en quittant l'écran. */
@Composable
private fun LightSystemBarIcons(enabled: Boolean) {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    DisposableEffect(enabled, window) {
        val controller = WindowCompat.getInsetsController(window, view)
        val previousStatus = controller.isAppearanceLightStatusBars
        val previousNavigation = controller.isAppearanceLightNavigationBars
        if (enabled) {
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
        onDispose {
            controller.isAppearanceLightStatusBars = previousStatus
            controller.isAppearanceLightNavigationBars = previousNavigation
        }
    }
}

private fun importMessage(added: Int, failed: Int): String = buildString {
    append(
        when (added) {
            0 -> "Aucune vidéo ajoutée"
            1 -> "1 vidéo ajoutée"
            else -> "$added vidéos ajoutées"
        },
    )
    if (failed > 0) {
        append(" · ")
        append(if (failed == 1) "1 n'a pas pu être copiée" else "$failed n'ont pas pu être copiées")
        append(" (espace plein ?)")
    }
}
