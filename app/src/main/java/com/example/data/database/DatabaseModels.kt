package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val targetDate: String,
    val category: String, // e.g. "CODING", "STUDY", "CYBERSECURITY"
    val progress: Float = 0f,
    val roadmapJson: String = "" // JSON string containing steps list
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val mode: String, // e.g. "STUDY", "CODING", etc.
    val timestamp: Long = System.currentTimeMillis(),
    val tags: String = ""
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val isCompleted: Boolean = false,
    val mode: String, // e.g. "STUDY", "CODING", etc.
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_materials")
data class StudyMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val sourceText: String,
    val summary: String = "",
    val flashcardsJson: String = "", // JSON representing a list of flashcards
    val mcqsJson: String = "", // JSON representing a list of MCQs
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "analytics_sessions")
data class AnalyticsSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mode: String,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis()
)
