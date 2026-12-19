package com.felix.bestfelix.ui.feed

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.felix.bestfelix.domain.model.FeedVideo
import com.felix.bestfelix.ui.components.ConfirmDialog
import com.felix.bestfelix.ui.theme.BestFelixTheme

/**
 * Le fil Boost : des vidéos choisies par Félix, qu'on fait défiler verticalement. L'idée est
 * de prendre la place du défilement machinal des réseaux — donc pas de recommandation, pas
 * d'infini : seulement ce qui a été importé, et le compteur qui dit où on en est.
 */
@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var library by remember { mutableStateOf(false) }
    var pendingRemoval by remember { mutableStateOf<FeedVideo?>(null) }
    var paused by remember { mutableStateOf(false) }

    val player = rememberFeedPlayer()
    val error = rememberPlayerError(player)

    val pickVideos = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        viewModel.import(uris.map { it.toString() })
    }
    val openPicker = { pickVideos.launch(arrayOf("video/*")) }

    val pagerState = rememberPagerState(pageCount = { state.videos.size })
    val current = state.videos.getOrNull(pagerState.currentPage)

    // Changer de vidéo repart de zéro : plus de pause héritée de la page précédente.
    LaunchedEffect(current?.id) {
        paused = false
        current?.let(viewModel::markPlayed)
    }
    PlayCurrent(player = player, uri = current?.uri, muted = state.muted)
    LaunchedEffect(paused, current?.id) {
        if (paused) player.pause() else player.play()
    }

    // Quitter l'écran (onglet, appel, écran éteint) coupe le son : rien ne tourne en fond.
    LifecycleResumeEffect(player) {
        onPauseOrDispose { player.pause() }
    }

    LaunchedEffect(message) {
        val text = message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(text)
        viewModel.consumeMessage()
    }

    // Revenir en haut du fil quand on change de filtre ou qu'on relance l'aléatoire.
    LaunchedEffect(state.favoritesOnly, state.shuffled) {
        if (state.videos.isNotEmpty()) pagerState.scrollToPage(0)
    }

    val progress = rememberProgress(player = player, playing = !paused, key = current?.id)

    Scaffold(
        modifier = modifier,
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black),
        ) {
            when {
                state.loading -> CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center),
                )

                state.total == 0 -> FeedEmptyState(onImport = openPicker)

                state.videos.isEmpty() -> FeedEmptyFavorites(
                    onShowAll = viewModel::toggleFavoritesOnly,
                )

                else -> VerticalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { paused = !paused })
                        },
                    key = { page -> state.videos[page].id },
                ) { page ->
                    val video = state.videos[page]
                    FeedVideoPage(
                        video = video,
                        isCurrent = page == pagerState.currentPage,
                        playing = !paused,
                        progress = progress,
                        failed = page == pagerState.currentPage && error != null,
                        onToggleFavorite = { viewModel.toggleFavorite(video) },
                        onRemove = { pendingRemoval = video },
                        surface = { FeedSurface(player) },
                    )
                }
            }

            FeedTopBar(
                position = if (state.videos.isEmpty()) 0 else pagerState.currentPage + 1,
                count = state.videos.size,
                favoritesOnly = state.favoritesOnly,
                shuffled = state.shuffled,
                muted = state.muted,
                importing = state.importing,
                onToggleFavorites = viewModel::toggleFavoritesOnly,
                onToggleShuffle = viewModel::toggleShuffle,
                onToggleMute = viewModel::toggleMute,
                onOpenLibrary = { library = true },
                onImport = openPicker,
            )
        }
    }

    if (library) {
        FeedLibrarySheet(
            videos = state.videos,
            onDismiss = { library = false },
            onToggleFavorite = viewModel::toggleFavorite,
            onRename = viewModel::rename,
            onRemove = { video -> pendingRemoval = video },
            onImport = openPicker,
        )
    }

    pendingRemoval?.let { video ->
        ConfirmDialog(
            title = "Retirer du fil ?",
            message = "« ${video.title} » disparaît du fil Boost. " +
                "Le fichier vidéo lui-même n'est pas supprimé du téléphone.",
            confirmLabel = "Retirer",
            onConfirm = {
                viewModel.remove(video)
                pendingRemoval = null
            },
            onDismiss = { pendingRemoval = null },
        )
    }
}

@Composable
private fun FeedTopBar(
    position: Int,
    count: Int,
    favoritesOnly: Boolean,
    shuffled: Boolean,
    muted: Boolean,
    importing: Boolean,
    onToggleFavorites: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenLibrary: () -> Unit,
    onImport: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FadeFromBlack)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Boost",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Text(
                    text = when {
                        importing -> "Import en cours…"
                        count == 0 -> "Aucune vidéo"
                        else -> "$position / $count"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.7f),
                )
            }
            FeedIconButton(
                icon = if (favoritesOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (favoritesOnly) {
                    "Afficher toutes les vidéos"
                } else {
                    "N'afficher que les favorites"
                },
                onClick = onToggleFavorites,
                active = favoritesOnly,
                tint = if (favoritesOnly) BestFelixTheme.accents.painFill else Color.White,
            )
            FeedIconButton(
                icon = Icons.Rounded.Shuffle,
                contentDescription = if (shuffled) "Revenir à l'ordre d'import" else "Mélanger le fil",
                onClick = onToggleShuffle,
                active = shuffled,
            )
            FeedIconButton(
                icon = if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (muted) "Rétablir le son" else "Couper le son",
                onClick = onToggleMute,
                active = muted,
            )
            FeedIconButton(
                icon = Icons.Rounded.VideoLibrary,
                contentDescription = "Gérer les vidéos",
                onClick = onOpenLibrary,
            )
            FeedIconButton(
                icon = Icons.Rounded.Add,
                contentDescription = "Importer des vidéos",
                onClick = onImport,
            )
        }
    }
}

@Composable
private fun FeedEmptyState(onImport: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Ton fil est vide",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Text(
            text = "Importe les vidéos qui te mettent en marche : discours, séances, rappels. " +
                "Elles défileront ici, et nulle part ailleurs.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.75f),
        )
        FeedTextButton(label = "Importer des vidéos", onClick = onImport)
    }
}

@Composable
private fun FeedEmptyFavorites(onShowAll: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Aucune favorite",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        Text(
            text = "Touche le cœur sur une vidéo pour la garder sous la main.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.75f),
        )
        FeedTextButton(label = "Voir tout le fil", onClick = onShowAll)
    }
}
