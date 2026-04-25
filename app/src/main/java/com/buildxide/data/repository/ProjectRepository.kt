package com.buildxide.data.repository

import com.buildxide.data.local.dao.ProjectDao
import com.buildxide.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao
) {

    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    suspend fun getProjectById(projectId: Long): ProjectEntity? {
        return projectDao.getProjectById(projectId)
    }

    suspend fun getProjectByFullName(repoFullName: String): ProjectEntity? {
        return projectDao.getProjectByFullName(repoFullName)
    }

    suspend fun createProject(
        repoName: String,
        repoFullName: String,
        owner: String,
        description: String? = null,
        defaultBranch: String = "main",
        localPath: String? = null
    ): ProjectEntity {
        val existingProject = projectDao.getProjectByFullName(repoFullName)
        if (existingProject != null) {
            projectDao.updateLastOpened(existingProject.id)
            return existingProject
        }

        val project = ProjectEntity(
            repoName = repoName,
            repoFullName = repoFullName,
            owner = owner,
            description = description,
            defaultBranch = defaultBranch,
            localPath = localPath
        )
        val id = projectDao.insertProject(project)
        return project.copy(id = id)
    }

    suspend fun updateProject(project: ProjectEntity) {
        projectDao.updateProject(project)
    }

    suspend fun deleteProject(project: ProjectEntity) {
        projectDao.deleteProject(project)
    }

    suspend fun getLastOpenedProject(): ProjectEntity? {
        return projectDao.getLastOpenedProject()
    }
}
