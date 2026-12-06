package com.felix.bestfelix.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.felix.bestfelix.data.db.entity.BoostVideoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BoostVideoDao {

    /** Les plus récentes d'abord : une vidéo qu'on vient d'ajouter s'affiche tout de suite. */
    @Query("SELECT * FROM boost_videos ORDER BY addedAt DESC, id DESC")
    fun observeVideos(): Flow<List<BoostVideoEntity>>

    @Insert
    suspend fun insert(video: BoostVideoEntity): Long

    @Update
    suspend fun update(video: BoostVideoEntity)

    @Delete
    suspend fun delete(video: BoostVideoEntity)
}
