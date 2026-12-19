package com.felix.bestfelix.ui.components.mascot

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.felix.bestfelix.ui.theme.BestFelixTheme
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * La Pousse : une petite plante dessinée entièrement en [Canvas], sans aucune image matricielle.
 * Elle grandit avec le niveau ([stage]) et change de tête selon la journée ([mood]).
 *
 * Tout est exprimé en fractions du côté le plus court, pour rester lisible de 48 dp à 160 dp.
 * Passer une nouvelle valeur à [bounceOn] déclenche le petit rebond de validation.
 */
@Composable
fun Mascot(
    stage: MascotStage,
    mood: MascotMood,
    modifier: Modifier = Modifier,
    bounceOn: Any? = null,
) {
    val accents = BestFelixTheme.accents
    val animated = animationsAllowed()

    // Balancement au repos : un cycle complet de 3,5 s.
    val sway = if (animated) {
        val transition = rememberInfiniteTransition(label = "pousse")
        val value by transition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1750),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "balancement",
        )
        value
    } else {
        0f
    }

    val spec = tween<Float>(durationMillis = if (animated) 600 else 0)
    val wilt by animateFloatAsState(
        targetValue = if (mood == MascotMood.WILTED) 1f else 0f,
        animationSpec = spec,
        label = "fanaison",
    )
    val glow by animateFloatAsState(
        targetValue = if (mood == MascotMood.RADIANT) 1f else 0f,
        animationSpec = spec,
        label = "halo",
    )
    val smile by animateFloatAsState(
        targetValue = when (mood) {
            MascotMood.NEUTRAL -> 0f
            MascotMood.HAPPY -> 0.6f
            MascotMood.RADIANT -> 1f
            MascotMood.WILTED -> -1f
        },
        animationSpec = spec,
        label = "sourire",
    )

    // Rebond à la validation d'une habitude, jamais au premier affichage.
    val bounce = remember { Animatable(1f) }
    var seen by remember { mutableStateOf(false) }
    LaunchedEffect(bounceOn) {
        if (!seen) {
            seen = true
            return@LaunchedEffect
        }
        if (!animated) return@LaunchedEffect
        bounce.animateTo(1.14f, tween(140))
        bounce.animateTo(1f, tween(260))
    }

    val leafColor = lerp(accents.greenFill, accents.mascotSoil, 0.45f * wilt)
    val description = stage.describe(mood)

    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        val side = size.minDimension
        val originX = (size.width - side) / 2f
        val originY = (size.height - side) / 2f
        fun at(x: Float, y: Float) = Offset(originX + x * side, originY + y * side)
        fun u(value: Float) = value * side

        // La butte de terre ne bouge pas : c'est le sol.
        drawArc(
            color = accents.mascotSoil,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = at(0.16f, 0.78f),
            size = Size(u(0.68f), u(0.24f)),
        )

        val pivot = at(0.5f, BASE_Y)

        if (glow > 0.01f) {
            drawHalo(accents.reward, pivot, side, glow, stage)
        }

        scale(bounce.value, bounce.value, pivot) {
            rotate(sway * 2.5f + wilt * 4f, pivot) {
                drawPlant(
                    stage = stage,
                    at = ::at,
                    u = ::u,
                    wilt = wilt,
                    leafColor = leafColor,
                    seedColor = lerp(accents.reward, accents.mascotSoil, 0.45f * wilt),
                    faceColor = accents.mascotFace,
                    smile = smile,
                )
            }
        }

        if (glow > 0.01f) {
            drawSparkles(accents.reward, ::at, ::u, glow, stage)
        }
    }
}

/** Base commune de toutes les tiges, juste au-dessus de la butte. */
private const val BASE_Y = 0.86f

// --- Géométrie -------------------------------------------------------------------------------

private class Stem(
    val fromX: Float,
    val fromY: Float,
    val toX: Float,
    val toY: Float,
    val width: Float,
)

private class Leaf(
    val baseX: Float,
    val baseY: Float,
    val tipX: Float,
    val tipY: Float,
    val width: Float,
)

private class Blob(val x: Float, val y: Float, val radius: Float)

