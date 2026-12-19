package com.felix.bestfelix.data.repository

import android.net.Uri
import com.felix.bestfelix.data.db.dao.FeedVideoDao
import com.felix.bestfelix.data.db.entity.FeedVideoEntity
import com.felix.bestfelix.data.feed.VideoImporter
import com.felix.bestfelix.data.mapper.toDomain
import com.felix.bestfelix.data.mapper.toEntity
import com.felix.bestfelix.domain.model.FeedVideo
import com.felix.bestfelix.domain.repository.FeedRepository
import com.felix.bestfelix.domain.repository.ImportResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedRepositoryImpl @Inject constructor(
    private val dao: FeedVideoDao,
    private val importer: VideoImporter,
) : FeedRepository {

    override fun observeVideos(): Flow<List<FeedVideo>> =
        dao.observeVideos().map { videos -> videos.map { it.toDomain() } }

    /**
     * L'ordre compte : on prend d'abord la permission persistante, et seulement ensuite on
     * enregistre. Une ligne en base pointant sur une URI qu'on n'a pas le droit de lire
     * serait une vidéo noire dans le fil.
     */
    override suspend fun import(uris: List<String>): ImportResult = withContext(Dispatchers.IO) {
        var added = 0
        var duplicates = 0
        var failed = 0

        uris.forEach { raw ->
            val uri = Uri.parse(raw)
            if (!importer.takePermission(uri)) {
                failed++
                return@forEach
            }
            val probe = importer.probe(uri)
            val id = dao.insert(
                FeedVideoEntity(
                    uri = raw,
                    title = probe.title,
                    durationMs = probe.durationMs,
                    addedAt = Instant.now(),
                ),
            )
            if (id == -1L) {
                // Déjà dans le fil : on garde la permission, elle sert à l'originale.
                duplicates++
                return@forEach
            }
            added++
            // La vignette est un confort : son échec ne remet pas l'import en cause.
            val thumb = importer.extractThumb(uri, "$id-${UUID.randomUUID()}.jpg")
            if (thumb != null) dao.setThumb(id, thumb)
        }

        ImportResult(added = added, duplicates = duplicates, failed = failed)
    }

    override suspend fun rename(id: Long, title: String) {
        val clean = title.trim().takeIf { it.isNotEmpty() } ?: return
        val video = dao.getById(id) ?: return
        dao.upsert(video.copy(title = clean))
    }

    override suspend fun setFavorite(id: Long, favorite: Boolean) {
        dao.setFavorite(id, favorite)
    }

    override suspend fun markPlayed(id: Long) {
        dao.markPlayed(id, Instant.now())
    }

    override suspend fun remove(video: FeedVideo) = withContext(Dispatchers.IO) {
        dao.delete(video.toEntity())
        importer.deleteThumb(video.thumbName)
        importer.releasePermission(Uri.parse(video.uri))
    }
}
