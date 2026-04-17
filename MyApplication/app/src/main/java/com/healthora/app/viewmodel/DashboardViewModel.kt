package com.healthora.app.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
// import com.healthora.app.data.local.AppDatabase
import com.healthora.app.data.preferences.UserPreferences
// import com.healthora.app.data.sync.SyncManager
import com.healthora.app.repository.DoctorProfile
import com.healthora.app.repository.ConnectedDoctor
import com.healthora.app.repository.DoctorAlert
import com.healthora.app.model.Medicine
import com.healthora.app.model.SymptomLog
import com.healthora.app.model.VitalRecord
import com.healthora.app.model.CommunityPost
import com.healthora.app.model.ChatMessage
import com.healthora.app.model.UserInsight
import com.healthora.app.model.WellnessActivity
import com.healthora.app.model.FoodLog
import com.healthora.app.model.PartnerConnection
// import com.healthora.app.repository.UnifiedRepository
import com.healthora.app.repository.RealtimeDatabaseRepository
import com.healthora.app.repository.DoctorPatientRepository
import com.healthora.app.util.ConnectivityObserver
import java.text.SimpleDateFormat
import java.util.*

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    // private val localDb = AppDatabase.getDatabase(context)
    private val firebaseRepo = RealtimeDatabaseRepository()
    private val doctorPatientRepository = DoctorPatientRepository()
    private val connectivityObserver = ConnectivityObserver(context)
    private val userPreferences = UserPreferences(context)
    // private val syncManager = SyncManager(context, localDb, firebaseRepo)
    
    // val unifiedRepository = UnifiedRepository(context, localDb, firebaseRepo, syncManager, connectivityObserver)
    
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    fun today(): String = dateFormat.format(Date())
    
    private fun getCurrentUserId(): String? = firebaseRepo.getCurrentUserId()
    
    // Connection state
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()
    
    // ── Medicines ── Using StateFlow for real-time updates
    private val _medicines = MutableStateFlow<List<Medicine>>(emptyList())
    val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()
    
    val takenCount get() = _medicines.value.count { it.isTaken }
    val missedCount get() = _medicines.value.count { it.isMissed }
    val pendingCount get() = _medicines.value.count { !it.isTaken && !it.isMissed }
    
    // ── Symptom Logs ──
    private val _symptomLogs = MutableStateFlow<List<SymptomLog>>(emptyList())
    val symptomLogs: StateFlow<List<SymptomLog>> = _symptomLogs.asStateFlow()
    
    var todayMood = mutableStateOf("Neutral")
    var todayPain = mutableStateOf(0)
    var todayStress = mutableStateOf(0)
    var todayEnergy = mutableStateOf(5)
    var todayFeelText = mutableStateOf("")
    
    // ── Vital Records ──
    private val _vitalRecords = MutableStateFlow<List<VitalRecord>>(emptyList())
    val vitalRecords: StateFlow<List<VitalRecord>> = _vitalRecords.asStateFlow()
    
    var inputSugar = mutableStateOf("")
    var inputBpSystolic = mutableStateOf("")
    var inputBpDiastolic = mutableStateOf("")
    var inputHeartRate = mutableStateOf("")
    
    // ── Community Posts ──
    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()
    
    // ── Chat Messages ──
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    
    private val _aiChatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<ChatMessage>> = _aiChatMessages.asStateFlow()
    
    private val _doctorChatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val doctorChatMessages: StateFlow<List<ChatMessage>> = _doctorChatMessages.asStateFlow()
    
    private val _doctorMessagesFlow = MutableStateFlow<List<ChatMessage>>(emptyList())
    val doctorMessagesFlow: StateFlow<List<ChatMessage>> = _doctorMessagesFlow.asStateFlow()
    
    // ── User Insights ──
    private val _userInsights = MutableStateFlow<List<UserInsight>>(emptyList())
    val userInsights: StateFlow<List<UserInsight>> = _userInsights.asStateFlow()
    
    // ── Wellness Activities ──
    private val _wellnessActivities = MutableStateFlow<List<WellnessActivity>>(emptyList())
    val wellnessActivities: StateFlow<List<WellnessActivity>> = _wellnessActivities.asStateFlow()
    
    // ── Food Logs ──
    private val _foodLogs = MutableStateFlow<List<FoodLog>>(emptyList())
    val foodLogs: StateFlow<List<FoodLog>> = _foodLogs.asStateFlow()
    
    // ── Doctor Communication ──
    private val _doctorAlerts = MutableStateFlow<List<DoctorAlert>>(emptyList())
    val doctorAlerts: StateFlow<List<DoctorAlert>> = _doctorAlerts.asStateFlow()
    
    private val _connectedDoctors = MutableStateFlow<List<ConnectedDoctor>>(emptyList())
    val connectedDoctors: StateFlow<List<ConnectedDoctor>> = _connectedDoctors.asStateFlow()
    
    private val _availableDoctors = MutableStateFlow<List<DoctorProfile>>(emptyList())
    val availableDoctors: StateFlow<List<DoctorProfile>> = _availableDoctors.asStateFlow()
    
    // ── Partner Connections ──
    private val _partnerConnections = MutableStateFlow<List<PartnerConnection>>(emptyList())
    val partnerConnections: StateFlow<List<PartnerConnection>> = _partnerConnections.asStateFlow()
    
    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // Error state
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    init {
        // Observe connectivity
        viewModelScope.launch {
            connectivityObserver.isOnline.collect { online ->
                _isOnline.value = online
                if (online) {
                    syncAll()
                }
            }
        }
        
        // Collect local data streams - temporarily disabled due to Room/KSP issues
        // viewModelScope.launch {
        //     unifiedRepository.getMedicines().collect { _medicines.value = it }
        // }
        // viewModelScope.launch {
        //     unifiedRepository.getSymptomLogs().collect { _symptomLogs.value = it }
        // }
        // viewModelScope.launch {
        //     unifiedRepository.getVitalRecords().collect { _vitalRecords.value = it }
        // }
        // viewModelScope.launch {
        //     unifiedRepository.getFoodLogs().collect { _foodLogs.value = it }
        // }
        // viewModelScope.launch {
        //     unifiedRepository.getWellnessActivities().collect { _wellnessActivities.value = it }
        // }
        // viewModelScope.launch {
        //     unifiedRepository.getUserInsights().collect { _userInsights.value = it }
        // }
        
        // Fetch remote data
        fetchRemoteData()
    }
    
    private fun fetchRemoteData() {
        val currentUserId = getCurrentUserId()
        if (currentUserId == null) return
        
        // Fetch doctors even without personal auth (public data)
        viewModelScope.launch {
            doctorPatientRepository.getAllDoctors().collectLatest { doctors ->
                _availableDoctors.value = doctors
            }
        }
        
        // Fetch personal data
        viewModelScope.launch {
            firebaseRepo.getCommunityPosts().collectLatest { posts ->
                _communityPosts.value = posts
            }
        }
        
        viewModelScope.launch {
            firebaseRepo.getChatMessages().collectLatest { messages ->
                _chatMessages.value = messages
                _aiChatMessages.value = messages.filter { it.category == "AI_CHAT" }
                _doctorChatMessages.value = messages.filter { it.category == "DOCTOR_CHAT" }
                _doctorMessagesFlow.value = messages.filter { it.category == "DOCTOR_CHAT" }
            }
        }
        
        viewModelScope.launch {
            doctorPatientRepository.getDoctorAlerts().collectLatest { alerts ->
                _doctorAlerts.value = alerts
            }
        }
        
        viewModelScope.launch {
            doctorPatientRepository.getConnectedDoctors().collectLatest { doctors ->
                _connectedDoctors.value = doctors
            }
        }
        
        viewModelScope.launch {
            firebaseRepo.getPartnerConnections().collectLatest { partners ->
                _partnerConnections.value = partners
            }
        }
    }

    // ── SYNC ──────────────────────────────────────────────────────────
    fun syncAll() {
        viewModelScope.launch {
            _isLoading.value = true
            // unifiedRepository.syncAll() - Room temporarily disabled
            //     .onSuccess { _errorMessage.value = null }
            //     .onFailure { e -> _errorMessage.value = e.message }
            _isLoading.value = false
        }
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
    
    // ── Medicines ──────────────────────────────────────────────────────────
    fun addMedicine(name: String, dose: String, time: String) {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                _isLoading.value = true
                val medicine = Medicine(
                    id = "",
                    name = name,
                    dose = dose,
                    timeLabel = time,
                    timestamp = Date()
                )
                // unifiedRepository.saveMedicine(medicine)
                firebaseRepo.saveMedicine(medicine)
                    .onFailure { e: Throwable -> _errorMessage.value = e.message }
                _isLoading.value = false
            }
        }
    }

    fun markTaken(id: String) {
        viewModelScope.launch {
            // unifiedRepository.markMedicineTaken(id)
            firebaseRepo.markMedicineTaken(id)
                .onFailure { e: Throwable -> _errorMessage.value = e.message }
        }
    }

    fun markMissed(id: String) {
        viewModelScope.launch {
            // unifiedRepository.markMedicineMissed(id)
            firebaseRepo.markMedicineMissed(id)
                .onFailure { e: Throwable -> _errorMessage.value = e.message }
        }
    }

    fun deleteMedicine(id: String) {
        viewModelScope.launch {
            // unifiedRepository.deleteMedicine(id)
            firebaseRepo.deleteMedicine(id)
                .onFailure { e: Throwable -> _errorMessage.value = e.message }
        }
    }

    // ── Symptom Logs ──────────────────────────────────────────────────────
    val latestSymptomLog get() = _symptomLogs.value.firstOrNull()

    fun saveTodayLog() {
        viewModelScope.launch {
            val log = SymptomLog(
                date = today(),
                feelDescription = todayFeelText.value,
                painLevel = todayPain.value,
                stressLevel = todayStress.value,
                mood = todayMood.value,
                energyLevel = todayEnergy.value,
                timestamp = Date()
            )
            // unifiedRepository.saveSymptomLog(log)
            firebaseRepo.saveSymptomLog(log)
                .onFailure { e: Throwable -> _errorMessage.value = e.message }
        }
    }

    // ── Health Records (Vital Records) ────────────────────────────────────
    fun addVitalRecord() {
        viewModelScope.launch {
            val record = VitalRecord(
                date = today(),
                sugarMgDl = inputSugar.value.toIntOrNull() ?: 0,
                bpSystolic = inputBpSystolic.value.toIntOrNull() ?: 0,
                bpDiastolic = inputBpDiastolic.value.toIntOrNull() ?: 0,
                heartRateBpm = inputHeartRate.value.toIntOrNull() ?: 0,
                timestamp = Date()
            )
            // unifiedRepository.saveVitalRecord(record)
            firebaseRepo.saveVitalRecord(record)
                .onSuccess {
                    inputSugar.value = ""
                    inputBpSystolic.value = ""
                    inputBpDiastolic.value = ""
                    inputHeartRate.value = ""
                }
                .onFailure { e: Throwable -> _errorMessage.value = e.message }
        }
    }

    fun deleteVitalRecord(recordId: String) {
        viewModelScope.launch {
            // unifiedRepository.deleteVitalRecord(recordId)
            firebaseRepo.deleteVitalRecord(recordId)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    val latestVital get() = _vitalRecords.value.lastOrNull()

    // ── Community Posts ───────────────────────────────────────────────────
    fun addCommunityPost(text: String, emoji: String) {
        if (text.isNotBlank()) {
            viewModelScope.launch {
                val post = CommunityPost(
                    id = "",
                    text = text,
                    emoji = emoji,
                    timestamp = System.currentTimeMillis()
                )
                firebaseRepo.saveCommunityPost(post)
                    .onFailure { e -> _errorMessage.value = e.message }
            }
        }
    }

    fun likeCommunityPost(postId: String) {
        viewModelScope.launch {
            firebaseRepo.likeCommunityPost(postId)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    // ── Chat Messages ───────────────────────────────────────────────────────
    fun sendChatMessage(text: String, category: String = "AI_CHAT", isUser: Boolean = true, doctorId: String = "") {
        if (text.isNotBlank()) {
            viewModelScope.launch {
                val userId = getCurrentUserId() ?: return@launch
                val message = ChatMessage(
                    id = "",
                    text = text,
                    isUser = isUser,
                    category = category,
                    doctorId = doctorId,
                    patientId = if (category == "DOCTOR_CHAT") userId else "",
                    senderId = userId,
                    receiverId = if (category == "DOCTOR_CHAT") doctorId else "",
                    senderType = "patient",
                    read = false,
                    type = "TEXT"
                )
                firebaseRepo.saveChatMessage(message)
                    .onFailure { e -> _errorMessage.value = e.message }
            }
        }
    }

    fun getDoctorChatMessages(doctorId: String = ""): List<ChatMessage> {
        return if (doctorId.isEmpty()) {
            _doctorChatMessages.value
        } else {
            _doctorChatMessages.value.filter { it.doctorId == doctorId }
        }
    }

    fun getAiChatMessages(): List<ChatMessage> {
        return _aiChatMessages.value
    }

    // ── User Insights ───────────────────────────────────────────────────────
    fun generateInsight(title: String, description: String, emoji: String, type: String, severity: String = "INFO") {
        viewModelScope.launch {
            val insight = UserInsight(
                id = "",
                title = title,
                description = description,
                emoji = emoji,
                type = type,
                severity = severity
            )
            firebaseRepo.saveUserInsight(insight)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    fun markInsightRead(insightId: String) {
        viewModelScope.launch {
            // unifiedRepository.markInsightAsRead(insightId)
            firebaseRepo.markInsightAsRead(insightId)
                .onFailure { e: Throwable -> _errorMessage.value = e.message }
        }
    }

    // ── Wellness Activities ───────────────────────────────────────────────────
    fun completeWellnessActivity(emoji: String, title: String, desc: String, category: String, colorHex: String, durationMinutes: Int = 10) {
        viewModelScope.launch {
            val activity = WellnessActivity(
                id = "",
                emoji = emoji,
                title = title,
                desc = desc,
                category = category,
                colorHex = colorHex,
                durationMinutes = durationMinutes,
                completedAt = System.currentTimeMillis()
            )
            // unifiedRepository.saveWellnessActivity(activity)
            firebaseRepo.saveWellnessActivity(activity)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    // ── Food Logs ─────────────────────────────────────────────────────────────
    fun logFood(foodName: String, category: String, mealType: String, notes: String = "") {
        if (foodName.isNotBlank()) {
            viewModelScope.launch {
                val log = FoodLog(
                    id = "",
                    foodName = foodName,
                    category = category,
                    mealType = mealType,
                    notes = notes,
                    timestamp = System.currentTimeMillis()
                )
                // unifiedRepository.saveFoodLog(log)
                firebaseRepo.saveFoodLog(log)
                    .onFailure { e -> _errorMessage.value = e.message }
            }
        }
    }

    // ── Partner Connections ────────────────────────────────────────────────────
    fun connectPartner(name: String, phone: String, relation: String) {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                val partner = PartnerConnection(
                    id = "",
                    partnerName = name,
                    partnerPhone = phone,
                    partnerRelation = relation,
                    isConnected = true,
                    connectedAt = System.currentTimeMillis()
                )
                firebaseRepo.savePartnerConnection(partner)
                    .onFailure { e -> _errorMessage.value = e.message }
            }
        }
    }

    fun updatePartnerAlertSettings(
        partnerId: String,
        alertMeds: Boolean,
        alertEmergency: Boolean,
        alertSymptoms: Boolean,
        alertVitals: Boolean
    ) {
        viewModelScope.launch {
            val partner = _partnerConnections.value.find { it.id == partnerId } ?: return@launch
            val updated = partner.copy(
                alertMeds = alertMeds,
                alertEmergency = alertEmergency,
                alertSymptoms = alertSymptoms,
                alertVitals = alertVitals
            )
            firebaseRepo.updatePartnerConnection(updated)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    fun deletePartner(partnerId: String) {
        viewModelScope.launch {
            firebaseRepo.deletePartnerConnection(partnerId)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    // ── Daily Health Summary ───────────────────────────────────────────────
    fun saveDailySummary() {
        viewModelScope.launch {
            firebaseRepo.saveDailyHealthSummary(
                date = today(),
                medicineCount = _medicines.value.size,
                symptomsLogged = _symptomLogs.value.count { it.date == today() },
                vitalRecordsCount = _vitalRecords.value.count { it.date == today() }
            ).onFailure { e -> _errorMessage.value = e.message }
        }
    }

    // ── Doctor Communication ─────────────────────────
    fun sendMessageToDoctor(doctorId: String, message: String) {
        viewModelScope.launch {
            doctorPatientRepository.sendMessageToDoctor(doctorId, message)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    fun shareDataWithDoctor(doctorId: String) {
        viewModelScope.launch {
            doctorPatientRepository.sharePatientDataWithDoctor(doctorId)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    fun revokeDataSharing(doctorId: String) {
        viewModelScope.launch {
            doctorPatientRepository.revokePatientDataSharing(doctorId)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }

    fun markDoctorAlertRead(alertId: String) {
        viewModelScope.launch {
            doctorPatientRepository.markAlertAsRead(alertId)
                .onFailure { e -> _errorMessage.value = e.message }
        }
    }
}
