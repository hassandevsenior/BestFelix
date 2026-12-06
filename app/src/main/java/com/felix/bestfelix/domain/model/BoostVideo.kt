package com.felix.bestfelix.domain.model

import java.time.Instant

/**
 * Une vidéo choisie pour son effet : elle rappelle un objectif et pousse à l'action.
 * [filePath] pointe vers la copie gardée dans le stockage interne de l'appli.
 */
data class BoostVideo(
    val id: Long,
    val title: String,
    val why: String?,
    val filePath: String,
    val addedAt: Instant,
)
