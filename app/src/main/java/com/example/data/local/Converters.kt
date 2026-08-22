package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.Category
import com.example.data.model.Milestone
import com.example.data.model.Priority
import com.example.data.model.Subtask
import com.example.data.model.TimeSlot
import org.json.JSONArray
import org.json.JSONObject

class Converters {

    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.fromString(value)

    @TypeConverter
    fun fromCategory(category: Category): String = category.name

    @TypeConverter
    fun toCategory(value: String): Category = Category.fromString(value)

    @TypeConverter
    fun fromTimeSlot(slot: TimeSlot): String = slot.name

    @TypeConverter
    fun toTimeSlot(value: String): TimeSlot = TimeSlot.fromString(value)

    @TypeConverter
    fun fromSubtasks(subtasks: List<Subtask>): String {
        val array = JSONArray()
        for (subtask in subtasks) {
            val obj = JSONObject().apply {
                put("id", subtask.id)
                put("title", subtask.title)
                put("isCompleted", subtask.isCompleted)
            }
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toSubtasks(jsonString: String?): List<Subtask> {
        if (jsonString.isNullOrBlank()) return emptyList()
        val list = mutableListOf<Subtask>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Subtask(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }
        } catch (e: Exception) {
            // Safe fallback
        }
        return list
    }

    @TypeConverter
    fun fromMilestones(milestones: List<Milestone>): String {
        val array = JSONArray()
        for (m in milestones) {
            val obj = JSONObject().apply {
                put("id", m.id)
                put("title", m.title)
                put("isCompleted", m.isCompleted)
                if (m.targetDate != null) put("targetDate", m.targetDate)
            }
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toMilestones(jsonString: String?): List<Milestone> {
        if (jsonString.isNullOrBlank()) return emptyList()
        val list = mutableListOf<Milestone>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Milestone(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        isCompleted = obj.optBoolean("isCompleted", false),
                        targetDate = if (obj.has("targetDate")) obj.getLong("targetDate") else null
                    )
                )
            }
        } catch (e: Exception) {
            // Safe fallback
        }
        return list
    }
}
