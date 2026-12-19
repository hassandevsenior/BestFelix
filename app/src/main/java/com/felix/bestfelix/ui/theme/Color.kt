package com.felix.bestfelix.ui.theme

import androidx.compose.ui.graphics.Color

// Identité : vert pelouse = structure et progression, or = récompense, rouge = douleur.
// Fond lavande très pâle en clair, « lavande nuit » en sombre.
// Les deux thèmes sont réglés à la main : le sombre n'est pas une inversion du clair.

// --- Vert pelouse (structure, progression) ---
/** Aplats sans texte par-dessus : barres de progression, anneau du jour, icône d'onglet actif. */
internal val GreenFill = Color(0xFF4C9A5B)

/**
 * Le vert à tout faire : aplat qui porte du texte blanc (6,47:1) **et** couleur de texte ou
 * d'icône sur n'importe quel fond clair du thème, conteneur vert compris (≥ 5,15:1).
 * Material n'a qu'un seul `primary` pour ces deux rôles, et les boutons plats comme les
 * libellés de dialogue l'utilisent comme couleur de texte : il doit passer dans les deux sens.
 */
internal val GreenText = Color(0xFF276B38)
internal val GreenContainer = Color(0xFFD6ECD9)
internal val GreenOnDark = Color(0xFF0E2414)

// --- Or (récompense : XP, séries, validations, niveau) ---
/** Remplissages uniquement : barre d'XP, bouton validé, badges gagnés, pastilles de série. */
internal val GoldFill = Color(0xFFF5B82E)

/** Chiffres et textes liés aux XP sur fond clair : l'or vif y est illisible. */
internal val GoldText = Color(0xFF8A5F00)
internal val GoldContainer = Color(0xFFFDF0CC)

// --- Rouge (douleur : rechutes, dettes, retards) ---
/** Aplats sans texte : courbe en dette, pastilles de solde négatif. */
internal val RedFill = Color(0xFFE5484D)

/** Aplats qui portent du texte blanc : bouton « J'ai rechuté ». Assombri pour 4,54:1. */
internal val RedButton = Color(0xFFD83B41)
internal val RedText = Color(0xFFC2333A)
internal val RedContainer = Color(0xFFFCE4E4)

// --- Neutres lavande, thème clair ---
internal val LavenderBackground = Color(0xFFF3F0FA)
internal val LavenderSurface = Color(0xFFFFFFFF)
internal val LavenderSurfaceLow = Color(0xFFF7F5FC)
internal val LavenderSurfaceContainer = Color(0xFFF0EDFA)
internal val LavenderMid = Color(0xFFE8E3F4)
internal val LavenderHighest = Color(0xFFE0D9F0)
internal val LavenderOutline = Color(0xFFD3CCE6)
internal val LavenderOutlineVariant = Color(0xFFE3DDF0)
internal val LavenderOnSurface = Color(0xFF1F1B2E)
internal val LavenderOnSurfaceVariant = Color(0xFF625B77)

/** Butte de terre de la Pousse en thème clair. */
internal val LavenderSoil = Color(0xFF8E84AD)

// --- Neutres « lavande nuit », thème sombre ---
internal val NightBackground = Color(0xFF17141F)
internal val NightSurfaceLowest = Color(0xFF120F19)
internal val NightSurfaceLow = Color(0xFF1E1A28)
internal val NightSurface = Color(0xFF211D2C)
internal val NightSurfaceContainer = Color(0xFF262131)
internal val NightMid = Color(0xFF2C2739)
internal val NightHighest = Color(0xFF332D42)
internal val NightOutline = Color(0xFF3B3550)
internal val NightOutlineVariant = Color(0xFF322C45)
internal val NightOnSurface = Color(0xFFECE8F5)
internal val NightOnSurfaceVariant = Color(0xFFA9A2BF)

/** Butte de terre de la Pousse en thème sombre. */
internal val NightSoil = Color(0xFF4A4361)

// --- Vert, or et rouge du thème sombre ---
internal val GreenDark = Color(0xFF6CC07C)
internal val GreenContainerDark = Color(0xFF24402B)
internal val GoldContainerDark = Color(0xFF3A2F12)
internal val RedDark = Color(0xFFFF6B6E)
internal val RedContainerDark = Color(0xFF3D1E21)
