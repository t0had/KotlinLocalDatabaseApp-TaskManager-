@Database(
    entities = [TaskEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "taskmaster_database.db"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Предзаполнение начальными данными
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).prepopulateData()
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private suspend fun prepopulateData() {
        val defaultCategories = listOf(
            CategoryEntity(name = "Работа", color = Color.BLUE, createdAt = Date()),
            CategoryEntity(name = "Личное", color = Color.GREEN, createdAt = Date()),
            CategoryEntity(name = "Здоровье", color = Color.RED, createdAt = Date()),
            CategoryEntity(name = "Обучение", color = Color.YELLOW, createdAt = Date())
        )

        defaultCategories.forEach { categoryDao().insertCategory(it) }
    }
}
