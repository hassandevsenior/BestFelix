package com.felix.bestfelix.ui.boost

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.felix.bestfelix.domain.model.BoostVideo
import com.felix.bestfelix.ui.components.ConfirmDialog

/** Modifier le titre et la raison d'une vidéo, ou la supprimer (avec confirmation). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoostVideoSheet(
    video: BoostVideo,
    onDismiss: () -> Unit,
    onSave: (BoostVideo) -> Unit,
    onDelete: (BoostVideo) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by rememberSaveable(video.id) { mutableStateOf(video.title) }
    var why by rememberSaveable(video.id) { mutableStateOf(video.why.orEmpty()) }
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text = "Modifier la vidéo", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Titre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = why,
                onValueChange = { why = it },
                label = { Text("Pourquoi elle me booste (optionnel)") },
                placeholder = { Text("Ex. : me rappelle pourquoi je lance ma boîte") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = {
                        onSave(
                            video.copy(
                                title = title.trim(),
                                why = why.trim().takeIf { it.isNotEmpty() },
                            ),
                        )
                        onDismiss()
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Enregistrer")
                }
                TextButton(onClick = { confirmDelete = true }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Supprimer cette vidéo ?",
            message = "« ${video.title} » sera effacée de l'appli. L'original dans ta galerie n'est pas touché.",
            confirmLabel = "Supprimer",
            onConfirm = {
                confirmDelete = false
                onDelete(video)
                onDismiss()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
