package com.buildxide.di

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.buildxide.data.local.BuildxDatabase
import com.buildxide.data.local.dao.BuildHistoryDao
import com.buildxide.data.local.dao.OpenFileDao
import com.buildxide.data.local.dao.ProjectDao
import com.buildxide.data.remote.api.GitHubActionsApi
import com.buildxide.data.remote.api.GitHubContentsApi
import com.buildxide.data.remote.api.GitHubRepoApi
import com.buildxide.data.remote.api.GitHubUserApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMasterKey(@ApplicationContext context: Context): MasterKey {
        return MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    @Provides
    @Singleton
    fun provideEncryptedSharedPreferences(
        @ApplicationContext context: Context,
        masterKey: MasterKey
    ): EncryptedSharedPreferences {
        return EncryptedSharedPreferences.create(
            context,
            "buildx_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        ) as EncryptedSharedPreferences
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(interceptor: HttpLoggingInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideGitHubUserApi(retrofit: Retrofit): GitHubUserApi {
        return retrofit.create(GitHubUserApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGitHubRepoApi(retrofit: Retrofit): GitHubRepoApi {
        return retrofit.create(GitHubRepoApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGitHubContentsApi(retrofit: Retrofit): GitHubContentsApi {
        return retrofit.create(GitHubContentsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGitHubActionsApi(retrofit: Retrofit): GitHubActionsApi {
        return retrofit.create(GitHubActionsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideBuildxDatabase(@ApplicationContext context: Context): BuildxDatabase {
        return BuildxDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideProjectDao(database: BuildxDatabase): ProjectDao {
        return database.projectDao()
    }

    @Provides
    @Singleton
    fun provideOpenFileDao(database: BuildxDatabase): OpenFileDao {
        return database.openFileDao()
    }

    @Provides
    @Singleton
    fun provideBuildHistoryDao(database: BuildxDatabase): BuildHistoryDao {
        return database.buildHistoryDao()
    }
}
