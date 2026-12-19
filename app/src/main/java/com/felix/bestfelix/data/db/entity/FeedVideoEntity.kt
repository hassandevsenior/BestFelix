package com.felix.bestfelix.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant

/**
 * `uri` est unique : réimporter deux fois la même vidéo ne la duplique pas dans le fil.
 */
@Entity(tableName = "feed_videos", indices = [Index(value = ["uri"], unique = true)])
data class FeedVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uri: String,
    val title: String,
    val durationMs: Long = 0,
    val thumbName: String? = null,
    val addedAt: Instant,
    val favorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Instant? = null,
)