private class StageShape(
    val stems: List<Stem>,
    val leaves: List<Leaf>,
    val crown: List<Blob> = emptyList(),
    val seed: Blob? = null,
    /** Feuille qui porte le visage : il suit sa chute au lieu de flotter à côté. */
    val mainLeaf: Int? = null,
    val faceX: Float,
    val faceY: Float,
    val faceScale: Float,
)

private fun shapeOf(stage: MascotStage): StageShape = when (stage) {
    // Une graine qui pointe hors de la terre, avec un mini-germe.
    MascotStage.SEED -> StageShape(
        stems = listOf(Stem(0.5f, 0.74f, 0.545f, 0.60f, 0.032f)),
        leaves = listOf(Leaf(0.54f, 0.635f, 0.68f, 0.565f, 0.034f)),
        seed = Blob(0.5f, 0.775f, 0.095f),
        faceX = 0.5f,
        faceY = 0.785f,
        faceScale = 1.0f,
    )
    // Une tige courte, deux feuilles.
    MascotStage.SPROUT -> StageShape(
        stems = listOf(Stem(0.5f, BASE_Y, 0.5f, 0.52f, 0.05f)),
        leaves = listOf(
            Leaf(0.5f, 0.665f, 0.745f, 0.575f, 0.062f),
            Leaf(0.5f, 0.60f, 0.275f, 0.465f, 0.078f),
        ),
        mainLeaf = 1,
        faceX = 0.385f,
        faceY = 0.535f,
        faceScale = 0.80f,
    )
    // Tige plus haute, quatre feuilles.
    MascotStage.PLANT -> StageShape(
        stems = listOf(Stem(0.5f, BASE_Y, 0.5f, 0.38f, 0.055f)),
        leaves = listOf(
            Leaf(0.5f, 0.705f, 0.755f, 0.645f, 0.058f),
            Leaf(0.5f, 0.635f, 0.255f, 0.565f, 0.062f),
            Leaf(0.5f, 0.525f, 0.745f, 0.425f, 0.068f),
            Leaf(0.5f, 0.455f, 0.275f, 0.315f, 0.082f),
        ),
        mainLeaf = 3,
        faceX = 0.385f,
        faceY = 0.385f,
        faceScale = 0.84f,
    )
    // Plusieurs tiges, feuillage plus dense.
    MascotStage.SHRUB -> StageShape(
        stems = listOf(
            Stem(0.5f, BASE_Y, 0.5f, 0.34f, 0.05f),
            Stem(0.5f, 0.835f, 0.33f, 0.47f, 0.038f),
            Stem(0.5f, 0.835f, 0.67f, 0.51f, 0.038f),
        ),
        leaves = listOf(
            Leaf(0.5f, 0.665f, 0.29f, 0.615f, 0.058f),
            Leaf(0.5f, 0.565f, 0.735f, 0.455f, 0.066f),
            Leaf(0.5f, 0.485f, 0.275f, 0.375f, 0.066f),
            Leaf(0.345f, 0.515f, 0.165f, 0.425f, 0.052f),
            Leaf(0.655f, 0.555f, 0.835f, 0.49f, 0.052f),
            Leaf(0.5f, 0.42f, 0.5f, 0.225f, 0.088f),
        ),
        mainLeaf = 5,
        faceX = 0.5f,
        faceY = 0.325f,
        faceScale = 0.86f,
    )
    // Petit arbre : tronc fin, couronne de feuilles.
    MascotStage.TREE -> StageShape(
        stems = listOf(
            Stem(0.5f, BASE_Y, 0.5f, 0.47f, 0.062f),
            Stem(0.5f, 0.68f, 0.355f, 0.575f, 0.034f),
            Stem(0.5f, 0.635f, 0.645f, 0.545f, 0.034f),
        ),
        leaves = emptyList(),
        crown = listOf(
            Blob(0.5f, 0.45f, 0.125f),
            Blob(0.325f, 0.40f, 0.135f),
            Blob(0.675f, 0.40f, 0.135f),
            Blob(0.5f, 0.305f, 0.185f),
        ),
        faceX = 0.5f,
        faceY = 0.315f,
        faceScale = 1.0f,
    )
}

// --- Dessin ----------------------------------------------------------------------------------

