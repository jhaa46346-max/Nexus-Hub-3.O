package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CustomBadge
import com.example.ui.components.GlassCard
import com.example.ui.viewmodel.WorkspaceViewModel

data class GraphNode(
    val id: Int,
    val title: String,
    val type: String, // "NOTE", "GOAL", "SKILL"
    val description: String,
    val rx: Float, // Relative X (0f to 1f)
    val ry: Float, // Relative Y (0f to 1f)
    val color: Color,
    val connections: List<Int>
)

@Composable
fun KnowledgeGraphScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val activeMode by viewModel.currentMode.collectAsState()
    val goals by viewModel.goals.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val density = LocalDensity.current

    // Resolve Compose-specific Material colors in outer composable scope
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    // Setup visual nodes representing notes, goals, and core workspace skills
    val nodes = remember(activeMode, goals, notes) {
        val list = mutableListOf<GraphNode>()

        // 1. Add core workspace skills
        list.add(GraphNode(1, "Git Workflow", "SKILL", "Branching mechanics & standard commit structures", 0.5f, 0.5f, Color(0xFF2196F3), listOf(2, 3)))
        list.add(GraphNode(2, "Compose UI", "SKILL", "Modern declarative user interface design with state triggers", 0.25f, 0.35f, Color(0xFFE91E63), listOf(1, 4)))
        list.add(GraphNode(3, "Room SQLite", "SKILL", "Robust local persistence with flow channels", 0.75f, 0.35f, Color(0xFF4CAF50), listOf(1, 5)))

        // 2. Add dynamic active goals
        goals.forEachIndexed { idx, goal ->
            val nodeId = 10 + idx
            list.add(
                GraphNode(
                    id = nodeId,
                    title = goal.title,
                    type = "GOAL",
                    description = "Active Roadmap Progress: ${(goal.progress * 100).toInt()}% completed.",
                    rx = 0.35f + (idx * 0.15f),
                    ry = 0.18f + (idx * 0.05f),
                    color = Color(0xFFFF9800),
                    connections = listOf(2, 3)
                )
            )
        }

        // 3. Add active notes
        notes.take(3).forEachIndexed { idx, note ->
            val nodeId = 30 + idx
            list.add(
                GraphNode(
                    id = nodeId,
                    title = note.title,
                    type = "NOTE",
                    description = note.content,
                    rx = 0.2f + (idx * 0.25f),
                    ry = 0.72f - (idx * 0.05f),
                    color = Color(0xFF9C27B0),
                    connections = listOf(1, 2)
                )
            )
        }

        list
    }

    var selectedNodeId by remember { mutableStateOf<Int?>(1) }
    val selectedNode = remember(nodes, selectedNodeId) {
        nodes.find { it.id == selectedNodeId }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Hub,
                contentDescription = "Graph",
                tint = primaryColor
            )
            Text(
                text = "Workspace Knowledge Graph",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = onSurfaceColor
            )
        }

        // Subtitle instructions
        Text(
            text = "Tap on nodes inside the graph panel below to trace connections and explore conceptual relationships.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Knowledge Graph Canvas Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f)
                .clip(RoundedCornerShape(16.dp))
                .background(surfaceVariantColor.copy(alpha = 0.25f))
                .pointerInput(nodes) {
                    detectTapGestures { offset ->
                        // Detect click on nodes (radius ~ 24dp)
                        val radiusPx = with(density) { 24.dp.toPx() }
                        val clicked = nodes.find { node ->
                            val nx = node.rx * size.width
                            val ny = node.ry * size.height
                            val dx = offset.x - nx
                            val dy = offset.y - ny
                            (dx * dx + dy * dy) <= (radiusPx * radiusPx)
                        }
                        if (clicked != null) {
                            selectedNodeId = clicked.id
                        }
                    }
                }
                .testTag("knowledge_graph_box")
        ) {
            val labelColor = onSurfaceColor.toArgb()
            val textPaint = remember(density, labelColor) {
                android.graphics.Paint().apply {
                    color = labelColor
                    textSize = with(density) { 10.sp.toPx() }
                    textAlign = android.graphics.Paint.Align.CENTER
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw Connection Lines First
                nodes.forEach { node ->
                    val x1 = node.rx * w
                    val y1 = node.ry * h

                    node.connections.forEach { targetId ->
                        val targetNode = nodes.find { it.id == targetId }
                        if (targetNode != null) {
                            val x2 = targetNode.rx * w
                            val y2 = targetNode.ry * h

                            val isHighlightedConnection =
                                selectedNodeId == node.id || selectedNodeId == targetId

                            drawLine(
                                color = if (isHighlightedConnection) primaryColor
                                else Color.Gray.copy(alpha = 0.25f),
                                start = Offset(x1, y1),
                                end = Offset(x2, y2),
                                strokeWidth = if (isHighlightedConnection) 2.dp.toPx() else 1.dp.toPx()
                            )
                        }
                    }
                }

                // Draw Nodes
                nodes.forEach { node ->
                    val x = node.rx * w
                    val y = node.ry * h
                    val isSelected = selectedNodeId == node.id

                    // Glowing backdrop
                    drawCircle(
                        color = node.color.copy(alpha = if (isSelected) 0.35f else 0.15f),
                        radius = 24.dp.toPx(),
                        center = Offset(x, y)
                    )

                    // Core circle
                    drawCircle(
                        color = node.color,
                        radius = 14.dp.toPx(),
                        center = Offset(x, y)
                    )

                    // Outer border
                    drawCircle(
                        color = if (isSelected) primaryColor else Color.White.copy(alpha = 0.5f),
                        radius = 16.dp.toPx(),
                        style = Stroke(width = 2.dp.toPx()),
                        center = Offset(x, y)
                    )

                    // Text titles drawIntoCanvas
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(
                            node.title.take(12),
                            x,
                            y + 28.dp.toPx(),
                            textPaint
                        )
                    }
                }
            }
        }

        // Details Panel Card of Selected Node
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f)
        ) {
            selectedNode?.let { node ->
                GlassCard(
                    modifier = Modifier.fillMaxSize(),
                    borderColor = node.color.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = node.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = onSurfaceColor
                        )
                        CustomBadge(
                            text = node.type,
                            containerColor = node.color.copy(alpha = 0.2f),
                            contentColor = node.color
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = node.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
