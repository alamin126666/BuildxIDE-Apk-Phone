package com.buildxide.data.repository

import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import com.buildxide.data.remote.api.GitHubUserApi
import com.buildxide.data.remote.model.GitHubUser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val gitHubUserApi: GitHubUserApi,
    private val encryptedPrefs: EncryptedSharedPreferences
) {

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_TOKEN_TYPE = "token_type"
        private const val KEY_USERNAME = "username"
        private const val KEY_USER_ID = "user_id"
    }

    fun saveAuthToken(token: String, tokenType: String = "token") {
        encryptedPrefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, token)
            putString(KEY_TOKEN_TYPE, tokenType)
            apply()
        }
    }

    fun getAuthToken(): String? {
        return encryptedPrefs.getString(KEY_ACCESS_TOKEN, null)
    }

    fun getAuthHeader(): String? {
        return getAuthToken()?.let { "Bearer $it" }
    }

    fun getTokenType(): String? {
        return encryptedPrefs.getString(KEY_TOKEN_TYPE, null)
    }

    suspend fun validateToken(): Result<GitHubUser> {
        return try {
            val token = getAuthHeader() ?: return Result.failure(Exception("No token"))
            val response = gitHubUserApi.getCurrentUser(token)
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                saveUserInfo(user.login, user.id)
                Result.success(user)
            } else {
                Result.failure(Exception("Token validation failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun saveUserInfo(username: String, userId: Long) {
        encryptedPrefs.edit().apply {
            putString(KEY_USERNAME, username)
            putLong(KEY_USER_ID, userId)
            apply()
        }
    }

    fun getUsername(): String? {
        return encryptedPrefs.getString(KEY_USERNAME, null)
    }

    fun getUserId(): Long? {
        return encryptedPrefs.getLong(KEY_USER_ID, null)
    }

    fun clearAuth() {
        encryptedPrefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return getAuthToken() != null
    }
}
