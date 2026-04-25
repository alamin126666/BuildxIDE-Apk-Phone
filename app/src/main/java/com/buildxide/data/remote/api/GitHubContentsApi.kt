package com.buildxide.data.remote.api

import com.buildxide.data.remote.model.CreateCommitRequest
import com.buildxide.data.remote.model.CreateCommitResponse
import com.buildxide.data.remote.model.GitHubContent
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubContentsApi {

    @GET("repos/{owner}/{repo}/contents/{path}")
    suspend fun getFileContent(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Query("ref") ref: String = "main"
    ): Response<GitHubContent>

    @GET("repos/{owner}/{repo}/contents/{path}")
    suspend fun getDirectoryContent(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Query("ref") ref: String = "main"
    ): Response<List<GitHubContent>>

    @PUT("repos/{owner}/{repo}/contents/{path}")
    suspend fun createOrUpdateFile(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Body request: CreateCommitRequest
    ): Response<CreateCommitResponse>

    @DELETE("repos/{owner}/{repo}/contents/{path}")
    suspend fun deleteFile(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Body request: DeleteFileRequest
    ): Response<Void>

    data class DeleteFileRequest(
        val message: String,
        val sha: String,
        val branch: String
    )
}
