package com.felix.bestfelix.ui.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Habillage du fil : par-dessus une vidéo, on ne sait jamais si le fond est clair ou sombre.
 * Les commandes sont donc blanches sur une pastille sombre translucide, jamais sur la couleur
 * du thème — c'est le seul écran de l'appli qui échappe à la charte lavande, et c'est voulu.
 */

/** Dégradé du bas de page : rend le titre lisible quelle que soit l'image. */
val FadeToBlack: Brush = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
)

/** Dégradé du haut de page, pour la barre de commandes. */
val FadeFromBlack: Brush = Brush.verticalGradient(
    colors = listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent),
)

@Composable
fun FeedIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    active: Boolean = false,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .background(
                color = if (active) Color.White.copy(alpha = 0.22f) else Color.Transparent,
                shape = CircleShape,
            ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Bouton plein sur fond vidéo : blanc sur noir, le seul contraste garanti. */
@Composable
fun FeedTextButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.padding(top = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color.Black,
        ),
    ) {
        Text(label)
    }
}
