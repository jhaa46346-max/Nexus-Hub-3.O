package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.viewmodel.WorkspaceViewModel

@Composable
fun CareerProjectScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    
    val projectText by viewModel.aiProjectOutput.collectAsState()
    val careerText by viewModel.aiCareerOutput.collectAsState()
    val isGenerating by viewModel.isGeneratingAiLab.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Project Architect, 1: Career Coach

    var projectDescription by remember { mutableStateOf("") }
    var careerProfile by remember { mutableStateOf("") }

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
                imageVector = Icons.Filled.Psychology,
                contentDescription = "AI Lab",
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "AI Architect & Career Lab",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Tab Selector
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_lab_tabs")
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Box(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text("Project Architect", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Box(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text("Career Coach", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Tab Content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (selectedTab == 0) {
                // Project Architect Screen
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Describe your project idea in plain words:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = projectDescription,
                            onValueChange = { projectDescription = it },
                            placeholder = { Text("e.g. An offline-first notes application with a biometric locked folder and SQLite Room DB sync.") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .testTag("project_description_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (projectDescription.isBlank()) {
                                    Toast.makeText(context, "Please describe the project.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.generateProjectLayout(projectDescription)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_project_blueprint_button"),
                            enabled = !isGenerating
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Modeling Architecture...", fontSize = 13.sp)
                            } else {
                                Icon(Icons.Filled.AutoAwesome, "AI")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Modular Blueprint", fontSize = 13.sp)
                            }
                        }
                    }

                    // Output Blueprint Card
                    if (projectText.isNotBlank()) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Architectural Blueprint",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(projectText))
                                        Toast.makeText(context, "Copied blueprint!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("copy_project_blueprint")
                                ) {
                                    Icon(Icons.Filled.Share, "Share/Copy")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                item {
                                    Text(
                                        text = projectText,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No blueprint generated. Describe an idea to begin.", color = MaterialTheme.colorScheme.outline, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                // Career Coach Screen
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Paste profile keywords or skill highlights:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = careerProfile,
                            onValueChange = { careerProfile = it },
                            placeholder = { Text("e.g. 3rd year CS student. Knows Kotlin, Python, basic SQL. Interested in Mobile Dev and DevOps.") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .testTag("career_profile_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (careerProfile.isBlank()) {
                                    Toast.makeText(context, "Please enter your profile details.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.generateCareerReview(careerProfile)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generate_career_coach_button"),
                            enabled = !isGenerating
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Auditing Professional Gap...", fontSize = 13.sp)
                            } else {
                                Icon(Icons.Filled.AutoAwesome, "AI")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyze Skill Gaps & Prep", fontSize = 13.sp)
                            }
                        }
                    }

                    // Output Career Card
                    if (careerText.isNotBlank()) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Career & Interview Review",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(careerText))
                                        Toast.makeText(context, "Copied coach recommendations!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("copy_career_blueprint")
                                ) {
                                    Icon(Icons.Filled.Share, "Share/Copy")
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                item {
                                    Text(
                                        text = careerText,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No career review generated. Enter profile details to audit.", color = MaterialTheme.colorScheme.outline, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
