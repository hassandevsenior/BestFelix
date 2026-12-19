package com.felix.bestfelix.domain.model

import java.time.Instant

/**
 * Une vidéo du fil Boost : un document importé depuis le téléphone, gardé par son URI
 * persistante. L'appli ne copie pas le fichier — elle garde la permission de le lire.
 */
data class FeedVideo(
    val id: Long = 0,
    /** URI de document (`content://…`) sur laquelle une permission persistante a été prise. */
    val uri: String,
    val title: String,
    /** Durée en millisecondes, 0 si le lecteur n'a pas su la lire à l'import. */
    val durationMs: Long = 0,
    /** Nom du fichier de vignette dans `filesDir/boost`, null si l'extraction a échoué. */
    val thumbName: String? = null,
    val addedAt: Instant,
    val favorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Instant? = null,
)
