class TaskAdapter(
    private val onTaskChecked: (TaskEntity, Boolean) -> Unit,
    private val onTaskClicked: (TaskEntity) -> Unit
) : ListAdapter<TaskEntity, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = TaskItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        holder.bind(task)
    }

    inner class TaskViewHolder(
        private val binding: TaskItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: TaskEntity) {
            binding.apply {
                textTaskTitle.text = task.title
                textTaskDescription.text = task.description
                checkBoxIsCompleted.isChecked = task.isCompleted

                // Приоритет
                val priorityText = when (task.priority) {
                    TaskEntity.Priority.LOW -> "Низкий"
                    TaskEntity.Priority.MEDIUM -> "Средний"
                    TaskEntity.Priority.HIGH -> "Высокий"
                }
                textPriority.text = priorityText

                // Дата выполнения
                textDueDate.text = if (task.dueDate != null) {
                    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(task.dueDate)
                } else {
                    "Без срока"
                }

                // Обработчики кликов
                checkBoxIsCompleted.setOnCheckedChangeListener { _, isChecked ->
                    onTaskChecked(task, isChecked)
                }

                root.setOnClickListener {
                    onTaskClicked(task)
                }
            }
        }
    }
}

class TaskDiffCallback : DiffUtil.ItemCallback<TaskEntity>() {
    override fun areItemsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean {
        return oldItem == newItem
    }
}
