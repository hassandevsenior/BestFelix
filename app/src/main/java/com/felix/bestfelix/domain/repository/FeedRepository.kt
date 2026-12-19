package com.felix.bestfelix.domain.repository

import com.felix.bestfelix.domain.model.FeedVideo
import kotlinx.coroutines.flow.Flow

interface FeedRepository {

    fun observeVideos(): Flow<List<FeedVideo>>

    /**
     * Importe des documents vidéo choisis par l'utilisateur et renvoie le nombre
     * réellement ajouté — les doublons et les URI illisibles ne comptent pas.
     */
    suspend fun import(uris: List<String>): ImportResult

    suspend fun rename(id: Long, title: String)

    suspend fun setFavorite(id: Long, favorite: Boolean)

    suspend fun markPlayed(id: Long)

    /** Retire la vidéo du fil : la permission de lecture est rendue, le fichier reste intact. */
    suspend fun remove(video: FeedVideo)
}

/** Bilan d'un import, pour pouvoir le dire à l'utilisateur sans mentir. */
data class ImportResult(
    val added: Int = 0,
    val duplicates: Int = 0,
    val failed: Int = 0,
)
