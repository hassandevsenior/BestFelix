package com.felix.bestfelix.data.video

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Une vidéo copiée : le nom du fichier interne et un titre proposé (nom d'origine). */
data class StoredVideo(val fileName: String, val suggestedTitle: String)

/**
 * Garde les vidéos dans `filesDir/boost_videos`. Ce dossier est privé à l'appli : il n'apparaît
 * pas dans la galerie et ne disparaît pas si l'original est supprimé. Il est effacé à la
 * désinstallation, comme le reste des données.
 */
@Singleton
class VideoFileStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val directory: File
        get() = File(context.filesDir, DIRECTORY).apply { mkdirs() }

    fun fileFor(fileName: String): File = File(directory, fileName)

    /** Copie le contenu de [source] ; un fichier partiel est effacé en cas d'échec. */
    suspend fun copyIn(source: Uri): StoredVideo = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val displayName = resolver.query(source, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        val extension = resolver.getType(source)
            ?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            ?: displayName?.substringAfterLast('.', "")?.takeIf { it.isNotEmpty() }
            ?: "mp4"

        val fileName = "${UUID.randomUUID()}.$extension"
        val target = fileFor(fileName)
        val partial = File(directory, "$fileName.part")
        try {
            val input = resolver.openInputStream(source) ?: throw IOException("Vidéo illisible")
            input.use { stream ->
                partial.outputStream().use { output -> stream.copyTo(output, BUFFER_SIZE) }
            }
            if (!partial.renameTo(target)) throw IOException("Impossible d'enregistrer la vidéo")
        } catch (error: Exception) {
            partial.delete()
            target.delete()
            throw error
        }

        StoredVideo(
            fileName = fileName,
            suggestedTitle = displayName?.substringBeforeLast('.')?.takeIf { it.isNotBlank() } ?: "Vidéo boost",
        )
    }

    suspend fun delete(fileName: String) = withContext(Dispatchers.IO) {
        fileFor(fileName).delete()
    }

    private companion object {
        const val DIRECTORY = "boost_videos"
        const val BUFFER_SIZE = 256 * 1024
    }
}
