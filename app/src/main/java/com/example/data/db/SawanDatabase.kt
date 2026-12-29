package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CreatorProjectEntity::class,
        AiTaskEntity::class,
        ThumbnailDesignEntity::class,
        MediaAssetEntity::class,
        VideoEditProjectEntity::class,
        CalendarItemEntity::class,
        LocalUserEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SawanDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var INSTANCE: SawanDatabase? = null

        fun getInstance(context: Context): SawanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SawanDatabase::class.java,
                    "sawan_ai_studio.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
