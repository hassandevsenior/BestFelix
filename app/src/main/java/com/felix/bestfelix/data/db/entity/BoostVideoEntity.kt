package com.felix.bestfelix.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * Une vidéo « boost ». Le fichier lui-même est copié dans le stockage interne de l'appli
 * (dossier boost_videos) : on ne garde ici que son nom, jamais un chemin absolu.
 */
@Entity(tableName = "boost_videos")
data class BoostVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val why: String? = null,
    val fileName: String,
    val addedAt: Instant,
)
