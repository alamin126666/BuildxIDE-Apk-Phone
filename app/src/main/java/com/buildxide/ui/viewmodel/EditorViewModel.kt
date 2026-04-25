package com.buildxide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildxide.data.local.entity.OpenFileEntity
import com.buildxide.data.remote.model.GitHubContent
import com.buildxide.data.repository.GitHubRepository
import com.buildxide.data.repository.OpenFileRepository
import com.buildxide.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Base64
import javax.inject.Inject

data class EditorState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val currentFile: OpenFileEntity? = null,
    val fileContent: String = "",
    val isModified: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val openFiles: List<OpenFileEntity> = emptyList(),
    val selectedTabIndex: Int = 0
)

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val gitHubRepository: GitHubRepository,
    private val openFileRepository: OpenFileRepository,
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditorState())
    val state: StateFlow<EditorState> = _state.asStateFlow()

    private var currentProjectId: Long = 0
    private var currentOwner: String = ""
    private var currentRepo: String = ""
    private var currentBranch: String = ""
    private var currentSha: String? = null

    fun loadFile(owner: String, repo: String, branch: String, filePath: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            // Get or create project
            val project = projectRepository.getProjectByFullName("$owner/$repo")
                ?: projectRepository.createProject(
                    repoName = repo,
                    repoFullName = "$owner/$repo",
                    owner = owner,
                    defaultBranch = branch
                )

            currentProjectId = project.id
            currentOwner = owner
            currentRepo = repo
            currentBranch = branch

            // Check if file is already open
            val existingFile = openFileRepository.getFileByPath(project.id, filePath)
            if (existingFile != null) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    currentFile = existingFile,
                    fileContent = existingFile.content ?: "",
                    isModified = existingFile.isModified
                )
                return@launch
            }

            // Fetch from GitHub if no path provided (new file) or file not in DB
            if (filePath.isNotEmpty()) {
                val result = gitHubRepository.getFileContent(owner, repo, filePath, branch)
                result.onSuccess { content ->
                    currentSha = content.sha
                    val decodedContent = if (content.encoding == "base64" && content.content != null) {
                        Base64.getDecoder().decode(content.content).decodeToString()
                    } else {
                        content.content ?: ""
                    }

                    val openFile = OpenFileEntity(
                        projectId = project.id,
                        filePath = filePath,
                        fileName = filePath.substringAfterLast("/"),
                        content = decodedContent,
                        sha = content.sha,
                        isModified = false
                    )
                    val fileId = openFileRepository.insertFile(openFile)

                    _state.value = _state.value.copy(
                        isLoading = false,
                        currentFile = openFile.copy(id = fileId),
                        fileContent = decodedContent,
                        isModified = false
                    )
                }.onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            } else {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun updateContent(newContent: String) {
        _state.value = _state.value.copy(
            fileContent = newContent,
            isModified = true
        )
    }

    fun saveFile(message: String = "Update file") {
        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true)

            val file = _state.value.currentFile ?: run {
                _state.value = _state.value.copy(
                    isSaving = false,
                    error = "No file to save"
                )
                return@launch
            }

            val encodedContent = Base64.getEncoder().encodeToString(_state.value.fileContent.toByteArray())
            val result = gitHubRepository.saveFile(
                owner = currentOwner,
                repo = currentRepo,
                path = file.filePath,
                content = encodedContent,
                message = message,
                branch = currentBranch,
                sha = currentSha ?: file.sha
            )

            result.onSuccess { response ->
                currentSha = response.content.sha
                val updatedFile = file.copy(
                    content = _state.value.fileContent,
                    sha = response.content.sha,
                    isModified = false,
                    lastSaved = System.currentTimeMillis()
                )
                openFileRepository.updateFile(updatedFile)

                _state.value = _state.value.copy(
                    isSaving = false,
                    currentFile = updatedFile,
                    isModified = false,
                    successMessage = "File saved successfully"
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isSaving = false,
                    error = error.message
                )
            }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(
            error = null,
            successMessage = null
        )
    }
}
