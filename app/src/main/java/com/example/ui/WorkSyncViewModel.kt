package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Colleague
import com.example.data.Company
import com.example.data.Message
import com.example.data.WorkSyncRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WorkSyncViewModel(private val repository: WorkSyncRepository) : ViewModel() {

    // Seed mock data immediately on start
    init {
        viewModelScope.launch {
            repository.seedMockDataIfEmpty()
        }
    }

    // State flows
    val companies = repository.allCompanies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allColleagues = repository.allColleagues.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allMessages = repository.allMessages.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Selection states
    private val _selectedCompanyId = MutableStateFlow<Int?>(null)
    val selectedCompanyId: StateFlow<Int?> = _selectedCompanyId.asStateFlow()

    private val _currentColleagueIdFilter = MutableStateFlow<Int?>(null)
    val currentColleagueIdFilter: StateFlow<Int?> = _currentColleagueIdFilter.asStateFlow()

    // Companies & colleagues details
    val currentCompany: StateFlow<Company?> = _selectedCompanyId
        .flatMapLatest { id ->
            if (id == null) flowOf<Company?>(null)
            else flow { emit(repository.getCompanyById(id)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val colleaguesInCurrentCompany: StateFlow<List<Colleague>> = _selectedCompanyId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getColleaguesByCompany(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeMessagesForChat: StateFlow<List<Message>> = _currentColleagueIdFilter
        .flatMapLatest { colleagueId ->
            if (colleagueId == null) flowOf(emptyList())
            else repository.getMessagesForColleague(colleagueId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentChatColleague: StateFlow<Colleague?> = _currentColleagueIdFilter
        .flatMapLatest { colleagueId ->
            if (colleagueId == null) flowOf<Colleague?>(null)
            else flow { emit(repository.getColleagueById(colleagueId)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Set selections
    fun selectCompany(companyId: Int?) {
        _selectedCompanyId.value = companyId
    }

    fun openColleagueChat(colleagueId: Int?) {
        _currentColleagueIdFilter.value = colleagueId
    }

    // Insert actions
    fun addCompany(name: String, description: String, industry: String) {
        viewModelScope.launch {
            repository.insertCompany(
                Company(name = name, description = description, industry = industry)
            )
        }
    }

    fun addColleague(companyId: Int, name: String, role: String, department: String, phone: String, email: String) {
        viewModelScope.launch {
            val initials = if (name.isNotBlank()) {
                val parts = name.trim().split(" ")
                if (parts.size >= 2) {
                    "${parts[0].firstOrNull() ?: ""}${parts[1].firstOrNull() ?: ""}".uppercase()
                } else {
                    "${name.firstOrNull() ?: ""}".uppercase()
                }
            } else "U"

            val colorIndex = (0..5).random()
            repository.insertColleague(
                Colleague(
                    companyId = companyId,
                    name = name,
                    role = role,
                    department = department,
                    phoneNumber = phone,
                    email = email,
                    initials = initials,
                    avatarColorIndex = colorIndex,
                    lastSeenStatus = "Online"
                )
            )
        }
    }

    fun deleteCompany(companyId: Int) {
        viewModelScope.launch {
            repository.deleteCompany(companyId)
            if (_selectedCompanyId.value == companyId) {
                _selectedCompanyId.value = null
            }
        }
    }

    fun deleteColleague(colleagueId: Int) {
        viewModelScope.launch {
            repository.deleteColleague(colleagueId)
            if (_currentColleagueIdFilter.value == colleagueId) {
                _currentColleagueIdFilter.value = null
            }
        }
    }

    fun sendMessage(colleagueId: Int, companyId: Int, content: String, isFromUser: Boolean = true) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.insertMessage(
                Message(
                    colleagueId = colleagueId,
                    companyId = companyId,
                    content = content,
                    timestamp = System.currentTimeMillis(),
                    isFromMe = isFromUser
                )
            )

            // Auto-simulation of colleague replying after a small delay
            if (isFromUser) {
                val colleague = repository.getColleagueById(colleagueId)
                delay(1200) // Realistic typing pause
                val responseContent = generateMockResponse(colleague, content)
                repository.insertMessage(
                    Message(
                        colleagueId = colleagueId,
                        companyId = companyId,
                        content = responseContent,
                        timestamp = System.currentTimeMillis(),
                        isFromMe = false
                    )
                )
            }
        }
    }

    fun clearChat(colleagueId: Int) {
        viewModelScope.launch {
            repository.clearChatHistory(colleagueId)
        }
    }

    private fun generateMockResponse(colleague: Colleague?, userPrompt: String): String {
        if (colleague == null) return "Thanks for the message!"
        val name = colleague.name
        val role = colleague.role
        val dept = colleague.department

        val responseList = listOf(
            "Acknowledged,. This is $name ($role). Let's synchronize on this as soon as we can.",
            "I'm in a $dept field review right now. I will review this in full once I'm back at my terminal.",
            "Thanks for pinging me! Yes, that sounds correct. Worksync is keeping us totally organized.",
            "Can you verify that with the main superintendent? Let me know what they say.",
            "That's perfect. Shall we discuss this on a quick call at your earliest convenience?",
            "Roger that! Sending the details over to the rest of the $dept team.",
            "Will do! I'll update the status report. Talk to you shortly."
        )

        val lowerPrompt = userPrompt.lowercase()
        return if (lowerPrompt.contains("hello") || lowerPrompt.contains("hi") || lowerPrompt.contains("hey")) {
            "Hi there! Nice meeting you on the WorkSync directory. How can I assist you with $dept operations today?"
        } else if (lowerPrompt.contains("status") || lowerPrompt.contains("update")) {
            "Status update received. I'm assessing the progress and will compile the notes for our group review."
        } else {
            responseList.random()
        }
    }
}

// Simple Factory for ViewModel
class WorkSyncViewModelFactory(private val repository: WorkSyncRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkSyncViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkSyncViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
