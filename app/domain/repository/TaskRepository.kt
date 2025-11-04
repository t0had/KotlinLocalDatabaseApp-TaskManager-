interface TaskRepository {
    fun getAllTasks(): Flow<List<TaskEntity>>
    fun getTasksByCategory(categoryId: Long): Flow<List<TaskEntity>>
    suspend fun createTask(task: TaskEntity): Long
    suspend fun updateTask(task: TaskEntity)
    suspend fun deleteTask(task: TaskEntity)
    fun searchTasks(query: String): Flow<List<TaskEntity>>
    suspend fun toggleTaskCompletion(taskId: Long, isCompleted: Boolean)
    suspend fun getTaskStatistics(): TaskStatistics
}

data class TaskStatistics(
    val totalTasks: Int,
    val completedTasks: Int,
    val completionRate: Double
)
