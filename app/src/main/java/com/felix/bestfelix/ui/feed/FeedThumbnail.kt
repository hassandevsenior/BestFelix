package com.felix.bestfelix.ui.feed

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.felix.bestfelix.data.feed.FeedThumbs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Charge la vignette JPEG écrite à l'import. Décodée hors du fil principal et sous-échantillonnée :
 * une vignette n'occupe jamais tout un écran, inutile de la décoder en pleine résolution.
 */
@Composable
fun rememberThumbnail(thumbName: String?, sampleSize: Int = 2): ImageBitmap? {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, thumbName, sampleSize) {
        val name = thumbName
        if (name == null) {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            runCatching {
                val file = FeedThumbs.file(context, name)
                if (!file.exists()) return@runCatching null
                val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                BitmapFactory.decodeFile(file.path, options)?.asImageBitmap()
            }.getOrNull()
        }
    }
    return bitmap
}
