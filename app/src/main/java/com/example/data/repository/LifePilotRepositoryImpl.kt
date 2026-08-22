package com.example.data.repository

import com.example.data.local.Converters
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
import com.example.data.model.TimeSlot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LifePilotRepositoryImpl(
    private val taskDao: TaskDao,
    private val habitDao: HabitDao,
    private val goalDao: GoalDao,
    private val dailyReflectionDao: DailyReflectionDao
) : LifePilotRepository {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val converters = Converters()

    // --- Tasks ---

    override fun getAllTasks(): Flow<List<TaskEntity>> = taskDao.getAllTasks()

    override fun getIncompleteTasks(): Flow<List<TaskEntity>> = taskDao.getIncompleteTasks()

    override fun getCompletedTasks(): Flow<List<TaskEntity>> = taskDao.getCompletedTasks()

    override fun getTasksForDate(dateMidnight: Long): Flow<List<TaskEntity>> {
        val endOfDay = dateMidnight + (24 * 60 * 60 * 1000) - 1
        return taskDao.getTasksForDate(dateMidnight, endOfDay)
    }

    override fun getActiveDailyFocusTask(): Flow<TaskEntity?> = taskDao.getActiveDailyFocusTask()

    override fun getTaskById(id: Long): Flow<TaskEntity?> = taskDao.getTaskById(id)

    override suspend fun insertTask(task: TaskEntity): Long = withContext(Dispatchers.IO) {
        taskDao.insertTask(task)
    }

    override suspend fun updateTask(task: TaskEntity) = withContext(Dispatchers.IO) {
        taskDao.updateTask(task)
    }

    override suspend fun toggleTaskCompleted(taskId: Long, isCompleted: Boolean) = withContext(Dispatchers.IO) {
        val task = taskDao.getTaskByIdSync(taskId) ?: return@withContext
        val updated = task.copy(
            isCompleted = isCompleted,
            completedAt = if (isCompleted) System.currentTimeMillis() else null
        )
        taskDao.updateTask(updated)
    }

    override suspend fun toggleSubtaskCompleted(taskId: Long, subtaskId: String) = withContext(Dispatchers.IO) {
        val task = taskDao.getTaskByIdSync(taskId) ?: return@withContext
        val updatedSubtasks = task.subtasks.map {
            if (it.id == subtaskId) it.copy(isCompleted = !it.isCompleted) else it
        }
        val allDone = updatedSubtasks.isNotEmpty() && updatedSubtasks.all { it.isCompleted }
        val updated = task.copy(
            subtasks = updatedSubtasks,
            isCompleted = if (allDone && !task.isCompleted) true else task.isCompleted,
            completedAt = if (allDone && !task.isCompleted) System.currentTimeMillis() else task.completedAt
        )
        taskDao.updateTask(updated)
    }

    override suspend fun setDailyFocus(taskId: Long, isFocus: Boolean) = withContext(Dispatchers.IO) {
        val task = taskDao.getTaskByIdSync(taskId) ?: return@withContext
        taskDao.updateTask(task.copy(isDailyFocus = isFocus))
    }

    override suspend fun deleteTask(task: TaskEntity) = withContext(Dispatchers.IO) {
        taskDao.deleteTask(task)
    }

    override suspend fun deleteTaskById(id: Long) = withContext(Dispatchers.IO) {
        taskDao.deleteTaskById(id)
    }

    override suspend fun clearCompletedTasks() = withContext(Dispatchers.IO) {
        taskDao.clearCompletedTasks()
    }

    // --- Habits ---

    override fun getActiveHabits(): Flow<List<HabitEntity>> = habitDao.getActiveHabits()

    override fun getAllHabits(): Flow<List<HabitEntity>> = habitDao.getAllHabits()

    override fun getHabitById(id: Long): Flow<HabitEntity?> = habitDao.getHabitById(id)

    override fun getHabitLogsForDate(dateString: String): Flow<List<HabitLogEntity>> =
        habitDao.getLogsForDate(dateString)

    override fun getHabitLogsForHabit(habitId: Long): Flow<List<HabitLogEntity>> =
        habitDao.getLogsForHabit(habitId)

    override fun getHabitLogsForDateRange(startDate: String, endDate: String): Flow<List<HabitLogEntity>> =
        habitDao.getLogsForDateRange(startDate, endDate)

    override fun getAllHabitLogs(): Flow<List<HabitLogEntity>> = habitDao.getAllLogs()

    override suspend fun insertHabit(habit: HabitEntity): Long = withContext(Dispatchers.IO) {
        habitDao.insertHabit(habit)
    }

    override suspend fun updateHabit(habit: HabitEntity) = withContext(Dispatchers.IO) {
        habitDao.updateHabit(habit)
    }

    override suspend fun deleteHabit(habit: HabitEntity) = withContext(Dispatchers.IO) {
        habitDao.deleteHabit(habit)
    }

    override suspend fun toggleHabitCompletion(habitId: Long, dateString: String) = withContext(Dispatchers.IO) {
        val habit = habitDao.getHabitByIdSync(habitId) ?: return@withContext
        val existingLogs = habitDao.getLogsForHabitSync(habitId)
        val isAlreadyDone = existingLogs.any { it.dateString == dateString }

        if (isAlreadyDone) {
            habitDao.deleteLog(habitId, dateString)
        } else {
            habitDao.insertLog(
                HabitLogEntity(
                    habitId = habitId,
                    dateString = dateString,
                    completedAt = System.currentTimeMillis()
                )
            )
        }

        // Recalculate Streaks
        val updatedLogs = habitDao.getLogsForHabitSync(habitId)
        val completedDatesSet = updatedLogs.map { it.dateString }.toSet()

        val (currentStreak, bestStreak) = calculateStreaks(completedDatesSet)
        val updatedHabit = habit.copy(
            currentStreak = currentStreak,
            bestStreak = maxOf(habit.bestStreak, bestStreak),
            totalCompletions = updatedLogs.size
        )
        habitDao.updateHabit(updatedHabit)
    }

    private fun calculateStreaks(datesSet: Set<String>): Pair<Int, Int> {
        if (datesSet.isEmpty()) return Pair(0, 0)

        val cal = Calendar.getInstance()
        val todayStr = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = dateFormat.format(cal.time)

        var currentStreak = 0
        val checkCal = Calendar.getInstance()
        if (!datesSet.contains(todayStr) && datesSet.contains(yesterdayStr)) {
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        while (true) {
            val dateStr = dateFormat.format(checkCal.time)
            if (datesSet.contains(dateStr)) {
                currentStreak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        val sortedDates = datesSet.sorted()
        var maxStreak = 0
        var tempStreak = 0
        var prevCal: Calendar? = null

        for (dStr in sortedDates) {
            try {
                val d = dateFormat.parse(dStr) ?: continue
                val itemCal = Calendar.getInstance().apply { time = d }
                if (prevCal == null) {
                    tempStreak = 1
                } else {
                    val diffDays = ((itemCal.timeInMillis - prevCal.timeInMillis) / (24 * 60 * 60 * 1000)).toInt()
                    if (diffDays == 1) {
                        tempStreak++
                    } else if (diffDays > 1) {
                        tempStreak = 1
                    }
                }
                maxStreak = maxOf(maxStreak, tempStreak)
                prevCal = itemCal
            } catch (e: Exception) {
                // Skip invalid parse
            }
        }

        return Pair(currentStreak, maxOf(maxStreak, currentStreak))
    }

    // --- Goals ---

    override fun getAllGoals(): Flow<List<GoalEntity>> = goalDao.getAllGoals()

    override fun getActiveGoals(): Flow<List<GoalEntity>> = goalDao.getActiveGoals()

    override fun getGoalById(id: Long): Flow<GoalEntity?> = goalDao.getGoalById(id)

    override suspend fun insertGoal(goal: GoalEntity): Long = withContext(Dispatchers.IO) {
        goalDao.insertGoal(goal)
    }

    override suspend fun updateGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
        goalDao.updateGoal(goal)
    }

    override suspend fun toggleMilestoneCompleted(goalId: Long, milestoneId: String) = withContext(Dispatchers.IO) {
        val goal = goalDao.getGoalByIdSync(goalId) ?: return@withContext
        val updatedMilestones = goal.milestones.map {
            if (it.id == milestoneId) it.copy(isCompleted = !it.isCompleted) else it
        }
        val allDone = updatedMilestones.isNotEmpty() && updatedMilestones.all { it.isCompleted }
        val updated = goal.copy(
            milestones = updatedMilestones,
            isCompleted = allDone,
            completedAt = if (allDone) System.currentTimeMillis() else null
        )
        goalDao.updateGoal(updated)
    }

    override suspend fun deleteGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
        goalDao.deleteGoal(goal)
    }

    override suspend fun deleteGoalById(id: Long) = withContext(Dispatchers.IO) {
        goalDao.deleteGoalById(id)
    }

    // --- Daily Reflections ---

    override fun getReflectionForDate(dateString: String): Flow<DailyReflectionEntity?> =
        dailyReflectionDao.getReflectionForDate(dateString)

    override fun getRecentReflections(limit: Int): Flow<List<DailyReflectionEntity>> =
        dailyReflectionDao.getRecentReflections(limit)

    override suspend fun saveReflection(reflection: DailyReflectionEntity) = withContext(Dispatchers.IO) {
        dailyReflectionDao.insertOrUpdateReflection(reflection)
    }

    // --- Backup & Data Serialization ---

    override suspend fun exportDataJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())

        val tasks = taskDao.getAllTasksSync()
        val tasksArray = JSONArray()
        for (t in tasks) {
            val tObj = JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("description", t.description)
                put("isCompleted", t.isCompleted)
                put("completedAt", t.completedAt)
                put("dueDate", t.dueDate)
                put("dueTimeHour", t.dueTimeHour)
                put("dueTimeMinute", t.dueTimeMinute)
                put("priority", t.priority.name)
                put("category", t.category.name)
                put("subtasks", converters.fromSubtasks(t.subtasks))
                put("linkedGoalId", t.linkedGoalId)
                put("isDailyFocus", t.isDailyFocus)
                put("createdAt", t.createdAt)
            }
            tasksArray.put(tObj)
        }
        root.put("tasks", tasksArray)

        val habits = habitDao.getAllHabitsSync()
        val habitsArray = JSONArray()
        for (h in habits) {
            val hObj = JSONObject().apply {
                put("id", h.id)
                put("name", h.name)
                put("description", h.description)
                put("category", h.category.name)
                put("timeSlot", h.timeSlot.name)
                put("targetDaysPerWeek", h.targetDaysPerWeek)
                put("colorHex", h.colorHex)
                put("iconName", h.iconName)
                put("currentStreak", h.currentStreak)
                put("bestStreak", h.bestStreak)
                put("totalCompletions", h.totalCompletions)
                put("isArchived", h.isArchived)
                put("createdAt", h.createdAt)
            }
            habitsArray.put(hObj)
        }
        root.put("habits", habitsArray)

        val logs = habitDao.getAllLogsSync()
        val logsArray = JSONArray()
        for (l in logs) {
            val lObj = JSONObject().apply {
                put("id", l.id)
                put("habitId", l.habitId)
                put("dateString", l.dateString)
                put("completedAt", l.completedAt)
            }
            logsArray.put(lObj)
        }
        root.put("habit_logs", logsArray)

        val goals = goalDao.getAllGoalsSync()
        val goalsArray = JSONArray()
        for (g in goals) {
            val gObj = JSONObject().apply {
                put("id", g.id)
                put("title", g.title)
                put("description", g.description)
                put("category", g.category.name)
                put("targetDate", g.targetDate)
                put("milestones", converters.fromMilestones(g.milestones))
                put("isCompleted", g.isCompleted)
                put("completedAt", g.completedAt)
                put("createdAt", g.createdAt)
            }
            goalsArray.put(gObj)
        }
        root.put("goals", goalsArray)

        val reflections = dailyReflectionDao.getAllReflectionsSync()
        val refArray = JSONArray()
        for (r in reflections) {
            val rObj = JSONObject().apply {
                put("dateString", r.dateString)
                put("moodScore", r.moodScore)
                put("energyScore", r.energyScore)
                put("dailyFocus", r.dailyFocus)
                put("gratitudeNote", r.gratitudeNote)
                put("eveningReview", r.eveningReview)
                put("updatedAt", r.updatedAt)
            }
            refArray.put(rObj)
        }
        root.put("reflections", refArray)

        root.toString(2)
    }

    override suspend fun importDataJson(json: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(json)
            if (!root.has("version")) return@withContext false

            if (root.has("tasks")) {
                val array = root.getJSONArray("tasks")
                val importedTasks = mutableListOf<TaskEntity>()
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    importedTasks.add(
                        TaskEntity(
                            id = o.optLong("id", 0L),
                            title = o.getString("title"),
                            description = o.optString("description", ""),
                            isCompleted = o.optBoolean("isCompleted", false),
                            completedAt = if (o.has("completedAt") && !o.isNull("completedAt")) o.getLong("completedAt") else null,
                            dueDate = if (o.has("dueDate") && !o.isNull("dueDate")) o.getLong("dueDate") else null,
                            dueTimeHour = if (o.has("dueTimeHour") && !o.isNull("dueTimeHour")) o.getInt("dueTimeHour") else null,
                            dueTimeMinute = if (o.has("dueTimeMinute") && !o.isNull("dueTimeMinute")) o.getInt("dueTimeMinute") else null,
                            priority = Priority.fromString(o.optString("priority", "MEDIUM")),
                            category = Category.fromString(o.optString("category", "PERSONAL")),
                            subtasks = converters.toSubtasks(o.optString("subtasks", "[]")),
                            linkedGoalId = if (o.has("linkedGoalId") && !o.isNull("linkedGoalId")) o.getLong("linkedGoalId") else null,
                            isDailyFocus = o.optBoolean("isDailyFocus", false),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                if (importedTasks.isNotEmpty()) taskDao.insertAllTasks(importedTasks)
            }

            if (root.has("habits")) {
                val array = root.getJSONArray("habits")
                val importedHabits = mutableListOf<HabitEntity>()
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    importedHabits.add(
                        HabitEntity(
                            id = o.optLong("id", 0L),
                            name = o.getString("name"),
                            description = o.optString("description", ""),
                            category = Category.fromString(o.optString("category", "HEALTH")),
                            timeSlot = TimeSlot.fromString(o.optString("timeSlot", "MORNING")),
                            targetDaysPerWeek = o.optInt("targetDaysPerWeek", 7),
                            colorHex = o.optString("colorHex", "#4F46E5"),
                            iconName = o.optString("iconName", "fitness"),
                            currentStreak = o.optInt("currentStreak", 0),
                            bestStreak = o.optInt("bestStreak", 0),
                            totalCompletions = o.optInt("totalCompletions", 0),
                            isArchived = o.optBoolean("isArchived", false),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                if (importedHabits.isNotEmpty()) habitDao.insertAllHabits(importedHabits)
            }

            if (root.has("habit_logs")) {
                val array = root.getJSONArray("habit_logs")
                val importedLogs = mutableListOf<HabitLogEntity>()
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    importedLogs.add(
                        HabitLogEntity(
                            id = o.optLong("id", 0L),
                            habitId = o.getLong("habitId"),
                            dateString = o.getString("dateString"),
                            completedAt = o.optLong("completedAt", System.currentTimeMillis())
                        )
                    )
                }
                if (importedLogs.isNotEmpty()) habitDao.insertAllLogs(importedLogs)
            }

            if (root.has("goals")) {
                val array = root.getJSONArray("goals")
                val importedGoals = mutableListOf<GoalEntity>()
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    importedGoals.add(
                        GoalEntity(
                            id = o.optLong("id", 0L),
                            title = o.getString("title"),
                            description = o.optString("description", ""),
                            category = Category.fromString(o.optString("category", "CAREER")),
                            targetDate = if (o.has("targetDate") && !o.isNull("targetDate")) o.getLong("targetDate") else null,
                            milestones = converters.toMilestones(o.optString("milestones", "[]")),
                            isCompleted = o.optBoolean("isCompleted", false),
                            completedAt = if (o.has("completedAt") && !o.isNull("completedAt")) o.getLong("completedAt") else null,
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
                if (importedGoals.isNotEmpty()) goalDao.insertAllGoals(importedGoals)
            }

            if (root.has("reflections")) {
                val array = root.getJSONArray("reflections")
                val importedReflections = mutableListOf<DailyReflectionEntity>()
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    importedReflections.add(
                        DailyReflectionEntity(
                            dateString = o.getString("dateString"),
                            moodScore = o.optInt("moodScore", 3),
                            energyScore = o.optInt("energyScore", 3),
                            dailyFocus = o.optString("dailyFocus", ""),
                            gratitudeNote = o.optString("gratitudeNote", ""),
                            eveningReview = o.optString("eveningReview", ""),
                            updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
                if (importedReflections.isNotEmpty()) dailyReflectionDao.insertAllReflections(importedReflections)
            }

            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun clearAllData() = withContext(Dispatchers.IO) {
        taskDao.deleteAllTasks()
        habitDao.deleteAllHabits()
        habitDao.deleteAllLogs()
        goalDao.deleteAllGoals()
        dailyReflectionDao.deleteAllReflections()
    }
}
