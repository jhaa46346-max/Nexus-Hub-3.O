package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.GoalEntity
import com.example.ui.components.CustomBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.ProgressRing
import com.example.ui.viewmodel.WorkspaceViewModel
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun GoalPlannerScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val goals by viewModel.goals.collectAsState()
    val isGenerating by viewModel.isGeneratingRoadmap.collectAsState()

    var goalTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("CODING") }
    var expandedGoalId by remember { mutableStateOf<Int?>(null) }

    val categories = listOf("STUDY", "CODING", "CYBERSECURITY", "PLACEMENT", "FREELANCING", "CREATOR", "RESEARCH")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Goal Planner Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AssignmentTurnedIn,
                contentDescription = "Goals",
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "AI Goal Planner",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Generator Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "What is your main career or academic goal?",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = goalTitle,
                onValueChange = { goalTitle = it },
                placeholder = { Text("e.g. Become an Ethical Hacker in 6 months") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Categories Selector Chips
            Text(text = "Category Context", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Render first 4 in a row, or a simple flow. To keep code extremely neat, we'll render as scrollable row
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.take(4).forEach { cat ->
                            val isSel = cat == selectedCategory
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 10.sp) },
                                modifier = Modifier.testTag("category_chip_$cat")
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.drop(4).forEach { cat ->
                    val isSel = cat == selectedCategory
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 10.sp) },
                        modifier = Modifier.testTag("category_chip_$cat")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (goalTitle.isBlank()) {
                        Toast.makeText(context, "Please enter a goal description.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.createGoalRoadmap(goalTitle, selectedCategory)
                        goalTitle = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_roadmap_button"),
                enabled = !isGenerating
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Architecting Roadmap...", fontSize = 13.sp)
                } else {
                    Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = "AI")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Smart Roadmap", fontSize = 13.sp)
                }
            }
        }

        // List of roadmaps
        Text(
            text = "Active Goals & Milestones",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (goals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.AddTask,
                        contentDescription = "Empty goals",
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No active goal pathways generated.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Enter a goal above and tap 'Generate' to begin.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(goals) { goal ->
                    GoalCardItem(
                        goal = goal,
                        isExpanded = expandedGoalId == goal.id,
                        onToggleExpand = {
                            expandedGoalId = if (expandedGoalId == goal.id) null else goal.id
                        },
                        onStepCheck = { stepNumber ->
                            viewModel.toggleRoadmapStep(goal, stepNumber)
                        },
                        onDelete = { viewModel.deleteGoal(goal.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun GoalCardItem(
    goal: GoalEntity,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onStepCheck: (Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stepsList = remember(goal.roadmapJson) {
        try {
            val list = mutableListOf<JSONObject>()
            val arr = JSONArray(goal.roadmapJson)
            for (i in 0 until arr.length()) {
                list.add(arr.getJSONObject(i))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("goal_item_${goal.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Summary row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left progress ring
                ProgressRing(progress = goal.progress)

                // Goal description
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CustomBadge(
                            text = goal.category,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        CustomBadge(
                            text = goal.targetDate,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = goal.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Expand Chevron or Delete
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_goal_${goal.id}")) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete Goal",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Expand Steps",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Expanded Roadmap Steps
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    Text(
                        text = "Roadmap Steps",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    stepsList.forEachIndexed { index, step ->
                        val stepNumber = step.optInt("stepNumber", index + 1)
                        val title = step.optString("title", "Step $stepNumber")
                        val duration = step.optString("duration", "Week 1")
                        val desc = step.optString("description", "")
                        val resources = step.optString("resources", "")
                        val status = step.optString("status", "PENDING")
                        val isComp = status == "COMPLETED"

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isComp) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                    else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isComp) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Timeline circle indicator
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isComp) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$stepNumber",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isComp) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Step Details
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isComp) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    CustomBadge(
                                        text = duration,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = desc,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (resources.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Resources: $resources",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // Complete Checkbox
                            Checkbox(
                                checked = isComp,
                                onCheckedChange = { onStepCheck(stepNumber) },
                                modifier = Modifier.testTag("step_check_${goal.id}_$stepNumber")
                            )
                        }
                    }
                }
            }
        }
    }
}
