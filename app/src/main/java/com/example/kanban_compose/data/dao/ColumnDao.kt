package com.example.kanban_compose.data.dao

import androidx.room.*
import com.example.kanban_compose.model.ColumnEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ColumnDao {
    @Query("SELECT * FROM columns")
    fun getAll(): Flow<List<ColumnEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(column: ColumnEntity)

    @Update
    suspend fun update(column: ColumnEntity)

    @Query("DELETE FROM columns WHERE id = :id")
    suspend fun deleteById(id: String)
}

