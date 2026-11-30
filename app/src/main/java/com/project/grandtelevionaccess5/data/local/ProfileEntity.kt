package com.project.grandtelevionaccess5.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// TODO (Member 2): Create WatchlistEntity, ViewingProgressEntity, Dao, and RoomDatabase here
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarColorHex: String = "#4CAF50"
)
