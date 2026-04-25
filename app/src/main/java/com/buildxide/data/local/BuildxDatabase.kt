package com.buildxide.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.buildxide.data.local.dao.BuildHistoryDao
import com.buildxide.data.local.dao.OpenFileDao
import com.buildxide.data.local.dao.ProjectDao
import com.buildxide.data.local.entity.BuildHistoryEntity
import com.buildxide.data.local.entity.OpenFileEntity
import com.buildxide.data.local.entity.ProjectEntity

@Database(
    entities = [
        ProjectEntity::class,
        OpenFileEntity::class,
        BuildHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BuildxDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao
    abstract fun openFileDao(): OpenFileDao
    abstract fun buildHistoryDao(): BuildHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: BuildxDatabase? = null

        fun getDatabase(context: Context): BuildxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BuildxDatabase::class.java,
                    "buildx_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
