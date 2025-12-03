package com.example.kanban_compose.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.kanban_compose.data.dao.*
import com.example.kanban_compose.model.*

@Database(
    entities = [ColumnEntity::class, TaskEntity::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun columnDao(): ColumnDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "kanban.db"
                ).build().also { INSTANCE = it }
            }
    }
}
