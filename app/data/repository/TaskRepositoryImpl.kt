class TaskRepositoryImpl(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao
) : TaskRepository {

    override fun getAllTasks(): Flow<List<TaskEntity>> {
        return taskDao.getAllTasks()
    }

    override fun getTasksByCategory(categoryId: Long): Flow<List<TaskEntity>> {
        return taskDao.getTasksByCategory(categoryId)
    }

    override suspend fun createTask(task: TaskEntity): Long {
        return taskDao.insertTask(task)
    }

    override suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
    }

    override suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    override fun searchTasks(query: String): Flow<List<TaskEntity>> {
        return taskDao.searchTasks(query)
    }

    override suspend fun toggleTaskCompletion(taskId: Long, isCompleted: Boolean) {
        taskDao.updateTaskCompletion(taskId, isCompleted)
    }

    override suspend fun getTaskStatistics(): TaskStatistics {
        val totalTasks = taskDao.getTotalTasksCount()
        val completedTasks = taskDao.getCompletedTasksCount()

        return TaskStatistics(
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            completionRate = if (totalTasks > 0) {
                (completedTasks.toDouble() / totalTasks) * 100
            } else 0.0
        )
    }
}
