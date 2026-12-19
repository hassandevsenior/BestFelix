package com.felix.bestfelix.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Couleurs sémantiques que Material 3 ne fournit pas : la récompense (or) et la douleur (rouge),
 * plus les deux verts que le `ColorScheme` ne peut pas porter en même temps. On y accède via
 * [BestFelixTheme.accents].
 *
 * Chaque famille se décline en trois usages, parce qu'une seule teinte ne peut pas être à la fois
 * un aplat vif et un texte lisible sur fond clair :
 * - `…Fill` : aplat vif, sans texte par-dessus ;
 * - la couleur de base + `on…` : aplat qui porte un libellé ;
 * - `…Text` : texte ou icône sur un fond clair du thème ;
 * - `…Container` + `on…Container` : puce ou badge.
 */
@Immutable
data class Accents(
    /** Or vif : barre d'XP, bouton validé, badges gagnés, pastilles de série. */
    val reward: Color,
    val onReward: Color,
    val rewardContainer: Color,
    val onRewardContainer: Color,
    /** Chiffres et textes d'XP sur fond clair : l'or vif y est illisible. */
    val rewardText: Color,
    /** Rouge d'un aplat qui porte un libellé : bouton « J'ai rechuté ». */
    val pain: Color,
    val onPain: Color,
    /** Rouge vif d'un aplat sans texte : courbe en dette. */
    val painFill: Color,
    val painContainer: Color,
    val onPainContainer: Color,
    /** Texte rouge sur fond clair : dette, montant dû. */
    val painText: Color,
    /** Vert pelouse d'un aplat sans texte : barres de progression, anneau du jour. */
    val greenFill: Color,
    /** Texte ou icône verte sur fond clair : solde positif, crédit soldé. */
    val greenText: Color,
    /** Piste des barres de progression et des anneaux. */
    val neutralTrack: Color,
    /** Butte de terre de la Pousse. */
    val mascotSoil: Color,
    /** Trait du visage de la Pousse : lisible sur les feuilles vertes comme sur la graine or. */
    val mascotFace: Color,
)

internal val LightAccents = Accents(
    reward = GoldFill,
    onReward = LavenderOnSurface,
    rewardContainer = GoldContainer,
    onRewardContainer = GoldText,
    rewardText = GoldText,
    pain = RedButton,
    onPain = Color.White,
    painFill = RedFill,
    painContainer = RedContainer,
    onPainContainer = RedText,
    painText = RedText,
    greenFill = GreenFill,
    greenText = GreenText,
    neutralTrack = LavenderMid,
    mascotSoil = LavenderSoil,
    mascotFace = GreenOnDark,
)

internal val DarkAccents = Accents(
    reward = GoldFill,
    onReward = GoldContainerDark,
    rewardContainer = GoldContainerDark,
    onRewardContainer = GoldFill,
    rewardText = GoldFill,
    pain = RedDark,
    onPain = RedContainerDark,
    painFill = RedDark,
    painContainer = RedContainerDark,
    onPainContainer = RedDark,
    painText = RedDark,
    greenFill = GreenDark,
    greenText = GreenDark,
    neutralTrack = NightMid,
    mascotSoil = NightSoil,
    mascotFace = GreenOnDark,
)

internal val LocalAccents = staticCompositionLocalOf { LightAccents }
