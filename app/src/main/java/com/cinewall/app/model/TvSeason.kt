package com.cinewall.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_seasons")
data class TvSeason(
    @PrimaryKey
    val id: String,
    val mediaId: String,
    val session: Int,
    val episode: Int,
)
