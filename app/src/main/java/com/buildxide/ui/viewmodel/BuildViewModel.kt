package com.buildxide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildxide.data.local.entity.BuildHistoryEntity
import com.buildxide.data.remote.model.GitHubWorkflowRun
import com.buildxide.data.repository.BuildHistoryRepository
import com.buildxide.data.repository.GitHubRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BuildState(
    val isLoading: Boolean = false,
    val isTriggering: Boolean = false,
    val currentBuild: GitHubWorkflowRun? = null,
    val buildHistory: List<BuildHistoryEntity> = emptyList(),
    val status: String = "",
    val conclusion: String? = null,
    val apkUrl: String? = null,
    val logUrl: String? = null,
    val error: String? = null
)

@HiltViewModel
class BuildViewModel @Inject constructor(
    private val gitHubRepository: GitHubRepository,
    private val buildHistoryRepository: BuildHistoryRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BuildState())
    val state: StateFlow<BuildState> = _state.asStateFlow()

    fun triggerBuild(owner: String, repo: String, workflowId: String, branch: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isTriggering = true, error = null)

            val result = gitHubRepository.triggerWorkflow(
                owner = owner,
                repo = repo,
                workflowId = workflowId,
                branch = branch
            )

            result.onSuccess {
                _state.value = _state.value.copy(isTriggering = false)
                // Refresh workflow runs after triggering
                loadWorkflowRuns(owner, repo)
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isTriggering = false,
                    error = "Failed to trigger build: ${error.message}"
                )
            }
        }
    }

    fun loadWorkflowRuns(owner: String, repo: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val result = gitHubRepository.getWorkflowRuns(owner, repo)
            result.onSuccess { response ->
                val runs = response.workflowRuns
                val latestRun = runs.firstOrNull()

                _state.value = _state.value.copy(
                    isLoading = false,
                    currentBuild = latestRun,
                    status = latestRun?.status ?: "",
                    conclusion = latestRun?.conclusion
                )

                if (latestRun != null) {
                    loadArtifacts(owner, repo, latestRun.id)
                }
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    private fun loadArtifacts(owner: String, repo: String, runId: Long) {
        viewModelScope.launch {
            val result = gitHubRepository.getWorkflowRunArtifacts(owner, repo, runId)
            result.onSuccess { artifactsResponse ->
                val apkArtifact = artifactsResponse.artifacts.find {
                    it.name.contains("apk", ignoreCase = true) ||
                    it.name.contains("app", ignoreCase = true)
                }

                if (apkArtifact != null) {
                    _state.value = _state.value.copy(
                        apkUrl = apkArtifact.archiveDownloadUrl
                    )
                }
            }
        }
    }

    fun getBuildStatusText(): String {
        return when {
            _state.value.status == "queued" -> "Build queued..."
            _state.value.status == "in_progress" -> "Building..."
            _state.value.conclusion == "success" -> "Build successful"
            _state.value.conclusion == "failure" -> "Build failed"
            _state.value.conclusion == "cancelled" -> "Build cancelled"
            else -> _state.value.status.ifEmpty { "Unknown" }
        }
    }
}
