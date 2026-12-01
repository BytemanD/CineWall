package com.cinewall.app.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cinewall.app.model.TvSeason
import kotlinx.coroutines.flow.Flow

@Dao
interface TvSeasonDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(items: List<TvSeason>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TvSeason)


    @Query("SELECT * FROM media_seasons WHERE mediaId = :id")
    fun getByMediaId(id: String): Flow<List<TvSeason>>

    @Query("DELETE FROM media_seasons WHERE mediaId = :id")
    suspend fun deleteByMediaId(id: String): Int

    @Query("DELETE FROM media_seasons")
    suspend fun deleteAll()
}
