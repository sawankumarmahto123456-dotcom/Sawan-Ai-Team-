package com.example.data

import com.example.data.db.AiTaskEntity
import com.example.data.db.CalendarItemEntity
import com.example.data.db.CreatorProjectEntity
import com.example.data.db.MediaAssetEntity
import com.example.data.db.StudioDao
import com.example.data.db.ThumbnailDesignEntity
import com.example.data.db.VideoEditProjectEntity
import kotlinx.coroutines.flow.Flow

class StudioRepository(private val dao: StudioDao) {
    val projects: Flow<List<CreatorProjectEntity>> = dao.observeProjects()
    val tasks: Flow<List<AiTaskEntity>> = dao.observeTasks()
    val thumbnails: Flow<List<ThumbnailDesignEntity>> = dao.observeThumbnails()
    val mediaAssets: Flow<List<MediaAssetEntity>> = dao.observeMediaAssets()
    val videoEditProjects: Flow<List<VideoEditProjectEntity>> = dao.observeVideoEditProjects()
    val calendarItems: Flow<List<CalendarItemEntity>> = dao.observeCalendarItems()

    fun tasksForProject(projectId: Long): Flow<List<AiTaskEntity>> =
        dao.observeTasksForProject(projectId)

    suspend fun saveProject(project: CreatorProjectEntity): Long =
        dao.insertProject(project.copy(updatedAt = System.currentTimeMillis()))

    suspend fun updateProject(project: CreatorProjectEntity) =
        dao.updateProject(project.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteProject(projectId: Long) {
        dao.deleteTasksByProjectId(projectId)
        dao.deleteProjectById(projectId)
    }

    suspend fun saveTask(task: AiTaskEntity): Long =
        dao.insertTask(task.copy(updatedAt = System.currentTimeMillis()))

    suspend fun updateTask(task: AiTaskEntity) =
        dao.updateTask(task.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteTask(taskId: Long) = dao.deleteTaskById(taskId)

    suspend fun saveThumbnail(design: ThumbnailDesignEntity): Long =
        dao.insertThumbnail(design.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteThumbnail(id: Long) = dao.deleteThumbnailById(id)

    suspend fun saveMediaAsset(asset: MediaAssetEntity): Long = dao.insertMediaAsset(asset)
    suspend fun deleteMediaAsset(id: Long) = dao.deleteMediaAssetById(id)

    suspend fun saveVideoEditProject(project: VideoEditProjectEntity): Long =
        dao.insertVideoEditProject(project.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteVideoEditProject(id: Long) = dao.deleteVideoEditProjectById(id)

    suspend fun saveCalendarItem(item: CalendarItemEntity): Long = dao.insertCalendarItem(item)
    suspend fun updateCalendarItem(item: CalendarItemEntity) = dao.updateCalendarItem(item)
    suspend fun deleteCalendarItem(id: Long) = dao.deleteCalendarItemById(id)

    suspend fun getLocalUserByEmail(email: String) = dao.getLocalUserByEmail(email)
    suspend fun registerLocalUser(user: com.example.data.db.LocalUserEntity) = dao.insertLocalUser(user)
}
