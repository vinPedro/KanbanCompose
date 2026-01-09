package com.example.kanban_compose

import com.example.kanban_compose.data.ColumnDto
import com.example.kanban_compose.data.TaskDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface KanbanApi {

    // ---------- Columns ----------

    @GET("api/columns")
    suspend fun getColumns(): List<ColumnDto>

    @POST("api/columns")
    suspend fun createColumn(@Body column: ColumnDto)

    @PUT("api/columns/{id}")
    suspend fun updateColumn(
        @Path("id") id: String,
        @Body column: ColumnDto
    )

    @DELETE("api/columns/{id}")
    suspend fun deleteColumn(@Path("id") id: String)

    // ---------- Tasks ----------

    @GET("api/tasks")
    suspend fun getTasks(): List<TaskDto>

    @POST("api/tasks")
    suspend fun createTask(@Body task: TaskDto)

    @PUT("api/tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: String,
        @Body task: TaskDto
    )

    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String)
}
