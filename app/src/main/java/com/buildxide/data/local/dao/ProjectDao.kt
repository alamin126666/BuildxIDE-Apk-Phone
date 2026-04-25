package com.buildxide.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.buildxide.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    @Query("SELECT * FROM projects ORDER BY lastOpened DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    suspend fun getProjectById(projectId: Long): ProjectEntity?

    @Query("SELECT * FROM projects WHERE repoFullName = :repoFullName")
    suspend fun getProjectByFullName(repoFullName: String): ProjectEntity?

    @Query("SELECT * FROM projects WHERE isFavorite = 1 ORDER BY lastOpened DESC")
    fun getFavoriteProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("UPDATE projects SET lastOpened = :timestamp WHERE id = :projectId")
    suspend fun updateLastOpened(projectId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM projects ORDER BY lastOpened DESC LIMIT 1")
    suspend fun getLastOpenedProject(): ProjectEntity?
}
