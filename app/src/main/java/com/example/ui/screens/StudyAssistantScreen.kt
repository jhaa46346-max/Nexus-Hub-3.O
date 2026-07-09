package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.StudyMaterialEntity
import com.example.ui.components.CustomBadge
import com.example.ui.components.GlassCard
import com.example.ui.viewmodel.WorkspaceViewModel
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun StudyAssistantScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val materials by viewModel.materials.collectAsState()
    val isGenerating by viewModel.isGeneratingStudy.collectAsState()

    var docTitle by remember { mutableStateOf("") }
    var sourceText by remember { mutableStateOf("") }
    var activeMaterialId by remember { mutableStateOf<Int?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Summary, 1: Flashcards, 2: MCQ Quiz

    val activeMaterial = remember(materials, activeMaterialId) {
        materials.find { it.id == activeMaterialId } ?: materials.firstOrNull()
    }

    LaunchedEffect(materials) {
        if (activeMaterialId == null && materials.isNotEmpty()) {
            activeMaterialId = materials.first().id
        }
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
                imageVector = Icons.Filled.School,
                contentDescription = "Study",
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "AI Study Assistant",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Generator Card (if no material is active or user wants to generate)
        var showGenerator by remember { mutableStateOf(false) }

        if (materials.isEmpty() || showGenerator) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Generate Study Material",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (materials.isNotEmpty()) {
                        IconButton(onClick = { showGenerator = false }) {
                            Icon(Icons.Filled.Close, "Close")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = docTitle,
                    onValueChange = { docTitle = it },
                    label = { Text("Topic Title") },
                    placeholder = { Text("e.g. Operating Systems: CPU Scheduling") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("study_topic_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = sourceText,
                    onValueChange = { sourceText = it },
                    label = { Text("Study Text / Slides Material") },
                    placeholder = { Text("Paste chapter paragraphs, lecture transcripts, or key formulas here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("study_content_input"),
                    maxLines = 6
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (docTitle.isBlank() || sourceText.isBlank()) {
                            Toast.makeText(context, "Please enter title & content text.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.generateStudySummaryAndCards(docTitle, sourceText)
                            docTitle = ""
                            sourceText = ""
                            showGenerator = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_study_button"),
                    enabled = !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Extracting Key Learnings...", fontSize = 13.sp)
                    } else {
                        Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = "AI")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyze & Create Quiz", fontSize = 13.sp)
                    }
                }
            }
        }

        // Active Materials List & Screen Tabs (if materials exist)
        if (materials.isNotEmpty()) {
            // Horizontal selector of documents & Plus button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Dropdown of documents
                var docsExpanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { docsExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_doc_dropdown")
                    ) {
                        Text(
                            text = activeMaterial?.title ?: "Select Document",
                            fontSize = 12.sp,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start
                        )
                        Icon(Icons.Filled.ArrowDropDown, "Dropdown")
                    }
                    DropdownMenu(
                        expanded = docsExpanded,
                        onDismissRequest = { docsExpanded = false }
                    ) {
                        materials.forEach { material ->
                            DropdownMenuItem(
                                text = { Text(material.title, fontSize = 12.sp) },
                                onClick = {
                                    activeMaterialId = material.id
                                    docsExpanded = false
                                }
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showGenerator = true },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                        .testTag("show_study_generator")
                ) {
                    Icon(Icons.Filled.Add, "New Material", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }

                IconButton(
                    onClick = {
                        activeMaterial?.let {
                            viewModel.deleteStudyMaterial(it.id)
                            activeMaterialId = null
                            Toast.makeText(context, "Deleted material.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.testTag("delete_material_button")
                ) {
                    Icon(Icons.Filled.Delete, "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                }
            }

            // Tabs layout
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_tabs")
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Box(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text("Summary", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Box(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text("Flashcards", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                    Box(modifier = Modifier.padding(vertical = 12.dp)) {
                        Text("MCQ Quiz", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tab contents
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                activeMaterial?.let { mat ->
                    when (selectedTab) {
                        0 -> StudySummaryTab(mat)
                        1 -> StudyFlashcardsTab(mat)
                        2 -> StudyMcqTab(mat)
                    }
                }
            }
        }
    }
}

@Composable
fun StudySummaryTab(material: StudyMaterialEntity) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Summary Insight Guide",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Render summary
                Text(
                    text = material.summary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
            ) {
                Text(
                    text = "Original Source Reference",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = material.sourceText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 6
                )
            }
        }
    }
}

@Composable
fun StudyFlashcardsTab(material: StudyMaterialEntity) {
    val cards = remember(material.flashcardsJson) {
        try {
            val list = mutableListOf<JSONObject>()
            val arr = JSONArray(material.flashcardsJson)
            for (i in 0 until arr.length()) {
                list.add(arr.getJSONObject(i))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    if (cards.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No flashcards generated.", color = MaterialTheme.colorScheme.outline)
        }
        return
    }

    var cardIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    // Synchronize flip state when switching cards
    LaunchedEffect(cardIndex) {
        isFlipped = false
    }

    val activeCard = cards.getOrNull(cardIndex) ?: cards.first()
    val frontText = activeCard.optString("front", "Question")
    val backText = activeCard.optString("back", "Answer")

    // Flipping animations
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardFlip"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Flashcard ${cardIndex + 1} of ${cards.size}",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 3D Flipping Card Visual
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 8 * density
                }
                .clickable { isFlipped = !isFlipped }
                .testTag("flashcard_flip_click"),
            contentAlignment = Alignment.Center
        ) {
            if (rotation <= 90f) {
                // Front Side
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.QuestionMark, "Question", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = frontText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "TAP TO FLIP ANSWER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            } else {
                // Back Side (mirrored back so text draws correctly)
                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.TipsAndUpdates, "Answer", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = backText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "TAP TO RETURN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // Navigation Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { if (cardIndex > 0) cardIndex-- },
                enabled = cardIndex > 0,
                modifier = Modifier.testTag("flashcard_prev_button")
            ) {
                Icon(Icons.Filled.ArrowBack, "Prev")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Previous")
            }

            OutlinedButton(
                onClick = { if (cardIndex < cards.size - 1) cardIndex++ },
                enabled = cardIndex < cards.size - 1,
                modifier = Modifier.testTag("flashcard_next_button")
            ) {
                Text("Next")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Filled.ArrowForward, "Next")
            }
        }
    }
}

@Composable
fun StudyMcqTab(material: StudyMaterialEntity) {
    val mcqs = remember(material.mcqsJson) {
        try {
            val list = mutableListOf<JSONObject>()
            val arr = JSONArray(material.mcqsJson)
            for (i in 0 until arr.length()) {
                list.add(arr.getJSONObject(i))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    if (mcqs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No multiple choice questions generated.", color = MaterialTheme.colorScheme.outline)
        }
        return
    }

    var mcqIndex by remember { mutableIntStateOf(0) }
    var selectedAnswerIndex by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }

    val activeMcq = mcqs.getOrNull(mcqIndex) ?: mcqs.first()
    val question = activeMcq.optString("question", "Question text")
    val optionsArray = activeMcq.optJSONArray("options") ?: JSONArray()
    val correctIndex = activeMcq.optInt("correctIndex", 0)
    val explanation = activeMcq.optString("explanation", "")

    val options = remember(optionsArray) {
        val list = mutableListOf<String>()
        for (i in 0 until optionsArray.length()) {
            list.add(optionsArray.getString(i))
        }
        list
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${mcqIndex + 1} of ${mcqs.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CustomBadge(
                text = "Score: $score / ${mcqs.size}",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = question,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Render MCQ choices
        options.forEachIndexed { idx, option ->
            val isSelected = selectedAnswerIndex == idx
            val isCorrectOption = idx == correctIndex
            val hasAnswered = selectedAnswerIndex != null

            val cardBg = when {
                hasAnswered && isCorrectOption -> Color(0xFFE8F5E9) // Correct option is always highlighted green
                isSelected && !isCorrectOption -> Color(0xFFFFEBEE) // Wrong selection is highlighted red
                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                else -> MaterialTheme.colorScheme.surface
            }

            val cardBorder = when {
                hasAnswered && isCorrectOption -> Color(0xFF4CAF50)
                isSelected && !isCorrectOption -> Color(0xFFF44336)
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
            }

            Card(
                onClick = {
                    if (selectedAnswerIndex == null) {
                        selectedAnswerIndex = idx
                        if (idx == correctIndex) {
                            score++
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mcq_option_${mcqIndex}_$idx"),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(1.dp, cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val indicatorChar = ('A' + idx).toString()
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = indicatorChar,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = option,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Explanation text after answered
        if (selectedAnswerIndex != null) {
            val isCorrect = selectedAnswerIndex == correctIndex
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = if (isCorrect) Color(0xFFE8F5E9).copy(alpha = 0.6f) else Color(0xFFFFEBEE).copy(alpha = 0.6f),
                borderColor = if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.4f) else Color(0xFFF44336).copy(alpha = 0.4f)
            ) {
                Text(
                    text = if (isCorrect) "✔ Correct Answer!" else "❌ Incorrect.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = explanation,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Next question button
            if (mcqIndex < mcqs.size - 1) {
                Button(
                    onClick = {
                        mcqIndex++
                        selectedAnswerIndex = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mcq_next_question_button")
                ) {
                    Text("Next Question")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Filled.NavigateNext, "Next")
                }
            } else {
                Button(
                    onClick = {
                        // Reset quiz
                        mcqIndex = 0
                        selectedAnswerIndex = null
                        score = 0
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mcq_reset_quiz")
                ) {
                    Icon(Icons.Filled.RestartAlt, "Reset")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restart Quiz")
                }
            }
        }
    }
}
