package com.buildxide.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buildxide.data.local.entity.BuildHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildHistoryDao {

    @Query("SELECT * FROM build_history WHERE projectId = :projectId ORDER BY startedAt DESC")
    fun getBuildHistoryByProject(projectId: Long): Flow<List<BuildHistoryEntity>>

    @Query("SELECT * FROM build_history WHERE id = :id")
    suspend fun getBuildById(id: Long): BuildHistoryEntity?

    @Query("SELECT * FROM build_history WHERE runId = :runId")
    suspend fun getBuildByRunId(runId: String): BuildHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuild(build: BuildHistoryEntity): Long

    @Query("UPDATE build_history SET status = :status, conclusion = :conclusion, finishedAt = :finishedAt, apkUrl = :apkUrl WHERE runId = :runId")
    suspend fun updateBuildStatus(
        runId: String,
        status: String,
        conclusion: String?,
        finishedAt: Long? = null,
        apkUrl: String? = null
    )

    @Query("DELETE FROM build_history WHERE projectId = :projectId")
    suspend fun deleteAllBuildsForProject(projectId: Long)
}