private fun DrawScope.drawPlant(
    stage: MascotStage,
    at: (Float, Float) -> Offset,
    u: (Float) -> Float,
    wilt: Float,
    leafColor: Color,
    seedColor: Color,
    faceColor: Color,
    smile: Float,
) {
    val shape = shapeOf(stage)

    // Fanée : les tiges se courbent et les feuilles tombent.
    val droop = wilt * 0.085f
    val lean = wilt * 0.05f

    shape.stems.forEach { stem ->
        val from = at(stem.fromX, stem.fromY)
        val to = at(stem.toX + lean, stem.toY + droop)
        val bend = u(wilt * 0.07f)
        val mid = Offset((from.x + to.x) / 2f, (from.y + to.y) / 2f)
        val path = Path().apply {
            moveTo(from.x, from.y)
            quadraticTo(mid.x + bend, mid.y, to.x, to.y)
        }
        drawPath(
            path = path,
            color = leafColor,
            style = Stroke(width = u(stem.width), cap = StrokeCap.Round),
        )
    }

    shape.seed?.let { seed ->
        drawCircle(color = seedColor, radius = u(seed.radius), center = at(seed.x, seed.y))
    }

    shape.leaves.forEach { leaf ->
        val tip = droopedTip(leaf, wilt)
        drawPath(
            path = leafPath(
                base = at(leaf.baseX, leaf.baseY),
                tip = at(tip.x, tip.y),
                width = u(leaf.width),
            ),
            color = leafColor,
        )
    }

    shape.crown.forEach { blob ->
        drawCircle(
            color = leafColor,
            radius = u(blob.radius),
            center = at(blob.x + lean * 0.5f, blob.y + droop),
        )
    }

    val faceCenter = when {
        // La graine reste plantée : son visage ne tombe pas avec le feuillage.
        shape.seed != null -> at(shape.seed.x, shape.seed.y)
        shape.mainLeaf != null -> {
            val leaf = shape.leaves[shape.mainLeaf]
            val tip = droopedTip(leaf, wilt)
            at(
                leaf.baseX + (tip.x - leaf.baseX) * 0.45f,
                leaf.baseY + (tip.y - leaf.baseY) * 0.45f,
            )
        }
        else -> at(shape.faceX + lean * 0.5f, shape.faceY + droop)
    }
    drawFace(
        center = faceCenter,
        unit = u(shape.faceScale),
        smile = smile,
        wilt = wilt,
        color = faceColor,
    )
}

/**
 * Fanée, une feuille pivote autour de sa base vers le bas au lieu de s'écraser : une feuille
 * verticale qui ne ferait que descendre se replierait sur elle-même.
 */
private fun droopedTip(leaf: Leaf, wilt: Float): Offset {
    val dx = leaf.tipX - leaf.baseX
    val dy = leaf.tipY - leaf.baseY
    val length = hypot(dx, dy) * (1f - 0.08f * wilt)
    val angle = atan2(dy, dx)
    val side = if (dx < 0f) -1f else 1f
    val target = atan2(0.45f, 0.9f * side)
    var delta = target - angle
    val turn = (2.0 * PI).toFloat()
    while (delta > PI) delta -= turn
    while (delta < -PI) delta += turn
    val drooped = angle + delta * wilt
    return Offset(leaf.baseX + cos(drooped) * length, leaf.baseY + sin(drooped) * length)
}

/** Une feuille : deux courbes quadratiques symétriques autour de l'axe base → pointe. */
private fun leafPath(base: Offset, tip: Offset, width: Float): Path {
    val dx = tip.x - base.x
    val dy = tip.y - base.y
    val length = hypot(dx, dy).coerceAtLeast(0.0001f)
    val nx = -dy / length
    val ny = dx / length
    val midX = (base.x + tip.x) / 2f
    val midY = (base.y + tip.y) / 2f
    return Path().apply {
        moveTo(base.x, base.y)
        quadraticTo(midX + nx * width * 2f, midY + ny * width * 2f, tip.x, tip.y)
        quadraticTo(midX - nx * width * 2f, midY - ny * width * 2f, base.x, base.y)
        close()
    }
}

