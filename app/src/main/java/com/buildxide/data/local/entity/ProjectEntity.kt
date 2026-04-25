package com.buildxide.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val repoName: String,
    val repoFullName: String,
    val owner: String,
    val description: String?,
    val defaultBranch: String = "main",
    val lastOpened: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val localPath: String?,
    val createdAt: Long = System.currentTimeMillis()
)
