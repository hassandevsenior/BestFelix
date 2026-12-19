package com.felix.bestfelix.ui.feed

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.felix.bestfelix.domain.model.FeedVideo
import com.felix.bestfelix.ui.theme.BestFelixTheme

/**
 * Une page du fil. La page courante porte la surface vidéo ; les voisines n'affichent que leur
 * vignette, pour que le défilé reste fluide sans faire tourner plusieurs décodeurs.
 */
@Composable
fun FeedVideoPage(
    video: FeedVideo,
    isCurrent: Boolean,
    playing: Boolean,
    progress: Float,
    failed: Boolean,
    onToggleFavorite: () -> Unit,
    onRemove: () -> Unit,
    surface: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbnail = rememberThumbnail(video.thumbName)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // La vignette reste derrière la vidéo : elle bouche le noir du premier dixième de seconde.
        if (thumbnail != null) {
            Image(
                bitmap = thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (isCurrent && !failed) {
            surface()
        }

        if (failed) {
            UnavailableVideo(title = video.title, onRemove = onRemove)
        }

        // Pause : le symbole de lecture dit comment repartir.
        if (isCurrent && !playing && !failed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Reprendre",
                    tint = Color.White,
                    modifier = Modifier.size(72.dp),
                )
            }
        }

        // Rail d'actions : à droite, sous le pouce.
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (video.favorite) {
                        Icons.Rounded.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = if (video.favorite) {
                        "Retirer des favorites"
                    } else {
                        "Mettre en favorite"
                    },
                    tint = if (video.favorite) {
                        BestFelixTheme.accents.painFill
                    } else {
                        Color.White
                    },
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Retirer du fil",
                    tint = Color.White,
                )
            }
        }

        // Bas de page : titre, durée, avancement.
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(FadeToBlack)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 48.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 2,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                formatDuration(video.durationMs)?.let { duration ->
                    Text(
                        text = duration,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.75f),
                    )
                }
                if (video.playCount > 0) {
                    Text(
                        text = "vue ${video.playCount} fois",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.75f),
                    )
                }
            }
            if (isCurrent) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    drawStopIndicator = {},
                )
            }
        }
    }
}

/** Fichier déplacé, supprimé, ou permission révoquée : on le dit, et on propose de nettoyer. */
@Composable
private fun UnavailableVideo(title: String, onRemove: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.VideocamOff,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = "« $title » est illisible",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Le fichier a été déplacé, supprimé, ou l'appli a perdu le droit de le lire. " +
                "Retire-la du fil, puis réimporte-la si tu l'as toujours.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )
        FeedTextButton(label = "Retirer du fil", onClick = onRemove)
    }
}
