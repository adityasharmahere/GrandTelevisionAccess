package com.project.grandtelevionaccess5.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarColorHex: String = "#4CAF50",
    val tagline: String = "5-Star Binger"
)

@Entity(
    tableName = "watchlist",
    primaryKeys = ["profileId", "mediaId", "mediaType"]
)
data class WatchlistEntity(
    val profileId: Int,
    val mediaId: Int,
    val mediaType: String,
    val title: String,
    val posterUrl: String,
    val backdropUrl: String,
    val voteAverage: Double,
    val releaseYear: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "watch_progress",
    primaryKeys = ["profileId", "mediaId", "mediaType"]
)
data class WatchProgressEntity(
    val profileId: Int,
    val mediaId: Int,
    val mediaType: String,
    val title: String,
    val subtitle: String,
    val posterUrl: String,
    val backdropUrl: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val progressFraction: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0.05f, 1f) else 0f
}

@Dao
interface GtaDao {
    @Query("SELECT * FROM profiles ORDER BY id ASC")
    fun getAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Delete
    suspend fun deleteProfile(profile: ProfileEntity)

    @Query("SELECT * FROM watchlist WHERE profileId = :profileId ORDER BY addedAt DESC")
    fun getWatchlistForProfile(profileId: Int): Flow<List<WatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(item: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE profileId = :profileId AND mediaId = :mediaId AND mediaType = :mediaType")
    suspend fun removeFromWatchlist(profileId: Int, mediaId: Int, mediaType: String)

    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId ORDER BY updatedAt DESC")
    fun getContinueWatchingForProfile(profileId: Int): Flow<List<WatchProgressEntity>>

    @Query("SELECT * FROM watch_progress WHERE profileId = :profileId AND mediaId = :mediaId AND mediaType = :mediaType LIMIT 1")
    suspend fun getSavedProgress(profileId: Int, mediaId: Int, mediaType: String): WatchProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWatchProgress(progress: WatchProgressEntity)
}

@Database(
    entities = [ProfileEntity::class, WatchlistEntity::class, WatchProgressEntity::class],
    version = 2,
    exportSchema = false
)
abstract class GtaDatabase : RoomDatabase() {
    abstract fun gtaDao(): GtaDao

    companion object {
        @Volatile
        private var INSTANCE: GtaDatabase? = null

        fun getInstance(context: Context): GtaDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GtaDatabase::class.java,
                    "gta_tv_local.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}