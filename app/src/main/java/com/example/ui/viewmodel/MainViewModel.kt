package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.db.ChatDatabase
import com.example.data.db.ChatSessionEntity
import com.example.data.db.ChatMessageEntity
import com.example.data.model.EducationalLibrary
import com.example.data.model.ManipulationTechnique
import com.example.data.model.ScenarioAnalysis
import com.example.data.model.QuizQuestion
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ChatDatabase.getDatabase(application)
    private val repository = ChatRepository(db.chatDao())

    // UI Tab Navigation: "Library", "Chat", "Scenarios", "Quiz"
    private val _activeTab = MutableStateFlow("Library")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Persistent Sessions List
    val sessions: StateFlow<List<ChatSessionEntity>> = repository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Session ID (if null, no session selected)
    private val _activeSessionId = MutableStateFlow<Int?>(null)
    val activeSessionId: StateFlow<Int?> = _activeSessionId.asStateFlow()

    // Observe active messages reactively
    val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { sessionId ->
            if (sessionId != null) {
                repository.getMessagesForSession(sessionId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _activeInput = MutableStateFlow("")
    val activeInput: StateFlow<String> = _activeInput.asStateFlow()

    // Educational Library State
    val techniques: List<ManipulationTechnique> = EducationalLibrary.techniques
    private val _selectedTechnique = MutableStateFlow<ManipulationTechnique?>(null)
    val selectedTechnique: StateFlow<ManipulationTechnique?> = _selectedTechnique.asStateFlow()

    // Scenario Analysis State
    val scenarios: List<ScenarioAnalysis> = EducationalLibrary.scenarios
    private val _selectedScenario = MutableStateFlow<ScenarioAnalysis?>(null)
    val selectedScenario: StateFlow<ScenarioAnalysis?> = _selectedScenario.asStateFlow()

    // Quiz State
    val quizQuestions: List<QuizQuestion> = EducationalLibrary.quizQuestions
    
    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedOptionIndex = MutableStateFlow<Int?>(null)
    val selectedOptionIndex: StateFlow<Int?> = _selectedOptionIndex.asStateFlow()

    private val _quizAnswered = MutableStateFlow(false)
    val quizAnswered: StateFlow<Boolean> = _quizAnswered.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    // Initialize initial chat session on boot if database is completely empty
    init {
        viewModelScope.launch {
            repository.allSessions.collect { list ->
                if (list.isEmpty() && _activeSessionId.value == null) {
                    val initialId = repository.createNewSession("Intro to Manipulation Psychology")
                    _activeSessionId.value = initialId
                    // Seed initial welcome message
                    repository.addMessage(
                        sessionId = initialId,
                        role = "model",
                        content = "Welcome to **Llama 3.1 405B** on Manipulation Psychology.\n\nI am configured for academic research into coercive tactics, defensive strategies, and cognitive safeguards. You can ask me any question about techniques like {{Gaslighting}}, {{Scarcity}}, or {{Fear Appeals}} to learn how they are deployed and how you can protect yourself from them."
                    )
                } else if (_activeSessionId.value == null && list.isNotEmpty()) {
                    _activeSessionId.value = list.first().id
                }
            }
        }
    }

    fun selectTab(tab: String) {
        _activeTab.value = tab
    }

    fun selectTechnique(technique: ManipulationTechnique?) {
        _selectedTechnique.value = technique
    }

    fun selectScenario(scenario: ScenarioAnalysis?) {
        _selectedScenario.value = scenario
    }

    fun updateActiveInput(input: String) {
        _activeInput.value = input
    }

    fun createNewSession(title: String) {
        viewModelScope.launch {
            val id = repository.createNewSession(title)
            _activeSessionId.value = id
            repository.addMessage(
                sessionId = id,
                role = "model",
                content = "*This session is running under Llama 3.1 405B model parameters.*\n\nHow can I assist you with analyzing psychological influence or reinforcing boundaries today?"
            )
        }
    }

    fun deleteSession(sessionId: Int) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                _activeSessionId.value = null
            }
        }
    }

    fun selectSession(sessionId: Int) {
        _activeSessionId.value = sessionId
    }

    fun sendMessage() {
        val input = _activeInput.value.trim()
        val currentSessionId = _activeSessionId.value
        if (input.isEmpty() || currentSessionId == null) return

        _activeInput.value = ""
        _isGenerating.value = true

        viewModelScope.launch {
            // Save User message immediately
            repository.addMessage(currentSessionId, "user", input)

            // Gather context lines for conversational history
            val historyMsgs = activeMessages.value
            val historyPairs = historyMsgs.map { Pair(it.role, it.content) }

            // Generate AI response in background thread
            val aiResponse = GeminiClient.generateContent(input, historyPairs)

            // Save AI message to DB
            repository.addMessage(currentSessionId, "model", aiResponse)
            _isGenerating.value = false
        }
    }

    // Quiz Controllers
    fun submitQuizAnswer(optionIndex: Int) {
        if (_quizAnswered.value) return
        _selectedOptionIndex.value = optionIndex
        _quizAnswered.value = true
        
        val currentQuestion = quizQuestions[_currentQuestionIndex.value]
        if (optionIndex == currentQuestion.correctAnswerIndex) {
            _quizScore.value += 1
        }
    }

    fun nextQuizQuestion() {
        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < quizQuestions.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedOptionIndex.value = null
            _quizAnswered.value = false
        } else {
            _quizFinished.value = true
        }
    }

    fun restartQuiz() {
        _currentQuestionIndex.value = 0
        _selectedOptionIndex.value = null
        _quizAnswered.value = false
        _quizScore.value = 0
        _quizFinished.value = false
    }
}
