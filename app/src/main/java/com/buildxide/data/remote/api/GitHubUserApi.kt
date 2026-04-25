package com.buildxide.data.remote.api

import com.buildxide.data.remote.model.GitHubUser
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

interface GitHubUserApi {

    @GET("user")
    suspend fun getCurrentUser(
        @Header("Authorization") token: String
    ): Response<GitHubUser>
}
