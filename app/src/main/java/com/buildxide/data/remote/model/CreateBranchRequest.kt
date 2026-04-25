package com.buildxide.data.remote.model

import com.google.gson.annotations.SerializedName

data class CreateBranchRequest(
    @SerializedName("ref")
    val ref: String,
    @SerializedName("sha")
    val sha: String
)

data class CreateBranchResponse(
    @SerializedName("ref")
    val ref: String,
    @SerializedName("node_id")
    val nodeId: String,
    @SerializedName("url")
    val url: String,
    @SerializedName("object")
    val `object`: GitObject
) {
    data class GitObject(
        @SerializedName("sha")
        val sha: String,
        @SerializedName("type")
        val type: String,
        @SerializedName("url")
        val url: String
    )
}
