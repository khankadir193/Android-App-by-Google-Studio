package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.HabitEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.model.Category
import com.example.data.model.Milestone
import com.example.data.model.Priority
import com.example.data.model.Subtask
import com.example.data.model.TimeSlot
import com.example.data.repository.LifePilotRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LifePilotRobolectricTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: LifePilotRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = LifePilotRepositoryImpl(
            taskDao = database.taskDao(),
            habitDao = database.habitDao(),
            goalDao = database.goalDao(),
            dailyReflectionDao = database.dailyReflectionDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndToggleTask_persistsStateProperly() = runTest {
        val taskId = repository.insertTask(
            TaskEntity(
                title = "Ship LifePilot App",
                description = "Complete full production architecture",
                priority = Priority.URGENT,
                category = Category.CAREER,
                subtasks = listOf(
                    Subtask(id = "s1", title = "Write Room entities", isCompleted = true),
                    Subtask(id = "s2", title = "Compose UI", isCompleted = false)
                )
            )
        )

        val tasks = repository.getAllTasks().first()
        assertEquals(1, tasks.size)
        assertEquals("Ship LifePilot App", tasks[0].title)
        assertEquals(Priority.URGENT, tasks[0].priority)

        // Toggle subtask
        repository.toggleSubtaskCompleted(taskId, "s2")
        val updatedTask = repository.getAllTasks().first()[0]
        assertTrue(updatedTask.subtasks.all { it.isCompleted })
        assertTrue(updatedTask.isCompleted) // Auto-completes when all subtasks are done
    }

    @Test
    fun habitStreakCalculation_andToggle_updatesStreaks() = runTest {
        val habitId = repository.insertHabit(
            HabitEntity(
                name = "Morning Deep Work",
                category = Category.CAREER,
                timeSlot = TimeSlot.MORNING,
                targetDaysPerWeek = 5
            )
        )

        val dateStr = "2026-08-22"
        repository.toggleHabitCompletion(habitId, dateStr)

        val habit = repository.getHabitById(habitId).first()
        assertNotNull(habit)
        assertEquals(1, habit?.currentStreak)
        assertEquals(1, habit?.totalCompletions)
    }

    @Test
    fun goalMilestoneToggle_updatesProgress() = runTest {
        val goalId = repository.insertGoal(
            GoalEntity(
                title = "Complete Master Android Architecture",
                category = Category.LEARNING,
                milestones = listOf(
                    Milestone(id = "m1", title = "Phase 1", isCompleted = false),
                    Milestone(id = "m2", title = "Phase 2", isCompleted = false)
                )
            )
        )

        repository.toggleMilestoneCompleted(goalId, "m1")
        val updatedGoal = repository.getGoalById(goalId).first()
        assertNotNull(updatedGoal)
        assertEquals(50, updatedGoal?.progressPercentage)

        repository.toggleMilestoneCompleted(goalId, "m2")
        val completedGoal = repository.getGoalById(goalId).first()
        assertEquals(100, completedGoal?.progressPercentage)
        assertTrue(completedGoal?.isCompleted == true)
    }

    @Test
    fun jsonExportAndImport_restoresFullDataset() = runTest {
        repository.insertTask(
            TaskEntity(title = "Backup Test Task", priority = Priority.HIGH, category = Category.FINANCE)
        )
        repository.insertHabit(
            HabitEntity(name = "Backup Test Habit", category = Category.HEALTH, timeSlot = TimeSlot.EVENING)
        )

        val exportedJson = repository.exportDataJson()
        assertTrue(exportedJson.contains("Backup Test Task"))
        assertTrue(exportedJson.contains("Backup Test Habit"))

        repository.clearAllData()
        assertEquals(0, repository.getAllTasks().first().size)

        val importSuccess = repository.importDataJson(exportedJson)
        assertTrue(importSuccess)
        assertEquals(1, repository.getAllTasks().first().size)
        assertEquals("Backup Test Task", repository.getAllTasks().first()[0].title)
    }
}
