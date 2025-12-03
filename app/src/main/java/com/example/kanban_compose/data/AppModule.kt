package com.example.kanban_compose.data

import android.app.Application
import com.example.kanban_compose.data.dao.ColumnDao
import com.example.kanban_compose.data.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(app: Application): AppDatabase =
        AppDatabase.getInstance(app)

    @Provides
    fun provideColumnDao(db: AppDatabase): ColumnDao = db.columnDao()

    @Provides
    fun provideTaskDao(db: AppDatabase): TaskDao = db.taskDao()

    @Provides
    @Singleton
    fun provideRepository(
        columnDao: ColumnDao,
        taskDao: TaskDao
    ): KanbanRepository = KanbanRepository(columnDao, taskDao)

    @Provides
    @Singleton
    fun providePrefs(app: Application): UserPrefsDataStore =
        UserPrefsDataStore(app)
}
