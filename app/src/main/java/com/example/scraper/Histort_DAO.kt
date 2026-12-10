package com.example.scraper

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface Histort_DAO {
    @Query("SELECT * From search_history ORDER BY takenAt DESC")
    fun getHistory() : Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(items: HistoryEntity)

    @Query("DELETE From search_history WHERE username = :username")
    suspend fun deleteByUsername(username: String)

    @Query("DELETE From search_history")
    suspend fun clearAll()

}