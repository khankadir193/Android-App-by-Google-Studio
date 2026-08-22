package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Category
import com.example.data.model.Priority
import com.example.ui.theme.CategoryCareerColor
import com.example.ui.theme.CategoryFinanceColor
import com.example.ui.theme.CategoryHealthColor
import com.example.ui.theme.CategoryLearningColor
import com.example.ui.theme.CategoryPersonalColor
import com.example.ui.theme.CategoryRelationshipsColor
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import com.example.ui.theme.PriorityUrgent

@Composable
fun PriorityBadge(priority: Priority, modifier: Modifier = Modifier) {
    val (bgColor, textColor) = when (priority) {
        Priority.LOW -> PriorityLow.copy(alpha = 0.15f) to PriorityLow
        Priority.MEDIUM -> PriorityMedium.copy(alpha = 0.2f) to PriorityMedium
        Priority.HIGH -> PriorityHigh.copy(alpha = 0.15f) to PriorityHigh
        Priority.URGENT -> PriorityUrgent.copy(alpha = 0.15f) to PriorityUrgent
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = priority.displayName,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

fun getCategoryColor(category: Category): Color {
    return when (category) {
        Category.CAREER -> CategoryCareerColor
        Category.HEALTH -> CategoryHealthColor
        Category.LEARNING -> CategoryLearningColor
        Category.FINANCE -> CategoryFinanceColor
        Category.PERSONAL -> CategoryPersonalColor
        Category.RELATIONSHIPS -> CategoryRelationshipsColor
    }
}

@Composable
fun CategoryChip(category: Category, modifier: Modifier = Modifier) {
    val color = getCategoryColor(category)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = category.displayName,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 5.dp)
        )
    }
}

@Composable
fun StreakBadge(streak: Int, modifier: Modifier = Modifier) {
    val flameColor = if (streak > 0) Color(0xFFC05C33) else MaterialTheme.colorScheme.onSurfaceVariant
    val bgColor = if (streak > 0) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.LocalFireDepartment,
            contentDescription = "Streak",
            tint = flameColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "$streak d",
            color = flameColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 3.dp)
        )
    }
}
