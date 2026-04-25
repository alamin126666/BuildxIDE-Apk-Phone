package com.buildxide.data.repository

import com.buildxide.data.remote.api.GitHubActionsApi
import com.buildxide.data.remote.api.GitHubContentsApi
import com.buildxide.data.remote.api.GitHubRepoApi
import com.buildxide.data.remote.model.ArtifactsResponse
import com.buildxide.data.remote.model.CreateCommitRequest
import com.buildxide.data.remote.model.CreateCommitResponse
import com.buildxide.data.remote.model.GitHubContent
import com.buildxide.data.remote.model.GitHubRepo
import com.buildxide.data.remote.model.GitHubWorkflowRun
import com.buildxide.data.remote.model.WorkflowDispatchRequest
import com.buildxide.data.remote.model.WorkflowRunsResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GitHubRepository @Inject constructor(
    private val gitHubRepoApi: GitHubRepoApi,
    private val gitHubContentsApi: GitHubContentsApi,
    private val gitHubActionsApi: GitHubActionsApi,
    private val authRepository: AuthRepository
) {

    suspend fun getUserRepos(): Result<List<GitHubRepo>> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubRepoApi.getUserRepos(token)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch repos: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRepo(owner: String, repo: String): Result<GitHubRepo> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubRepoApi.getRepo(token, owner, repo)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch repo: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFileContent(owner: String, repo: String, path: String, branch: String = "main"): Result<GitHubContent> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubContentsApi.getFileContent(token, owner, repo, path, branch)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch file: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDirectoryContent(owner: String, repo: String, path: String, branch: String = "main"): Result<List<GitHubContent>> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubContentsApi.getDirectoryContent(token, owner, repo, path, branch)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch directory: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveFile(owner: String, repo: String, path: String, content: String, message: String, branch: String, sha: String? = null): Result<CreateCommitResponse> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val request = CreateCommitRequest(message = message, content = content, branch = branch, sha = sha)
            val response = gitHubContentsApi.createOrUpdateFile(token, owner, repo, path, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to save file: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun triggerWorkflow(owner: String, repo: String, workflowId: String, branch: String, inputs: Map<String, String>? = null): Result<Unit> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val request = WorkflowDispatchRequest(ref = branch, inputs = inputs)
            val response = gitHubActionsApi.triggerWorkflow(token, owner, repo, workflowId, request)
            if (response.isSuccessful || response.code() == 204) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to trigger workflow: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWorkflowRuns(owner: String, repo: String, status: String? = null): Result<WorkflowRunsResponse> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubActionsApi.getWorkflowRuns(token, owner, repo, status)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch workflow runs: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWorkflowRun(owner: String, repo: String, runId: Long): Result<GitHubWorkflowRun> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubActionsApi.getWorkflowRun(token, owner, repo, runId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch workflow run: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWorkflowRunArtifacts(owner: String, repo: String, runId: Long): Result<ArtifactsResponse> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubActionsApi.getWorkflowRunArtifacts(token, owner, repo, runId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch artifacts: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadArtifact(owner: String, repo: String, artifactId: Long): Result<okhttp3.ResponseBody> {
        return try {
            val token = authRepository.getAuthHeader() ?: return Result.failure(Exception("Not authenticated"))
            val response = gitHubActionsApi.downloadArtifact(token, owner, repo, artifactId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to download artifact: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
