package com.felix.bestfelix.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.felix.bestfelix.data.db.entity.FeedVideoEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

@Dao
interface FeedVideoDao {

    /** Les plus récemment importées en tête : le fil ouvre sur ce qu'on vient d'ajouter. */
    @Query("SELECT * FROM feed_videos ORDER BY addedAt DESC, id DESC")
    fun observeVideos(): Flow<List<FeedVideoEntity>>

    @Query("SELECT * FROM feed_videos WHERE id = :id")
    suspend fun getById(id: Long): FeedVideoEntity?

    /** IGNORE : un doublon d'URI renvoie -1 au lieu d'écraser la vidéo déjà dans le fil. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(video: FeedVideoEntity): Long

    @Upsert
    suspend fun upsert(video: FeedVideoEntity)

    @Delete
    suspend fun delete(video: FeedVideoEntity)

    @Query("UPDATE feed_videos SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE feed_videos SET playCount = playCount + 1, lastPlayedAt = :at WHERE id = :id")
    suspend fun markPlayed(id: Long, at: Instant)

    @Query("UPDATE feed_videos SET thumbName = :thumbName WHERE id = :id")
    suspend fun setThumb(id: Long, thumbName: String?)
}
