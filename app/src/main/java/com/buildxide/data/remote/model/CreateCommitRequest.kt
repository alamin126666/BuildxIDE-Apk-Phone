package com.buildxide.data.remote.model

import com.google.gson.annotations.SerializedName

data class CreateCommitRequest(
    @SerializedName("message")
    val message: String,
    @SerializedName("content")
    val content: String,
    @SerializedName("branch")
    val branch: String,
    @SerializedName("sha")
    val sha: String? = null
)

data class CreateCommitResponse(
    @SerializedName("content")
    val content: GitHubContent,
    @SerializedName("commit")
    val commit: Commit
) {
    data class Commit(
        @SerializedName("sha")
        val sha: String,
        @SerializedName("node_id")
        val nodeId: String,
        @SerializedName("url")
        val url: String,
        @SerializedName("html_url")
        val htmlUrl: String,
        @SerializedName("message")
        val message: String,
        @SerializedName("author")
        val author: Author
    ) {
        data class Author(
            @SerializedName("name")
            val name: String,
            @SerializedName("email")
            val email: String,
            @SerializedName("date")
            val date: String
        )
    }
}
