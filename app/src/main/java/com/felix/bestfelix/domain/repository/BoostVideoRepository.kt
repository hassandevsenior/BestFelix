package com.felix.bestfelix.domain.repository

import com.felix.bestfelix.domain.model.BoostVideo
import kotlinx.coroutines.flow.Flow

/** Résultat d'un import : combien de vidéos ont été copiées, combien ont échoué. */
data class VideoImportResult(val added: Int, val failed: Int)

interface BoostVideoRepository {

    fun observeVideos(): Flow<List<BoostVideo>>

    /**
     * Copie chaque vidéo (URI `content://` renvoyée par le sélecteur) dans le stockage interne,
     * pour qu'elle reste disponible même si l'original est supprimé de la galerie.
     */
    suspend fun importVideos(sourceUris: List<String>): VideoImportResult

    suspend fun update(video: BoostVideo)

    /** Supprime la fiche et la copie du fichier. */
    suspend fun delete(video: BoostVideo)
}
