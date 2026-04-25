package com.buildxide.data.repository

import com.buildxide.data.local.dao.OpenFileDao
import com.buildxide.data.local.entity.OpenFileEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenFileRepository @Inject constructor(
    private val openFileDao: OpenFileDao
) {

    fun getOpenFilesByProject(projectId: Long): Flow<List<OpenFileEntity>> {
        return openFileDao.getOpenFilesByProject(projectId)
    }

    suspend fun getFileById(fileId: Long): OpenFileEntity? {
        return openFileDao.getFileById(fileId)
    }

    suspend fun getFileByPath(projectId: Long, filePath: String): OpenFileEntity? {
        return openFileDao.getFileByPath(projectId, filePath)
    }

    suspend fun insertFile(file: OpenFileEntity): Long {
        return openFileDao.insertFile(file)
    }

    suspend fun updateFile(file: OpenFileEntity) {
        openFileDao.updateFile(file)
    }

    suspend fun deleteFile(file: OpenFileEntity) {
        openFileDao.deleteFile(file)
    }

    suspend fun setFileModified(fileId: Long, isModified: Boolean) {
        openFileDao.setFileModified(fileId, isModified)
    }
}
