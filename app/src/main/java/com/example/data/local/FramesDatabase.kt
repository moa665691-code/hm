package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        VideoEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        ChapterEntity::class,
        EqPresetEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class FramesDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun chapterDao(): ChapterDao
    abstract fun eqPresetDao(): EqPresetDao

    companion object {
        @Volatile
        private var INSTANCE: FramesDatabase? = null

        val BUILT_IN_EQ_PRESETS = listOf(
            EqPresetEntity(id = 1, name = "Flat", bandsCsv = "0,0,0,0,0,0,0", bassBoost = 0, isBuiltIn = true),
            EqPresetEntity(id = 2, name = "Cinema", bandsCsv = "4,3,1,0,1.5,3.5,3", bassBoost = 320, isBuiltIn = true),
            EqPresetEntity(id = 3, name = "Dialogue", bandsCsv = "-2,-1,1.5,4.5,4,1.5,-1", bassBoost = 0, isBuiltIn = true),
            EqPresetEntity(id = 4, name = "Bass Boost", bandsCsv = "6.5,5,2,0,0,0.5,1", bassBoost = 680, isBuiltIn = true),
            EqPresetEntity(id = 5, name = "Late Night", bandsCsv = "-3,-1,2,3.5,2.5,-1,-3", bassBoost = 120, isBuiltIn = true),
            EqPresetEntity(id = 6, name = "Warm Vinyl", bandsCsv = "3,2.5,1.5,0.5,-1,-2,-2.5", bassBoost = 240, isBuiltIn = true),
        )

        fun getInstance(context: Context): FramesDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FramesDatabase::class.java,
                    "frames_cinema.db",
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).eqPresetDao().insertAllPresets(BUILT_IN_EQ_PRESETS)
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
