package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites")
data class FavoriteEntity(
  @PrimaryKey val audioId: Long,
  val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(
  tableName = "playlist_tracks",
  primaryKeys = ["playlistId", "audioId"],
  foreignKeys = [
    ForeignKey(
      entity = PlaylistEntity::class,
      parentColumns = ["id"],
      childColumns = ["playlistId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [Index("playlistId"), Index("audioId")]
)
data class PlaylistTrackEntity(
  val playlistId: Long,
  val audioId: Long,
  val sortOrder: Int
)

@Entity(tableName = "custom_eq_presets")
data class CustomEqPresetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val bandLevelsCsv: String,
  val bassStrength: Int
)

data class PlaylistWithTrackIds(
  val id: Long,
  val name: String,
  val createdAt: Long,
  val trackIds: List<Long>
)

@Dao
interface AudioProDao {
  // Favorites
  @Query("SELECT audioId FROM favorites ORDER BY addedAt DESC")
  fun observeFavoriteIds(): Flow<List<Long>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavorite(favorite: FavoriteEntity)

  @Query("DELETE FROM favorites WHERE audioId = :audioId")
  suspend fun deleteFavorite(audioId: Long)

  // Playlists
  @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
  fun observePlaylists(): Flow<List<PlaylistEntity>>

  @Query("SELECT * FROM playlist_tracks ORDER BY sortOrder ASC")
  fun observeAllPlaylistTracks(): Flow<List<PlaylistTrackEntity>>

  @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY sortOrder ASC")
  fun observeTracksForPlaylist(playlistId: Long): Flow<List<PlaylistTrackEntity>>

  @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM playlist_tracks WHERE playlistId = :playlistId")
  suspend fun getMaxSortOrder(playlistId: Long): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlaylist(playlist: PlaylistEntity): Long

  @Query("UPDATE playlists SET name = :name WHERE id = :playlistId")
  suspend fun renamePlaylist(playlistId: Long, name: String)

  @Query("DELETE FROM playlists WHERE id = :playlistId")
  suspend fun deletePlaylist(playlistId: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertPlaylistTrack(entry: PlaylistTrackEntity)

  @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND audioId = :audioId")
  suspend fun removeTrackFromPlaylist(playlistId: Long, audioId: Long)

  @Query("UPDATE playlist_tracks SET sortOrder = :sortOrder WHERE playlistId = :playlistId AND audioId = :audioId")
  suspend fun updateTrackOrder(playlistId: Long, audioId: Long, sortOrder: Int)

  @Transaction
  suspend fun reorderPlaylistTracks(playlistId: Long, orderedAudioIds: List<Long>) {
    orderedAudioIds.forEachIndexed { index, audioId ->
      updateTrackOrder(playlistId, audioId, index)
    }
  }

  // Custom Equalizer Presets
  @Query("SELECT * FROM custom_eq_presets ORDER BY id DESC")
  fun observeCustomEqPresets(): Flow<List<CustomEqPresetEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCustomEqPreset(preset: CustomEqPresetEntity): Long

  @Query("DELETE FROM custom_eq_presets WHERE id = :id")
  suspend fun deleteCustomEqPreset(id: Long)
}

@Database(
  entities = [
    FavoriteEntity::class,
    PlaylistEntity::class,
    PlaylistTrackEntity::class,
    CustomEqPresetEntity::class
  ],
  version = 1,
  exportSchema = false
)
abstract class AudioProDatabase : RoomDatabase() {
  abstract fun audioProDao(): AudioProDao

  companion object {
    @Volatile private var instance: AudioProDatabase? = null

    fun getInstance(context: Context): AudioProDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          AudioProDatabase::class.java,
          "audio_pro.db"
        ).build().also { instance = it }
      }
    }
  }
}
