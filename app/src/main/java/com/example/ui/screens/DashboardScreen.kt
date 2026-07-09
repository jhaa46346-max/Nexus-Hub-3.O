package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.toArgb
import com.example.data.database.TaskEntity
import com.example.ui.components.CustomBadge
import com.example.ui.components.GlassCard
import com.example.ui.viewmodel.WorkspaceViewModel

@Composable
fun DashboardScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeMode by viewModel.currentMode.collectAsState()
    val todayTasks by viewModel.tasks.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val goals by viewModel.goals.collectAsState()

    var showLogSessionDialog by remember { mutableStateOf(false) }
    var inputMinutes by remember { mutableStateOf("45") }

    // Calculate streak
    val streak = remember(sessions) {
        if (sessions.isEmpty()) 0 else {
            // Calculate pseudo streak based on unique session days
            sessions.map { it.timestamp / (1000 * 60 * 60 * 24) }.distinct().size
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Mode Banner (Styled as Daily Briefing Card)
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundBrush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        Color.Transparent
                    )
                ),
                borderColor = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DAILY BRIEFING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Welcome to Nexus Hub\nYour Intelligent Workspace",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            lineHeight = 26.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ElectricBolt,
                            contentDescription = "Active",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomBadge(
                        text = "ACTIVE WORKSPACE",
                        containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                    CustomBadge(
                        text = activeMode,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Streak and Quick Action Cards Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Streak Card
                GlassCard(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFB300).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Fire",
                                tint = Color(0xFFFF8F00)
                            )
                        }
                        Column {
                            Text(text = "Streak", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "$streak Days",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Log Session Quick Action Card
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = { showLogSessionDialog = true })
                        .testTag("log_session_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Add",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(text = "Focus Timer", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "Log Session",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Analytics Custom Canvas Chart
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Learning Consistency",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = "Chart",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Bar Chart drawn using Canvas
                val chartPrimaryColor = MaterialTheme.colorScheme.primary
                val chartSecondaryColor = MaterialTheme.colorScheme.primaryContainer
                val chartTextColor = MaterialTheme.colorScheme.onSurface.toArgb()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height

                        // Axis Constants
                        val leftMargin = 30.dp.toPx()
                        val bottomMargin = 30.dp.toPx()
                        val chartHeight = canvasHeight - bottomMargin
                        val chartWidth = canvasWidth - leftMargin

                        // Draw Gridlines
                        val gridLines = 4
                        for (i in 0..gridLines) {
                            val y = i * (chartHeight / gridLines)
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.15f),
                                start = Offset(leftMargin, y),
                                end = Offset(canvasWidth, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Sessions list (pad with defaults if empty)
                        val displaySessions = if (sessions.isEmpty()) {
                            listOf(45, 120, 30, 60, 90, 75, 110)
                        } else {
                            sessions.take(7).reversed().map { it.durationMinutes }
                        }

                        val maxMinutes = displaySessions.maxOrNull()?.toFloat() ?: 120f
                        val barCount = displaySessions.size
                        val barSpacing = 16.dp.toPx()
                        val availableWidth = chartWidth - (barSpacing * (barCount + 1))
                        val barWidth = availableWidth / barCount

                        displaySessions.forEachIndexed { index, mins ->
                            val x = leftMargin + barSpacing + (index * (barWidth + barSpacing))
                            // Calculate proportional height
                            val rawHeight = (mins / maxMinutes) * (chartHeight - 20.dp.toPx())
                            val y = chartHeight - rawHeight

                            // Draw rounded bar with Gradient Brush
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(chartPrimaryColor, chartSecondaryColor)
                                ),
                                topLeft = Offset(x, y),
                                size = Size(barWidth, rawHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )

                            // Draw labels underneath using native drawText
                            drawIntoCanvas { canvas ->
                                val paint = android.graphics.Paint().apply {
                                    color = chartTextColor
                                    textSize = 10.sp.toPx()
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                                }
                                canvas.nativeCanvas.drawText(
                                    "Day ${index + 1}",
                                    x + (barWidth / 2),
                                    canvasHeight - 8.dp.toPx(),
                                    paint
                                )
                                canvas.nativeCanvas.drawText(
                                    "${mins}m",
                                    x + (barWidth / 2),
                                    y - 6.dp.toPx(),
                                    paint
                                )
                            }
                        }
                    }
                }
            }
        }

        // Today's Priorities List header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Workspace Priorities",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${todayTasks.count { !it.isCompleted }} pending",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Today's priorities item builder
        if (todayTasks.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircleOutline,
                                contentDescription = "Done",
                                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "All tasks completed for $activeMode!",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Go to Inbox to add tasks for this mode.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        } else {
            items(todayTasks) { task ->
                TaskPriorityRow(
                    task = task,
                    onToggle = { viewModel.toggleTask(task) }
                )
            }
        }
    }

    // Log Session Dialog
    if (showLogSessionDialog) {
        AlertDialog(
            onDismissRequest = { showLogSessionDialog = false },
            title = { Text("Log Focus Session") },
            text = {
                Column {
                    Text(
                        text = "Specify how many minutes of focused work you completed in the '$activeMode' workspace.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = inputMinutes,
                        onValueChange = { inputMinutes = it },
                        label = { Text("Duration (minutes)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("log_minutes_input"),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = inputMinutes.toIntOrNull()
                        if (mins != null && mins > 0) {
                            viewModel.logSession(mins)
                            Toast.makeText(context, "Logged $mins mins in $activeMode!", Toast.LENGTH_SHORT).show()
                            showLogSessionDialog = false
                        } else {
                            Toast.makeText(context, "Please enter a valid number.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("confirm_log_session_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogSessionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TaskPriorityRow(
    task: TaskEntity,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strikeThroughTransition = animateFloatAsState(
        targetValue = if (task.isCompleted) 1f else 0f,
        label = "strikethrough"
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("task_checkbox_${task.id}")
            )

            Text(
                text = task.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            if (task.isCompleted) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Completed",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
