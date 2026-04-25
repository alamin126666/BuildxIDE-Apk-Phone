package com.buildxide.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildxide.data.local.entity.ProjectEntity
import com.buildxide.data.remote.model.GitHubRepo
import com.buildxide.data.repository.GitHubRepository
import com.buildxide.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RepoListState(
    val isLoading: Boolean = false,
    val repos: List<GitHubRepo> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val error: String? = null,
    val searchQuery: String = ""
)

@HiltViewModel
class RepoListViewModel @Inject constructor(
    private val gitHubRepository: GitHubRepository,
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RepoListState())
    val state: StateFlow<RepoListState> = _state.asStateFlow()

    init {
        loadRepos()
        loadProjects()
    }

    private fun loadRepos() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = gitHubRepository.getUserRepos()
            result.onSuccess { repos ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    repos = repos
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.message
                )
            }
        }
    }

    private fun loadProjects() {
        viewModelScope.launch {
            projectRepository.getAllProjects().collect { projects ->
                _state.value = _state.value.copy(projects = projects)
            }
        }
    }

    fun search(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun getFilteredRepos(): List<GitHubRepo> {
        val query = _state.value.searchQuery.lowercase()
        return if (query.isEmpty()) {
            _state.value.repos
        } else {
            _state.value.repos.filter {
                it.name.lowercase().contains(query) ||
                it.description?.lowercase()?.contains(query) == true
            }
        }
    }
}
