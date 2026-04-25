package com.buildxide.data.remote.model

import com.google.gson.annotations.SerializedName

data class GitHubWorkflowRun(
    @SerializedName("id")
    val id: Long,
    @SerializedName("node_id")
    val nodeId: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("head_branch")
    val headBranch: String,
    @SerializedName("head_sha")
    val headSha: String,
    @SerializedName("run_number")
    val runNumber: Int,
    @SerializedName("event")
    val event: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("conclusion")
    val conclusion: String?,
    @SerializedName("workflow_id")
    val workflowId: Int,
    @SerializedName("url")
    val url: String,
    @SerializedName("html_url")
    val htmlUrl: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    @SerializedName("run_started_at")
    val runStartedAt: String?,
    @SerializedName("repository")
    val repository: GitHubRepo?,
    @SerializedName("head_commit")
    val headCommit: HeadCommit?
) {
    data class HeadCommit(
        @SerializedName("id")
        val id: String,
        @SerializedName("tree_id")
        val treeId: String,
        @SerializedName("message")
        val message: String,
        @SerializedName("timestamp")
        val timestamp: String?,
        @SerializedName("author")
        val author: Author?,
        @SerializedName("committer")
        val committer: Committer?
    ) {
        data class Author(
            @SerializedName("name")
            val name: String,
            @SerializedName("email")
            val email: String?
        )
        data class Committer(
            @SerializedName("name")
            val name: String,
            @SerializedName("email")
            val email: String?
        )
    }
}

data class WorkflowRunsResponse(
    @SerializedName("workflow_runs")
    val workflowRuns: List<GitHubWorkflowRun>,
    @SerializedName("total_count")
    val totalCount: Int
)
