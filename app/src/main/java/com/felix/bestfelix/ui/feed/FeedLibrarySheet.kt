package com.felix.bestfelix.ui.feed

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.felix.bestfelix.core.format.DateFormatFr
import com.felix.bestfelix.domain.model.FeedVideo
import com.felix.bestfelix.ui.theme.BestFelixTheme
import java.time.ZoneId

/**
 * La liste des vidéos du fil : renommer, mettre en favorite, retirer. C'est la vue « rangement »
 * du Boost — le fil lui-même reste une expérience plein écran sans réglages.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedLibrarySheet(
    videos: List<FeedVideo>,
    onDismiss: () -> Unit,
    onToggleFavorite: (FeedVideo) -> Unit,
    onRename: (FeedVideo, String) -> Unit,
    onRemove: (FeedVideo) -> Unit,
    onImport: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var renaming by remember { mutableStateOf<FeedVideo?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (videos.size <= 1) {
                    "${videos.size} vidéo dans le fil"
                } else {
                    "${videos.size} vidéos dans le fil"
                },
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) {
                Text("Importer d'autres vidéos")
            }
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(videos, key = { it.id }) { video ->
                    LibraryRow(
                        video = video,
                        onToggleFavorite = { onToggleFavorite(video) },
                        onRename = { renaming = video },
                        onRemove = { onRemove(video) },
                    )
                }
            }
        }
    }

    renaming?.let { video ->
        RenameDialog(
            video = video,
            onDismiss = { renaming = null },
            onConfirm = { title ->
                onRename(video, title)
                renaming = null
            },
        )
    }
}

@Composable
private fun LibraryRow(
    video: FeedVideo,
    onToggleFavorite: () -> Unit,
    onRename: () -> Unit,
    onRemove: () -> Unit,
) {
    val thumbnail = rememberThumbnail(video.thumbName, sampleSize = 4)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (thumbnail != null) {
                Image(
                    bitmap = thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Movie,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
            )
            Text(
                text = listOfNotNull(
                    formatDuration(video.durationMs),
                    "ajoutée le ${DateFormatFr.short(video.addedAt.atZone(ZoneId.systemDefault()).toLocalDate())}",
                ).joinToString(" · "),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        IconButton(onClick = onRename) {
            Icon(
                imageVector = Icons.Rounded.DriveFileRenameOutline,
                contentDescription = "Renommer",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Retirer du fil",
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun RenameDialog(
    video: FeedVideo,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var title by remember(video.id) { mutableStateOf(video.title) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renommer la vidéo") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Titre") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(title) },
                enabled = title.isNotBlank(),
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        },
    )
}
