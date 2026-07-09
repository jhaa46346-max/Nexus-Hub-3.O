package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.GoalEntity
import com.example.data.database.NoteEntity
import com.example.data.database.StudyMaterialEntity
import com.example.data.database.TaskEntity
import com.example.data.network.GeminiClient
import com.example.data.repository.WorkspaceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class WorkspaceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WorkspaceRepository(application)

    // Current active mode: STUDY, CODING, CYBERSECURITY, PLACEMENT, FREELANCING, CREATOR, RESEARCH
    val currentMode: StateFlow<String> = repository.currentMode

    // Goal lists
    val goals: StateFlow<List<GoalEntity>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered by active mode
    private val _notes = MutableStateFlow<List<NoteEntity>>(emptyList())
    val notes: StateFlow<List<NoteEntity>> = _notes.asStateFlow()

    private val _tasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    val tasks: StateFlow<List<TaskEntity>> = _tasks.asStateFlow()

    // Materials & Sessions
    val materials: StateFlow<List<StudyMaterialEntity>> = repository.allMaterials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search query & results
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<SearchResults>(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    // Loading indicators
    private val _isGeneratingRoadmap = MutableStateFlow(false)
    val isGeneratingRoadmap: StateFlow<Boolean> = _isGeneratingRoadmap.asStateFlow()

    private val _isGeneratingStudy = MutableStateFlow(false)
    val isGeneratingStudy: StateFlow<Boolean> = _isGeneratingStudy.asStateFlow()

    // AI Career & Project generation states
    private val _aiProjectOutput = MutableStateFlow("")
    val aiProjectOutput: StateFlow<String> = _aiProjectOutput.asStateFlow()

    private val _aiCareerOutput = MutableStateFlow("")
    val aiCareerOutput: StateFlow<String> = _aiCareerOutput.asStateFlow()

    private val _isGeneratingAiLab = MutableStateFlow(false)
    val isGeneratingAiLab: StateFlow<Boolean> = _isGeneratingAiLab.asStateFlow()

    init {
        // Observe mode and update filtered lists
        viewModelScope.launch {
            combine(currentMode, repository.allNotes, repository.allTasks) { mode, notesList, tasksList ->
                Triple(mode, notesList, tasksList)
            }.collect { (mode, notesList, tasksList) ->
                _notes.value = notesList.filter { it.mode.equals(mode, ignoreCase = true) }
                _tasks.value = tasksList.filter { it.mode.equals(mode, ignoreCase = true) }
            }
        }

        // Trigger search updates
        viewModelScope.launch {
            combine(searchQuery, repository.allNotes, repository.allTasks, repository.allGoals) { query, n, t, g ->
                if (query.isBlank()) {
                    SearchResults()
                } else {
                    SearchResults(
                        matchingNotes = n.filter { it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true) },
                        matchingTasks = t.filter { it.text.contains(query, ignoreCase = true) },
                        matchingGoals = g.filter { it.title.contains(query, ignoreCase = true) }
                    )
                }
            }.collect { results ->
                _searchResults.value = results
            }
        }

        // Prepopulate with a few initial items if database is completely empty
        viewModelScope.launch {
            repository.allGoals.first().let { currentGoals ->
                if (currentGoals.isEmpty()) {
                    prepopulateDatabase()
                }
            }
        }
    }

    fun changeMode(mode: String) {
        repository.setWorkspaceMode(mode)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Goal Actions ---
    fun createGoalRoadmap(title: String, category: String) {
        viewModelScope.launch {
            _isGeneratingRoadmap.value = true
            try {
                repository.generateGoalRoadmap(title, category)
            } finally {
                _isGeneratingRoadmap.value = false
            }
        }
    }

    fun deleteGoal(id: Int) {
        viewModelScope.launch {
            repository.deleteGoalById(id)
        }
    }

    fun toggleRoadmapStep(goal: GoalEntity, stepNumber: Int) {
        viewModelScope.launch {
            try {
                val stepsArray = JSONArray(goal.roadmapJson)
                var completedCount = 0
                for (i in 0 until stepsArray.length()) {
                    val stepObj = stepsArray.getJSONObject(i)
                    if (stepObj.optInt("stepNumber") == stepNumber) {
                        val currentStatus = stepObj.optString("status")
                        val newStatus = if (currentStatus == "COMPLETED") "PENDING" else "COMPLETED"
                        stepObj.put("status", newStatus)
                    }
                    if (stepObj.optString("status") == "COMPLETED") {
                        completedCount++
                    }
                }
                val newProgress = completedCount.toFloat() / stepsArray.length().toFloat()
                val updatedGoal = goal.copy(
                    progress = newProgress,
                    roadmapJson = stepsArray.toString()
                )
                repository.updateGoal(updatedGoal)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- Note Actions ---
    fun addNote(title: String, content: String, tags: String = "") {
        viewModelScope.launch {
            val note = NoteEntity(
                title = title,
                content = content,
                mode = currentMode.value,
                tags = tags
            )
            repository.insertNote(note)
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch {
            repository.deleteNoteById(id)
        }
    }

    // --- Task Actions ---
    fun addTask(text: String) {
        viewModelScope.launch {
            val task = TaskEntity(
                text = text,
                mode = currentMode.value,
                isCompleted = false
            )
            repository.insertTask(task)
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            repository.deleteTaskById(id)
        }
    }

    // --- Study Material Actions ---
    fun generateStudySummaryAndCards(title: String, contentText: String) {
        viewModelScope.launch {
            _isGeneratingStudy.value = true
            try {
                repository.generateStudyMaterial(title, contentText)
            } finally {
                _isGeneratingStudy.value = false
            }
        }
    }

    fun deleteStudyMaterial(id: Int) {
        viewModelScope.launch {
            repository.deleteMaterialById(id)
        }
    }

    // --- Analytics Logger ---
    fun logSession(minutes: Int) {
        viewModelScope.launch {
            repository.logStudySession(currentMode.value, minutes)
        }
    }

    // --- AI Lab (Career Coach & Project Generator) ---
    fun generateProjectLayout(description: String) {
        viewModelScope.launch {
            _isGeneratingAiLab.value = true
            _aiProjectOutput.value = "Analyzing project scope and structuring blueprint..."
            val prompt = """
                Generate a complete, production-ready software architecture and folder blueprint for this project: "$description".
                Include these sections in markdown:
                1. ## Project Overview (Scope & Key Tech stack recommendation)
                2. ## Folder Layout Structure (A visual directory tree layout)
                3. ## Modular Development Roadmap (Phases 1-4 with exact deliverables)
                4. ## Git Workflow Guidelines (Branch naming, commits structure)
            """.trimIndent()
            try {
                val result = GeminiClient.generateContent(
                    prompt = prompt,
                    systemInstruction = "You are a world-class CTO and Principal Software Architect. Give highly realistic, professional developer advice."
                )
                _aiProjectOutput.value = result ?: createFallbackProjectLayout(description)
            } catch (e: Exception) {
                _aiProjectOutput.value = "Error generating blueprint: ${e.message}\n\n${createFallbackProjectLayout(description)}"
            } finally {
                _isGeneratingAiLab.value = false
            }
        }
    }

    fun generateCareerReview(profileText: String) {
        viewModelScope.launch {
            _isGeneratingAiLab.value = true
            _aiCareerOutput.value = "Reviewing professional profile and mapping skill pathways..."
            val prompt = """
                Analyze this career profile or resume data: "$profileText".
                Provide structured professional advice in markdown containing:
                1. ## Core Strengths (Identify outstanding skill pillars)
                2. ## Skill Gap Analysis (High priority skills they should acquire next)
                3. ## Recommended Portfolio Projects (3 unique, non-trivial projects with details)
                4. ## Curated Interview Prep Questions (5 targeted technical questions with hints)
            """.trimIndent()
            try {
                val result = GeminiClient.generateContent(
                    prompt = prompt,
                    systemInstruction = "You are an elite Tech Career Coach and Lead Technical Recruiter at Google. Give actionable, encouraging guidance."
                )
                _aiCareerOutput.value = result ?: createFallbackCareerReview(profileText)
            } catch (e: Exception) {
                _aiCareerOutput.value = "Error generating review: ${e.message}\n\n${createFallbackCareerReview(profileText)}"
            } finally {
                _isGeneratingAiLab.value = false
            }
        }
    }

    // --- Prepopulators ---
    private suspend fun prepopulateDatabase() {
        // Log some analytics history for line charts
        repository.logStudySession("STUDY", 45)
        repository.logStudySession("CODING", 120)
        repository.logStudySession("CYBERSECURITY", 30)
        repository.logStudySession("STUDY", 60)
        repository.logStudySession("CODING", 90)

        // Prepopulate standard tasks
        repository.insertTask(TaskEntity(text = "Complete Jetpack Compose layout", mode = "CODING", isCompleted = true))
        repository.insertTask(TaskEntity(text = "Review security threat vectors", mode = "CYBERSECURITY", isCompleted = false))
        repository.insertTask(TaskEntity(text = "Revise Operating Systems Chapter 2", mode = "STUDY", isCompleted = false))
        repository.insertTask(TaskEntity(text = "Draft freelancing contract terms", mode = "FREELANCING", isCompleted = false))

        // Prepopulate a note
        repository.insertNote(NoteEntity(title = "Kotlin Coroutines Tips", content = "Always use Dispatchers.IO for background network and database calls, Dispatchers.Default for heavy parsing, and Dispatchers.Main for updating states.", mode = "CODING"))
        repository.insertNote(NoteEntity(title = "Active Recall Research", content = "Active recall combined with spaced repetition increases retention by over 150%. Try generating flashcards automatically on the Study screen.", mode = "STUDY"))

        // Prepopulate a Goal
        repository.generateGoalRoadmap("Become a Full Stack Developer", "CODING")
    }

    private fun createFallbackProjectLayout(description: String): String {
        return """
            ## Project Overview: $description
            *   **Recommended Stack**: Kotlin, Jetpack Compose, Room DB, Retrofit, OkHttp, Ktor.
            *   **Core Architecture**: Clean Architecture with MVVM for modular scalability, responsiveness, and solid local persistence.

            ## Folder Layout Structure
            ```text
            app/
            ├── src/main/java/com/nexushub/
            │   ├── data/
            │   │   ├── database/        # Local SQLite Storage with Room
            │   │   ├── network/         # API Endpoint Definitions & OkHttp setup
            │   │   └── repository/      # Unified data source coordinators
            │   ├── domain/
            │   │   ├── usecase/         # Decoupled business logic entities
            │   │   └── model/           # Clean state representation classes
            │   └── ui/
            │       ├── theme/           # Color tokens & custom display Typography
            │       ├── components/      # Glassmorphic components & animated widgets
            │       └── screens/         # High-fidelity layout panels
            ```

            ## Modular Development Roadmap
            *   **Phase 1: Foundation (Weeks 1-2)**: Initialize database structures, configure dependencies, and setup core network hooks.
            *   **Phase 2: Core Views (Weeks 3-4)**: Code state managers, implement layouts, and bind local database channels.
            *   **Phase 3: AI Co-Pilot (Weeks 5-6)**: Integrate model endpoints, parse structured returns, and add beautiful Canvas diagrams.
            *   **Phase 4: Auditing & Polish (Weeks 7-8)**: Verify safety layers, test critical paths, and bundle local resources.

            ## Git Workflow Guidelines
            *   **Branching Strategy**: Use standard trunk-based branching: `feature/` for elements, `bugfix/` for repairs, and `release/` for tags.
            *   **Commits Standard**: Adhere to structured commits: `feat: add goal checklists`, `fix: repair database schema mismatch`.
        """.trimIndent()
    }

    private fun createFallbackCareerReview(profileText: String): String {
        return """
            ## Core Strengths: Technical Profile Review
            *   **Modern Developer Mindset**: Demonstrated interest in Jetpack Compose, Kotlin programming, and interactive client applications.
            *   **Unification Capability**: Good focus on connecting multiple disjoint services into simplified workspaces to optimize productivity.

            ## Skill Gap Analysis
            1.  **State Architecture**: Study Flow operators (conflate, shareIn, stateIn) to build complex reactive systems.
            2.  **Visual Graphics**: Master Custom drawing canvas (`Modifier.drawBehind`) and multi-threading execution boundaries.
            3.  **Local Encryption**: Acquire familiarity with SQLCipher and Android EncryptedSharedPreferences for safety.

            ## Recommended Portfolio Projects
            1.  **Distributed Offline Sync Core**: A framework that manages local-first SQLite nodes syncing peer-to-peer securely.
            2.  **Dynamic Canvas Orchestrator**: A visual drawing suite that allows modeling complex state machines with spring animations.
            3.  **Encrypted Vault Workspace**: A private folder system that utilizes biometric security and AES-GCM-256 local decryption.

            ## Curated Technical Prep Questions
            1.  **Question**: Explain the operational differences between `StateFlow` and `SharedFlow`.
                *   *Hint*: StateFlow stores a stateful value that can be read synchronously and emits hot updates, whereas SharedFlow emits a stream of event pulses.
            2.  **Question**: What is the purpose of `rememberSaveable` in Compose?
                *   *Hint*: It retains state across activity recreation (like orientation switches) by writing to the Bundle.
        """.trimIndent()
    }
}

data class SearchResults(
    val matchingNotes: List<NoteEntity> = emptyList(),
    val matchingTasks: List<TaskEntity> = emptyList(),
    val matchingGoals: List<GoalEntity> = emptyList()
)
