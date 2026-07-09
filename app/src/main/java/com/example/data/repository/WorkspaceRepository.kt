package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.database.*
import com.example.data.network.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class WorkspaceRepository(private val context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val goalDao = database.goalDao()
    private val noteDao = database.noteDao()
    private val taskDao = database.taskDao()
    private val studyMaterialDao = database.studyMaterialDao()
    private val analyticsDao = database.analyticsDao()

    // Active Workspace Mode
    private val _currentMode = MutableStateFlow("STUDY")
    val currentMode: StateFlow<String> = _currentMode.asStateFlow()

    fun setWorkspaceMode(mode: String) {
        _currentMode.value = mode
    }

    // --- Goals ---
    val allGoals: Flow<List<GoalEntity>> = goalDao.getAllGoals()

    suspend fun insertGoal(goal: GoalEntity): Long = goalDao.insertGoal(goal)
    suspend fun updateGoal(goal: GoalEntity) = goalDao.updateGoal(goal)
    suspend fun deleteGoalById(id: Int) = goalDao.deleteGoalById(id)

    suspend fun generateGoalRoadmap(title: String, category: String): Boolean {
        val systemPrompt = """
            You are an expert personal development coach and roadmap architect.
            Generate a detailed, step-by-step roadmap for the goal: "$title" under category "$category".
            You MUST respond with a valid JSON array of steps exactly matching this format:
            [
              {
                "stepNumber": 1,
                "title": "Step title here",
                "duration": "Week 1-2",
                "description": "Step details and actions here",
                "resources": "Resource link 1, Resource link 2",
                "status": "PENDING"
              }
            ]
            Provide exactly 4 to 5 key milestone steps. Do not include any markdown syntax like ```json or prefix text. Return only the raw JSON.
        """.trimIndent()

        val response = GeminiClient.generateContent(
            prompt = "Generate a roadmap for: $title",
            systemInstruction = systemPrompt,
            responseJson = true
        )

        val cleanJson = if (response != null) {
            cleanJsonResponse(response)
        } else {
            // High-quality fallback if API key is not present/failed
            createFallbackRoadmap(title, category)
        }

        val goal = GoalEntity(
            title = title,
            targetDate = "6 Months",
            category = category,
            progress = 0f,
            roadmapJson = cleanJson
        )
        insertGoal(goal)
        return true
    }

    // --- Notes ---
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()
    fun getNotesByMode(mode: String): Flow<List<NoteEntity>> = noteDao.getNotesByMode(mode)

    suspend fun insertNote(note: NoteEntity) = noteDao.insertNote(note)
    suspend fun deleteNoteById(id: Int) = noteDao.deleteNoteById(id)

    // --- Tasks ---
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    fun getTasksByMode(mode: String): Flow<List<TaskEntity>> = taskDao.getTasksByMode(mode)

    suspend fun insertTask(task: TaskEntity) = taskDao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = taskDao.updateTask(task)
    suspend fun deleteTaskById(id: Int) = taskDao.deleteTaskById(id)

    // --- Study Materials ---
    val allMaterials: Flow<List<StudyMaterialEntity>> = studyMaterialDao.getAllMaterials()

    suspend fun deleteMaterialById(id: Int) = studyMaterialDao.deleteMaterialById(id)

    suspend fun generateStudyMaterial(title: String, contentText: String): Boolean {
        val systemPrompt = """
            You are an elite academic tutor. Analyze the content provided and generate a response in valid JSON.
            The JSON MUST have exactly these three fields:
            1. "summary": "A cohesive markdown-formatted summary of the key highlights and learnings."
            2. "flashcards": [
                 {"front": "Flashcard question or key term", "back": "Clear answer or explanation"}
               ]
            3. "mcqs": [
                 {
                   "question": "Multiple choice question text",
                   "options": ["Option A", "Option B", "Option C", "Option D"],
                   "correctIndex": 0,
                   "explanation": "Why this option is correct."
                 }
               ]
            Return ONLY the raw JSON string without any markdown wraps like ```json.
        """.trimIndent()

        val response = GeminiClient.generateContent(
            prompt = "Analyze this content:\n$contentText",
            systemInstruction = systemPrompt,
            responseJson = true
        )

        val cleanJson = if (response != null) {
            cleanJsonResponse(response)
        } else {
            createFallbackStudyMaterial(title, contentText)
        }

        try {
            val jsonObject = JSONObject(cleanJson)
            val summary = jsonObject.optString("summary", "No summary generated.")
            val flashcards = jsonObject.optJSONArray("flashcards")?.toString() ?: "[]"
            val mcqs = jsonObject.optJSONArray("mcqs")?.toString() ?: "[]"

            val material = StudyMaterialEntity(
                title = title,
                sourceText = contentText,
                summary = summary,
                flashcardsJson = flashcards,
                mcqsJson = mcqs
            )
            studyMaterialDao.insertMaterial(material)
            return true
        } catch (e: Exception) {
            Log.e("WorkspaceRepository", "Failed to parse study response JSON", e)
            return false
        }
    }

    // --- Analytics ---
    val allSessions: Flow<List<AnalyticsSessionEntity>> = analyticsDao.getAllSessions()

    suspend fun logStudySession(mode: String, minutes: Int) {
        val session = AnalyticsSessionEntity(
            mode = mode,
            durationMinutes = minutes
        )
        analyticsDao.insertSession(session)
    }

    // --- Helper Utilities ---

    private fun cleanJsonResponse(response: String): String {
        var clean = response.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json")
        }
        if (clean.startsWith("```")) {
            clean = clean.removePrefix("```")
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```")
        }
        return clean.trim()
    }

    private fun createFallbackRoadmap(title: String, category: String): String {
        val steps = JSONArray()

        val s1 = JSONObject().apply {
            put("stepNumber", 1)
            put("title", "Foundations of $title")
            put("duration", "Weeks 1-3")
            put("description", "Master the fundamental principles, essential terminology, and basic setups required for $title.")
            put("resources", "Official Documentation, Beginner Tutorials on YouTube")
            put("status", "PENDING")
        }
        val s2 = JSONObject().apply {
            put("stepNumber", 2)
            put("title", "Intermediate Techniques & Practice")
            put("duration", "Weeks 4-8")
            put("description", "Deep dive into core sub-systems, complete standard tasks, and build simple miniature practical exercises.")
            put("resources", "Interactive labs, Community forums, Github templates")
            put("status", "PENDING")
        }
        val s3 = JSONObject().apply {
            put("stepNumber", 3)
            put("title", "Advanced Custom Implementation")
            put("duration", "Weeks 9-14")
            put("description", "Integrate multiple systems together, analyze performance, and construct an extensive personal portfolio project.")
            put("resources", "Advanced textbooks, Open source codebases")
            put("status", "PENDING")
        }
        val s4 = JSONObject().apply {
            put("stepNumber", 4)
            put("title", "Evaluation, Deployment, and Polish")
            put("duration", "Weeks 15-18")
            put("description", "Perform security reviews, optimize latency, write tests, and deploy/share your work for feedback.")
            put("resources", "Code audits checklist, Deployment guidelines")
            put("status", "PENDING")
        }

        steps.put(s1)
        steps.put(s2)
        steps.put(s3)
        steps.put(s4)

        return steps.toString()
    }

    private fun createFallbackStudyMaterial(title: String, contentText: String): String {
        val root = JSONObject()
        root.put("summary", """
            ### Content Overview
            This study session covers core components of **$title**.
            
            ### Key Takeaways
            - **Structured Comprehension**: Breaking down large blocks of text is essential for visual and recall memory.
            - **Focused Learning**: Active testing via Flashcards and MCQs strengthens neural pathways significantly.
            
            *Tip: Set up a dedicated workspace mode in Nexus Hub to study these concepts without notifications.*
        """.trimIndent())

        val flashcards = JSONArray().apply {
            put(JSONObject().apply {
                put("front", "What is the primary benefit of active recall?")
                put("back", "It stimulates memory retention and forces the brain to retrieve information, strengthening neural pathways.")
            })
            put(JSONObject().apply {
                put("front", "How does Nexus Hub enhance digital workspaces?")
                put("back", "By unifying Study, Coding, Notes, and AI planning tools under customized 'Workspace Modes' to minimize tab toggling.")
            })
            put(JSONObject().apply {
                put("front", "What does a Knowledge Graph visualize?")
                put("back", "The logical relationships and connections between notes, skills, projects, and personal milestones.")
            })
        }
        root.put("flashcards", flashcards)

        val mcqs = JSONArray().apply {
            put(JSONObject().apply {
                put("question", "Which method is scientifically proven to yield the highest memory retention rate?")
                put("options", JSONArray().apply {
                    put("Passive reading")
                    put("Active recall & self-testing")
                    put("Highlighting text")
                    put("Listening to ambient audios")
                })
                put("correctIndex", 1)
                put("explanation", "Active testing and recall retrieval are proven to boost retention compared to passive viewing or reviewing.")
            })
            put(JSONObject().apply {
                put("question", "What is the main goal of Nexus Hub's Workspace Modes?")
                put("options", JSONArray().apply {
                    put("Compete directly with Google")
                    put("Reduce cognitive fatigue and context-switching")
                    put("Host heavy backend cloud servers")
                    put("Simulate offline gameplay")
                })
                put("correctIndex", 1)
                put("explanation", "Unifying widgets, notes, and goals under specific modes prevents users from constantly switching between fragmented apps.")
            })
        }
        root.put("mcqs", mcqs)

        return root.toString()
    }
}
