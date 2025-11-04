@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _tasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    val tasks: StateFlow<List<TaskEntity>> = _tasks.asStateFlow()

    private val _uiState = MutableStateFlow<TaskUiState>(TaskUiState.Loading)
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadTasks()
        observeSearch()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            taskRepository.getAllTasks()
                .catch { exception ->
                    _uiState.value = TaskUiState.Error(exception.message ?: "Unknown error")
                }
                .collect { taskList ->
                    _tasks.value = taskList
                    _uiState.value = TaskUiState.Success
                }
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        taskRepository.getAllTasks()
                    } else {
                        taskRepository.searchTasks(query)
                    }
                }
                .collect { tasks ->
                    _tasks.value = tasks
                }
        }
    }

    fun createTask(title: String, description: String?, priority: TaskEntity.Priority, categoryId: Long, dueDate: Date?) {
        viewModelScope.launch {
            _uiState.value = TaskUiState.Loading
            try {
                val task = TaskEntity(
                    title = title,
                    description = description,
                    priority = priority,
                    dueDate = dueDate,
                    categoryId = categoryId,
                    createdAt = Date(),
                    updatedAt = Date()
                )
                taskRepository.createTask(task)
                _uiState.value = TaskUiState.Success
            } catch (e: Exception) {
                _uiState.value = TaskUiState.Error(e.message ?: "Failed to create task")
            }
        }
    }

    fun updateTaskCompletion(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                taskRepository.toggleTaskCompletion(taskId, isCompleted)
            } catch (e: Exception) {
                _uiState.value = TaskUiState.Error(e.message ?: "Failed to update task")
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getStatistics(): Flow<TaskStatistics> {
        return flow {
            while (true) {
                emit(taskRepository.getTaskStatistics())
                delay(5000) // Обновлять каждые 5 секунд
            }
        }.flowOn(Dispatchers.IO)
    }
}

sealed class TaskUiState {
    object Loading : TaskUiState()
    object Success : TaskUiState()
    data class Error(val message: String) : TaskUiState()
}
