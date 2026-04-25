package com.buildxide.data.repository

import com.buildxide.data.local.dao.BuildHistoryDao
import com.buildxide.data.local.entity.BuildHistoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuildHistoryRepository @Inject constructor(
    private val buildHistoryDao: BuildHistoryDao
) {

    fun getBuildHistoryByProject(projectId: Long): Flow<List<BuildHistoryEntity>> {
        return buildHistoryDao.getBuildHistoryByProject(projectId)
    }

    suspend fun insertBuild(build: BuildHistoryEntity): Long {
        return buildHistoryDao.insertBuild(build)
    }

    suspend fun updateBuildStatus(
        runId: String,
        status: String,
        conclusion: String?,
        finishedAt: Long? = null,
        apkUrl: String? = null
    ) {
        buildHistoryDao.updateBuildStatus(runId, status, conclusion, finishedAt, apkUrl)
    }
}
