package com.felix.bestfelix.ui.components.mascot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.felix.bestfelix.ui.theme.BestFelixTheme

/**
 * Planche de validation : les 5 stades × 4 humeurs, à relire d'un coup d'œil dans les deux thèmes.
 * Les animations sont coupées en preview, donc chaque case montre la pose de repos.
 */
@Composable
private fun MascotGrid() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Cell("")
                MascotMood.entries.forEach { mood -> Cell(mood.label) }
            }
            MascotStage.entries.forEach { stage ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Cell(stage.label)
                    MascotMood.entries.forEach { mood ->
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Mascot(
                                stage = stage,
                                mood = mood,
                                modifier = Modifier.size(84.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Cell(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.size(width = 62.dp, height = 20.dp),
    )
}

private val MascotStage.label: String
    get() = when (this) {
        MascotStage.SEED -> "Graine"
        MascotStage.SPROUT -> "Pousse"
        MascotStage.PLANT -> "Plante"
        MascotStage.SHRUB -> "Arbuste"
        MascotStage.TREE -> "Arbre"
    }

private val MascotMood.label: String
    get() = when (this) {
        MascotMood.NEUTRAL -> "Neutre"
        MascotMood.HAPPY -> "Contente"
        MascotMood.RADIANT -> "Rayonnante"
        MascotMood.WILTED -> "Fanée"
    }

@Preview(name = "La Pousse — thème clair", widthDp = 420, heightDp = 520, showBackground = true)
@Composable
private fun MascotGridLightPreview() {
    BestFelixTheme(darkTheme = false) { MascotGrid() }
}

@Preview(name = "La Pousse — thème sombre", widthDp = 420, heightDp = 520, showBackground = true)
@Composable
private fun MascotGridDarkPreview() {
    BestFelixTheme(darkTheme = true) { MascotGrid() }
}

/** Contrôle de lisibilité aux deux tailles extrêmes annoncées : 48 dp et 160 dp. */
@Preview(name = "La Pousse — 48 dp et 160 dp", widthDp = 300, heightDp = 200, showBackground = true)
@Composable
private fun MascotSizesPreview() {
    BestFelixTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Mascot(MascotStage.PLANT, MascotMood.HAPPY, Modifier.size(48.dp))
                Mascot(MascotStage.PLANT, MascotMood.HAPPY, Modifier.size(160.dp))
            }
        }
    }
}
