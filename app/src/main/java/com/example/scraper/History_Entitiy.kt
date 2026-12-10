package com.example.scraper

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "search_history")
data class HistoryEntity(
        @PrimaryKey
        val username: String,
        val fullName : String?,
        val profilePicture: String? = null,
        val takenAt : Long
)