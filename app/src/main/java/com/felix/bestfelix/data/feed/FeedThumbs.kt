package com.felix.bestfelix.data.feed

import android.content.Context
import java.io.File

/**
 * Où vivent les vignettes du fil Boost. Un seul endroit sait le chemin : l'import qui les
 * écrit et l'interface qui les affiche passent tous les deux par ici.
 */
object FeedThumbs {

    private const val DIR = "boost"

    fun dir(context: Context): File = File(context.filesDir, DIR)

    fun file(context: Context, fileName: String): File = File(dir(context), fileName)
}
