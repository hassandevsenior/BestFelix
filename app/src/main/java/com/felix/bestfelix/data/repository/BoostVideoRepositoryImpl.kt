package com.felix.bestfelix.data.repository

import android.net.Uri
import com.felix.bestfelix.data.db.dao.BoostVideoDao
import com.felix.bestfelix.data.db.entity.BoostVideoEntity
import com.felix.bestfelix.data.video.VideoFileStore
import com.felix.bestfelix.domain.model.BoostVideo
import com.felix.bestfelix.domain.repository.BoostVideoRepository
import com.felix.bestfelix.domain.repository.VideoImportResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BoostVideoRepositoryImpl @Inject constructor(
    private val dao: BoostVideoDao,
    private val files: VideoFileStore,
) : BoostVideoRepository {

    override fun observeVideos(): Flow<List<BoostVideo>> =
        dao.observeVideos().map { videos -> videos.map { it.toDomain() } }

    override suspend fun importVideos(sourceUris: List<String>): VideoImportResult {
        var added = 0
        var failed = 0
        sourceUris.forEach { uri ->
            try {
                val stored = files.copyIn(Uri.parse(uri))
                try {
                    dao.insert(
                        BoostVideoEntity(
                            title = stored.suggestedTitle,
                            fileName = stored.fileName,
                            addedAt = Instant.now(),
                        ),
                    )
                } catch (error: Exception) {
                    files.delete(stored.fileName)
                    throw error
                }
                added++
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                // Espace plein, fichier introuvable… On continue avec les suivantes.
                failed++
            }
        }
        return VideoImportResult(added = added, failed = failed)
    }

    override suspend fun update(video: BoostVideo) {
        dao.update(video.toEntity())
    }

    override suspend fun delete(video: BoostVideo) {
        val entity = video.toEntity()
        dao.delete(entity)
        files.delete(entity.fileName)
    }

    private fun BoostVideoEntity.toDomain() = BoostVideo(
        id = id,
        title = title,
        why = why,
        filePath = files.fileFor(fileName).absolutePath,
        addedAt = addedAt,
    )

    private fun BoostVideo.toEntity() = BoostVideoEntity(
        id = id,
        title = title.trim(),
        why = why?.trim()?.takeIf { it.isNotEmpty() },
        fileName = File(filePath).name,
        addedAt = addedAt,
    )
}
