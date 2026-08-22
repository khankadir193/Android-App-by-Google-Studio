package com.example

import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.HabitEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.model.Category
import com.example.data.model.Milestone
import com.example.data.model.Priority
import com.example.data.model.Subtask
import com.example.data.model.TimeSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainModelsTest {

    @Test
    fun goalProgressPercentage_calculatesCorrectly() {
        val goalWithMilestones = GoalEntity(
            id = 1,
            title = "Launch Mobile App",
            category = Category.CAREER,
            milestones = listOf(
                Milestone(id = "1", title = "Design UI", isCompleted = true),
                Milestone(id = "2", title = "Implement Room DB", isCompleted = true),
                Milestone(id = "3", title = "Write Tests", isCompleted = false),
                Milestone(id = "4", title = "Release to Play Store", isCompleted = false)
            )
        )

        assertEquals(50, goalWithMilestones.progressPercentage)
        assertFalse(goalWithMilestones.isCompleted)
    }

    @Test
    fun completedGoal_returns100Percent() {
        val completedGoal = GoalEntity(
            id = 2,
            title = "Run Marathon",
            category = Category.HEALTH,
            isCompleted = true,
            milestones = emptyList()
        )

        assertEquals(100, completedGoal.progressPercentage)
    }

    @Test
    fun taskPriorityLevel_ordersCorrectly() {
        assertTrue(Priority.URGENT.level > Priority.HIGH.level)
        assertTrue(Priority.HIGH.level > Priority.MEDIUM.level)
        assertTrue(Priority.MEDIUM.level > Priority.LOW.level)
    }

    @Test
    fun categoryFromString_handlesFallback() {
        assertEquals(Category.CAREER, Category.fromString("CAREER"))
        assertEquals(Category.PERSONAL, Category.fromString("UNKNOWN_VALUE"))
    }

    @Test
    fun timeSlotFromString_handlesFallback() {
        assertEquals(TimeSlot.MORNING, TimeSlot.fromString("MORNING"))
        assertEquals(TimeSlot.ANYTIME, TimeSlot.fromString("INVALID_SLOT"))
    }
}
