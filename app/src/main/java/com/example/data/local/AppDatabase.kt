package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.DailyReflectionDao
import com.example.data.local.dao.GoalDao
import com.example.data.local.dao.HabitDao
import com.example.data.local.dao.TaskDao
import com.example.data.local.entity.DailyReflectionEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.HabitEntity
import com.example.data.local.entity.HabitLogEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.model.Category
import com.example.data.model.Milestone
import com.example.data.model.Priority
import com.example.data.model.Subtask
import com.example.data.model.TimeSlot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Database(
    entities = [
        TaskEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        GoalEntity::class,
        DailyReflectionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun habitDao(): HabitDao
    abstract fun goalDao(): GoalDao
    abstract fun dailyReflectionDao(): DailyReflectionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lifepilot_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch {
                    populateInitialData(database)
                }
            }
        }
    }
}

suspend fun populateInitialData(database: AppDatabase) {
    val todayMidnight = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayString = dateFormat.format(Date())

    // 1. Initial Goals
    val goal1Id = database.goalDao().insertGoal(
        GoalEntity(
            title = "Launch Mobile App Portfolio",
            description = "Build and release 3 production-grade Android apps showcasing M3 design and Room persistence.",
            category = Category.CAREER,
            targetDate = todayMidnight + (45L * 24 * 60 * 60 * 1000),
            milestones = listOf(
                Milestone(id = "m1", title = "Design System & Wireframes", isCompleted = true),
                Milestone(id = "m2", title = "Local Database & Architecture", isCompleted = true),
                Milestone(id = "m3", title = "Interactive Analytics & Polish", isCompleted = false),
                Milestone(id = "m4", title = "Robolectric & Roborazzi Testing", isCompleted = false)
            )
        )
    )

    database.goalDao().insertGoal(
        GoalEntity(
            title = "Run 10K Marathon",
            description = "Build endurance through 4x weekly cardio and interval training.",
            category = Category.HEALTH,
            targetDate = todayMidnight + (60L * 24 * 60 * 60 * 1000),
            milestones = listOf(
                Milestone(id = "hm1", title = "Run 3km continuously", isCompleted = true),
                Milestone(id = "hm2", title = "Run 5km without stopping", isCompleted = true),
                Milestone(id = "hm3", title = "Run 8km pacing test", isCompleted = false),
                Milestone(id = "hm4", title = "Complete official 10K event", isCompleted = false)
            )
        )
    )

    // 2. Initial Tasks
    database.taskDao().insertTask(
        TaskEntity(
            title = "Review Weekly Product Roadmap",
            description = "Check sprint velocity, prioritize upcoming features, and align with team goals.",
            isCompleted = false,
            dueDate = todayMidnight,
            dueTimeHour = 10,
            dueTimeMinute = 30,
            priority = Priority.URGENT,
            category = Category.CAREER,
            isDailyFocus = true,
            linkedGoalId = goal1Id,
            subtasks = listOf(
                Subtask(id = "st1", title = "Gather metric feedback", isCompleted = true),
                Subtask(id = "st2", title = "Draft Q3 feature list", isCompleted = false),
                Subtask(id = "st3", title = "Share summary in team sync", isCompleted = false)
            )
        )
    )

    database.taskDao().insertTask(
        TaskEntity(
            title = "30-Minute High Intensity Workout",
            description = "Focus on core and cardio conditioning.",
            isCompleted = false,
            dueDate = todayMidnight,
            dueTimeHour = 17,
            dueTimeMinute = 0,
            priority = Priority.HIGH,
            category = Category.HEALTH,
            isDailyFocus = false
        )
    )

    database.taskDao().insertTask(
        TaskEntity(
            title = "Read 20 pages of Clean Architecture",
            description = "Study chapter on dependency inversion and boundary layers.",
            isCompleted = false,
            dueDate = todayMidnight,
            dueTimeHour = 21,
            dueTimeMinute = 0,
            priority = Priority.MEDIUM,
            category = Category.LEARNING,
            isDailyFocus = false
        )
    )

    database.taskDao().insertTask(
        TaskEntity(
            title = "Set up monthly investment budget",
            description = "Review savings allocation and transfer to index funds.",
            isCompleted = true,
            completedAt = System.currentTimeMillis() - 3600000,
            dueDate = todayMidnight,
            priority = Priority.MEDIUM,
            category = Category.FINANCE,
            isDailyFocus = false
        )
    )

    // 3. Initial Habits
    val habit1Id = database.habitDao().insertHabit(
        HabitEntity(
            name = "Morning Hydration & Sunlight",
            description = "Drink 500ml water and get 10 mins outdoor light right after waking up.",
            category = Category.HEALTH,
            timeSlot = TimeSlot.MORNING,
            targetDaysPerWeek = 7,
            colorHex = "#06B6D4",
            iconName = "water",
            currentStreak = 5,
            bestStreak = 14,
            totalCompletions = 22
        )
    )

    val habit2Id = database.habitDao().insertHabit(
        HabitEntity(
            name = "Deep Work Session (90 min)",
            description = "Uninterrupted focus with notifications muted.",
            category = Category.CAREER,
            timeSlot = TimeSlot.MORNING,
            targetDaysPerWeek = 5,
            colorHex = "#4F46E5",
            iconName = "brain",
            currentStreak = 3,
            bestStreak = 9,
            totalCompletions = 18
        )
    )

    val habit3Id = database.habitDao().insertHabit(
        HabitEntity(
            name = "Evening Reading & Journaling",
            description = "Wind down screen-free for 20 minutes before sleep.",
            category = Category.LEARNING,
            timeSlot = TimeSlot.EVENING,
            targetDaysPerWeek = 7,
            colorHex = "#8B5CF6",
            iconName = "book",
            currentStreak = 7,
            bestStreak = 21,
            totalCompletions = 35
        )
    )

    // Log past few days for habits to showcase streaks
    val calendar = Calendar.getInstance()
    for (i in 1..5) {
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val pastDateStr = dateFormat.format(calendar.time)
        database.habitDao().insertLog(
            HabitLogEntity(
                habitId = habit1Id,
                dateString = pastDateStr,
                completedAt = calendar.timeInMillis
            )
        )
    }

    // 4. Initial Daily Reflection
    database.dailyReflectionDao().insertOrUpdateReflection(
        DailyReflectionEntity(
            dateString = todayString,
            moodScore = 4,
            energyScore = 4,
            dailyFocus = "Complete the weekly product roadmap and maintain morning habits",
            gratitudeNote = "Grateful for crisp focus and supportive peers.",
            eveningReview = ""
        )
    )
}
