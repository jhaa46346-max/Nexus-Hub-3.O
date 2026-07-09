package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CustomBadge
import com.example.ui.components.GlassCard
import com.example.ui.viewmodel.WorkspaceViewModel
import java.util.*

data class ModeItem(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun WorkspaceModesScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val activeMode by viewModel.currentMode.collectAsState()
    val context = LocalContext.current

    val modes = listOf(
        ModeItem("STUDY", "Academics & Exam Prep", Icons.Filled.School, Color(0xFF4CAF50)),
        ModeItem("CODING", "Dev Projects & DSA", Icons.Filled.Code, Color(0xFF2196F3)),
        ModeItem("CYBERSECURITY", "Labs, Tools & Audits", Icons.Filled.Security, Color(0xFFF44336)),
        ModeItem("PLACEMENT", "Jobs, Prep & Resumes", Icons.Filled.Work, Color(0xFF9C27B0)),
        ModeItem("FREELANCING", "Clients, Gigs & Invoices", Icons.Filled.MonetizationOn, Color(0xFFFF9800)),
        ModeItem("CREATOR", "Titles, Ideas & Editing", Icons.Filled.VideoCameraFront, Color(0xFFE91E63)),
        ModeItem("RESEARCH", "Papers, Notes & Sources", Icons.Filled.Science, Color(0xFF00BCD4))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mode Grid Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Layers,
                contentDescription = "Workspaces",
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Workspace Configurations",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Active Workspace Mode Visual
        val currentItem = remember(activeMode, modes) { modes.find { it.name == activeMode } ?: modes.first() }
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundBrush = Brush.verticalGradient(
                colors = listOf(
                    currentItem.color.copy(alpha = 0.15f),
                    Color.Transparent
                )
            ),
            borderColor = Color.White.copy(alpha = 0.1f),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(currentItem.color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = currentItem.icon,
                        contentDescription = currentItem.name,
                        tint = currentItem.color,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentItem.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CustomBadge(
                            text = "ACTIVE",
                            containerColor = currentItem.color,
                            contentColor = Color.White
                        )
                    }
                    Text(
                        text = currentItem.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 7-Modes Selector Grid
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(modes) { item ->
                    val isSelected = item.name == activeMode
                    Card(
                        onClick = {
                            viewModel.changeMode(item.name)
                            Toast.makeText(context, "${item.name} workspace activated!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("mode_card_${item.name}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            }
                        ),
                        border = if (isSelected) {
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(item.color.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.name,
                                        tint = item.color,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.RadioButtonChecked,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = item.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.description,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Mode Specialized Widget Card
        Text(
            text = "Active Specialized Tool",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (activeMode) {
                "STUDY" -> StudySpecializedWidget()
                "CODING" -> CodingSpecializedWidget()
                "CYBERSECURITY" -> CybersecuritySpecializedWidget()
                "PLACEMENT" -> PlacementSpecializedWidget()
                "FREELANCING" -> FreelancingSpecializedWidget()
                "CREATOR" -> CreatorSpecializedWidget()
                "RESEARCH" -> ResearchSpecializedWidget()
                else -> StudySpecializedWidget()
            }
        }
    }
}

// --- Specialized Mode Widgets ---

@Composable
fun StudySpecializedWidget() {
    GlassCard(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.School, "Study", tint = Color(0xFF4CAF50))
            Text("Active Recall Engine", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Use the Study Lab in the bottom navigation menu to upload text slides, generate summarizing key points, flashcards, and testing MCQs.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("★ Tip: Keep focus intervals to 25 mins (Pomodoro) to improve overall cognitive speed.", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF4CAF50))
    }
}

@Composable
fun CodingSpecializedWidget() {
    GlassCard(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.Code, "Coding", tint = Color(0xFF2196F3))
            Text("Architecture Blueprint Hub", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Head over to the AI Lab in the menu. Paste a project description and click generate to instantly get complete architecture layouts, package hierarchies, and Git flow setups.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("★ Tip: Use consistent Git tags (e.g. feat:, fix:) for clean, automated releases.", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2196F3))
    }
}

@Composable
fun CybersecuritySpecializedWidget() {
    var rawText by remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    GlassCard(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.Security, "Cybersecurity", tint = Color(0xFFF44336))
            Text("Base64 Security Cipher Utility", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = rawText,
            onValueChange = { rawText = it },
            placeholder = { Text("Enter string to encode/decode", fontSize = 11.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("cyber_widget_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    outputText = try {
                        android.util.Base64.encodeToString(rawText.toByteArray(), android.util.Base64.NO_WRAP)
                    } catch (e: Exception) {
                        "Invalid input"
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .testTag("cyber_widget_encode"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
            ) {
                Text("Encode", fontSize = 12.sp)
            }

            Button(
                onClick = {
                    outputText = try {
                        String(android.util.Base64.decode(rawText, android.util.Base64.DEFAULT))
                    } catch (e: Exception) {
                        "Failed: Invalid Base64 code"
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .testTag("cyber_widget_decode"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Decode", fontSize = 12.sp)
            }
        }

        if (outputText.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(8.dp)
                    .clickable {
                        clipboard.setText(AnnotatedString(outputText))
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = outputText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy",
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun PlacementSpecializedWidget() {
    GlassCard(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.Work, "Placement", tint = Color(0xFF9C27B0))
            Text("Career Coach Assistant", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Launch the AI Lab in the menu and select the 'Career Coach' tab. Paste your current skill highlights, portfolio list, or draft resume to perform an intensive gap analysis and practice mock interviewer prep.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("★ Tip: Mock testing is key. Spend 15 minutes daily on structural interview Q&A.", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF9C27B0))
    }
}

@Composable
fun FreelancingSpecializedWidget() {
    var rate by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    GlassCard(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.MonetizationOn, "Freelance", tint = Color(0xFFFF9800))
            Text("Freelancing Fee Calculator", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = rate,
                onValueChange = { rate = it },
                placeholder = { Text("Rate ($/hr)", fontSize = 10.sp) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("freelance_rate"),
                singleLine = true
            )
            OutlinedTextField(
                value = hours,
                onValueChange = { hours = it },
                placeholder = { Text("Hours", fontSize = 10.sp) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("freelance_hours"),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val rVal = rate.toDoubleOrNull() ?: 0.0
                val hVal = hours.toDoubleOrNull() ?: 0.0
                val total = rVal * hVal
                result = if (total > 0) {
                    "Total Invoiceable: $${String.format(Locale.US, "%.2f", total)} (est. tax included)"
                } else {
                    "Enter rate & hours"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .testTag("freelance_calculate"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
        ) {
            Text("Calculate Invoice", fontSize = 12.sp)
        }

        if (result.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("freelance_result")
            )
        }
    }
}

@Composable
fun CreatorSpecializedWidget() {
    var titleText by remember { mutableStateOf("") }
    val length = titleText.length
    val words = if (titleText.isBlank()) 0 else titleText.split("\\s+".toRegex()).size

    GlassCard(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.VideoCameraFront, "Creator", tint = Color(0xFFE91E63))
            Text("Title Engagement Analyzer", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = titleText,
            onValueChange = { titleText = it },
            placeholder = { Text("Type title draft (e.g. My Coding Project)", fontSize = 11.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("creator_widget_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Characters: $length / 60 (Optimal)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Words count: $words / 8 (Optimal)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            CustomBadge(
                text = if (length in 20..50) "EXCELLENT SIZE" else "IMPROVE SIZE",
                containerColor = if (length in 20..50) Color(0xFF4CAF50) else Color(0xFFFF9800),
                contentColor = Color.White
            )
        }
    }
}

@Composable
fun ResearchSpecializedWidget() {
    var author by remember { mutableStateOf("") }
    var paperTitle by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var formattedCitation by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    GlassCard(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.Science, "Research", tint = Color(0xFF00BCD4))
            Text("APA Citation Formatting Tool", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                placeholder = { Text("Author", fontSize = 10.sp) },
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp),
                singleLine = true
            )
            OutlinedTextField(
                value = year,
                onValueChange = { year = it },
                placeholder = { Text("Year", fontSize = 10.sp) },
                modifier = Modifier
                    .weight(0.8f)
                    .height(48.dp),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = paperTitle,
            onValueChange = { paperTitle = it },
            placeholder = { Text("Document / Paper Title", fontSize = 11.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = {
                val cleanAuthor = if (author.isBlank()) "Unknown" else author
                val cleanYear = if (year.isBlank()) "n.d." else year
                val cleanTitle = if (paperTitle.isBlank()) "Untitled Document" else paperTitle
                formattedCitation = "$cleanAuthor. ($cleanYear). $cleanTitle. Nexus Digital Workspace Library."
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BCD4))
        ) {
            Text("Format Citation", fontSize = 11.sp)
        }

        if (formattedCitation.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(6.dp)
                    .clickable {
                        clipboard.setText(AnnotatedString(formattedCitation))
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedCitation,
                    fontSize = 10.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.ContentCopy, "Copy", modifier = Modifier.size(12.dp))
            }
        }
    }
}