/** Visage minimal : deux yeux et une petite bouche. [smile] va de −1 (triste) à 1 (rayonnant). */
private fun DrawScope.drawFace(
    center: Offset,
    unit: Float,
    smile: Float,
    wilt: Float,
    color: Color,
) {
    val eyeDx = unit * 0.034f
    val eyeY = center.y - unit * 0.014f
    val eyeRadius = unit * 0.0155f

    // Yeux ronds au repos, petits arcs tristes quand la Pousse fane : on croise les deux.
    val open = 1f - wilt
    if (open > 0.01f) {
        drawCircle(color.copy(alpha = open), eyeRadius, Offset(center.x - eyeDx, eyeY))
        drawCircle(color.copy(alpha = open), eyeRadius, Offset(center.x + eyeDx, eyeY))
    }
    if (wilt > 0.01f) {
        val stroke = Stroke(width = unit * 0.013f, cap = StrokeCap.Round)
        listOf(-eyeDx, eyeDx).forEach { dx ->
            val path = Path().apply {
                moveTo(center.x + dx - eyeRadius * 1.4f, eyeY - eyeRadius * 0.6f)
                quadraticTo(center.x + dx, eyeY + eyeRadius * 1.4f, center.x + dx + eyeRadius * 1.4f, eyeY - eyeRadius * 0.6f)
            }
            drawPath(path, color.copy(alpha = wilt), style = stroke)
        }
    }

    val mouthHalf = unit * 0.029f
    val mouthY = center.y + unit * 0.026f
    val mouth = Path().apply {
        moveTo(center.x - mouthHalf, mouthY)
        quadraticTo(center.x, mouthY + unit * 0.034f * smile, center.x + mouthHalf, mouthY)
    }
    drawPath(mouth, color, style = Stroke(width = unit * 0.014f, cap = StrokeCap.Round))
}

/** Halo or de l'humeur rayonnante : un dégradé radial, pour qu'il n'ait aucun bord visible. */
private fun DrawScope.drawHalo(
    gold: Color,
    pivot: Offset,
    side: Float,
    glow: Float,
    stage: MascotStage,
) {
    val shape = shapeOf(stage)
    val center = Offset(
        pivot.x + (shape.faceX - 0.5f) * side,
        pivot.y + (shape.faceY - BASE_Y) * side,
    )
    val radius = side * 0.44f
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to gold.copy(alpha = 0.26f * glow),
                0.45f to gold.copy(alpha = 0.13f * glow),
                1f to Color.Transparent,
            ),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

/** Petites étincelles or autour de la Pousse rayonnante. */
private fun DrawScope.drawSparkles(
    gold: Color,
    at: (Float, Float) -> Offset,
    u: (Float) -> Float,
    glow: Float,
    stage: MascotStage,
) {
    val shape = shapeOf(stage)
    val positions = listOf(
        Triple(shape.faceX - 0.30f, shape.faceY - 0.06f, 0.019f),
        Triple(shape.faceX + 0.29f, shape.faceY - 0.11f, 0.015f),
        Triple(shape.faceX + 0.21f, shape.faceY + 0.14f, 0.012f),
        Triple(shape.faceX - 0.22f, shape.faceY + 0.17f, 0.011f),
    )
    positions.forEach { (x, y, radius) ->
        if (y > 0.02f) {
            drawCircle(gold.copy(alpha = glow), u(radius), at(x, y))
        }
    }
}

// --- Réglages système et accessibilité -------------------------------------------------------

/** Si les animations sont coupées sur le téléphone, la Pousse reste statique. */
@Composable
private fun animationsAllowed(): Boolean {
    if (LocalInspectionMode.current) return false
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) > 0f
    }
}

private fun MascotStage.describe(mood: MascotMood): String {
    val plant = when (this) {
        MascotStage.SEED -> "graine"
        MascotStage.SPROUT -> "pousse"
        MascotStage.PLANT -> "plante"
        MascotStage.SHRUB -> "arbuste"
        MascotStage.TREE -> "arbre"
    }
    val state = when (mood) {
        MascotMood.NEUTRAL -> "au repos"
        MascotMood.HAPPY -> "contente"
        MascotMood.RADIANT -> "rayonnante"
        MascotMood.WILTED -> "fanée"
    }
    return "La Pousse, stade $plant, $state"
}
