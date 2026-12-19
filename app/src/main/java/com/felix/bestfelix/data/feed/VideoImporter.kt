package com.felix.bestfelix.data.feed

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/** Ce que l'import a pu apprendre d'un fichier vidéo avant de l'enregistrer. */
data class VideoProbe(
    val title: String,
    val durationMs: Long,
)

/**
 * Tout ce qui touche au `ContentResolver` pour le fil Boost : prendre et rendre les permissions
 * persistantes, lire le nom et la durée d'un document, en extraire une vignette.
 *
 * Les vidéos ne sont **pas** copiées dans l'appli : on garde l'URI et le droit de la lire.
 * C'est ce qui permet d'importer plusieurs gigaoctets sans gonfler l'appli, au prix d'une
 * dépendance au fichier d'origine — s'il est supprimé, la vidéo devient illisible.
 */
@Singleton
class VideoImporter @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val thumbDir: File get() = FeedThumbs.dir(context)

    /**
     * Rend l'accès à l'URI durable (il survit au redémarrage). Renvoie false si le système
     * refuse : l'URI n'est alors pas importable et on ne l'enregistre pas.
     */
    fun takePermission(uri: Uri): Boolean = runCatching {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
        true
    }.getOrDefault(false)

    fun releasePermission(uri: Uri) {
        runCatching {
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
    }

    /** Nom affichable et durée. Un échec de lecture ne fait pas échouer l'import. */
    fun probe(uri: Uri): VideoProbe {
        val duration = withRetriever(uri) { retriever ->
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } ?: 0L
        return VideoProbe(title = displayName(uri), durationMs = duration)
    }

    /**
     * Extrait une image du début de la vidéo et l'écrit en JPEG dans `filesDir/boost`.
     * Renvoie le nom du fichier, ou null si la vidéo n'a pas livré d'image.
     */
    fun extractThumb(uri: Uri, fileName: String): String? {
        val frame: Bitmap = withRetriever(uri) { retriever ->
            // Une seconde : la toute première image est souvent noire.
            retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
        } ?: return null

        val written = runCatching {
            thumbDir.mkdirs()
            FileOutputStream(File(thumbDir, fileName)).use { out ->
                frame.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }
        }.isSuccess
        frame.recycle()
        return fileName.takeIf { written }
    }

    fun deleteThumb(fileName: String?) {
        if (fileName == null) return
        runCatching { File(thumbDir, fileName).delete() }
    }

    /**
     * `MediaMetadataRetriever` n'est `AutoCloseable` qu'à partir d'Android 10 : on ferme donc
     * à la main pour ne pas fuiter sur le minimum supporté (Android 8).
     */
    private fun <T> withRetriever(uri: Uri, block: (MediaMetadataRetriever) -> T?): T? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            block(retriever)
        } catch (error: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun displayName(uri: Uri): String {
        val fromResolver = runCatching {
            context.contentResolver
                .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0) else null
                }
        }.getOrNull()
        val raw = fromResolver ?: uri.lastPathSegment?.substringAfterLast('/')
        return raw?.substringBeforeLast('.')?.replace('_', ' ')?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "Vidéo sans titre"
    }
}
