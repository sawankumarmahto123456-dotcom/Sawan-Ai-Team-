package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {
    // Projects
    @Query("SELECT * FROM creator_projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<CreatorProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: CreatorProjectEntity): Long

    @Update
    suspend fun updateProject(project: CreatorProjectEntity)

    @Query("DELETE FROM creator_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    // AI Tasks
    @Query("SELECT * FROM ai_tasks ORDER BY updatedAt DESC")
    fun observeTasks(): Flow<List<AiTaskEntity>>

    @Query("SELECT * FROM ai_tasks WHERE projectId = :projectId ORDER BY id ASC")
    fun observeTasksForProject(projectId: Long): Flow<List<AiTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: AiTaskEntity): Long

    @Update
    suspend fun updateTask(task: AiTaskEntity)

    @Query("DELETE FROM ai_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("DELETE FROM ai_tasks WHERE projectId = :projectId")
    suspend fun deleteTasksByProjectId(projectId: Long)

    // Thumbnails
    @Query("SELECT * FROM thumbnail_designs ORDER BY updatedAt DESC")
    fun observeThumbnails(): Flow<List<ThumbnailDesignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThumbnail(design: ThumbnailDesignEntity): Long

    @Query("DELETE FROM thumbnail_designs WHERE id = :id")
    suspend fun deleteThumbnailById(id: Long)

    // Media Assets
    @Query("SELECT * FROM media_assets ORDER BY addedAt DESC")
    fun observeMediaAssets(): Flow<List<MediaAssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaAsset(asset: MediaAssetEntity): Long

    @Query("DELETE FROM media_assets WHERE id = :id")
    suspend fun deleteMediaAssetById(id: Long)

    // Video Edit Projects
    @Query("SELECT * FROM video_edit_projects ORDER BY updatedAt DESC")
    fun observeVideoEditProjects(): Flow<List<VideoEditProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideoEditProject(project: VideoEditProjectEntity): Long

    @Query("DELETE FROM video_edit_projects WHERE id = :id")
    suspend fun deleteVideoEditProjectById(id: Long)

    // Calendar Items
    @Query("SELECT * FROM calendar_items ORDER BY id DESC")
    fun observeCalendarItems(): Flow<List<CalendarItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarItem(item: CalendarItemEntity): Long

    @Update
    suspend fun updateCalendarItem(item: CalendarItemEntity)

    @Query("DELETE FROM calendar_items WHERE id = :id")
    suspend fun deleteCalendarItemById(id: Long)

    // Local Email Accounts
    @Query("SELECT * FROM local_users WHERE email = :email LIMIT 1")
    suspend fun getLocalUserByEmail(email: String): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLocalUser(user: LocalUserEntity)
}
