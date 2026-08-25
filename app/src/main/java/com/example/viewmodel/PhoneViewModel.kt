package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PhoneDatabase
import com.example.data.PhoneRepository
import com.example.model.CallLogItem
import com.example.model.CallType
import com.example.model.Contact
import com.example.model.Voicemail
import com.example.util.Formatters
import com.example.util.ToneAndVibrationUtil
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class PhoneTab(val title: String) {
    FAVORITES("Favorites"),
    RECENTS("Recents"),
    CONTACTS("Contacts"),
    KEYPAD("Keypad"),
    VOICEMAIL("Voicemail")
}

enum class RecentsFilter {
    ALL,
    MISSED
}

enum class CallStatus {
    DIALING,
    CONNECTING,
    ACTIVE,
    ENDED
}

data class ActiveCallState(
    val contactName: String,
    val phoneNumber: String,
    val status: CallStatus = CallStatus.DIALING,
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isOnHold: Boolean = false,
    val isKeypadOpen: Boolean = false,
    val dtmfKeys: String = "",
    val startedAt: Long = System.currentTimeMillis()
)

data class IncomingCallState(
    val callerName: String,
    val phoneNumber: String,
    val avatarColorHex: String = "#10B981"
)

data class ContactDialogState(
    val contact: Contact? = null, // null for create new
    val initialPhone: String = ""
)

class PhoneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PhoneRepository
    private val toneUtil = ToneAndVibrationUtil(application)

    private val _currentTab = MutableStateFlow(PhoneTab.KEYPAD)
    val currentTab: StateFlow<PhoneTab> = _currentTab.asStateFlow()

    private val _dialerInput = MutableStateFlow("")
    val dialerInput: StateFlow<String> = _dialerInput.asStateFlow()

    private val _contactSearchQuery = MutableStateFlow("")
    val contactSearchQuery: StateFlow<String> = _contactSearchQuery.asStateFlow()

    private val _recentsFilter = MutableStateFlow(RecentsFilter.ALL)
    val recentsFilter: StateFlow<RecentsFilter> = _recentsFilter.asStateFlow()

    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    private val _incomingCall = MutableStateFlow<IncomingCallState?>(null)
    val incomingCall: StateFlow<IncomingCallState?> = _incomingCall.asStateFlow()

    private val _selectedContactForDetail = MutableStateFlow<Contact?>(null)
    val selectedContactForDetail: StateFlow<Contact?> = _selectedContactForDetail.asStateFlow()

    private val _contactDialogState = MutableStateFlow<ContactDialogState?>(null)
    val contactDialogState: StateFlow<ContactDialogState?> = _contactDialogState.asStateFlow()

    // Voicemail playback state
    private val _playingVoicemailId = MutableStateFlow<Long?>(null)
    val playingVoicemailId: StateFlow<Long?> = _playingVoicemailId.asStateFlow()

    private val _voicemailProgress = MutableStateFlow(0f)
    val voicemailProgress: StateFlow<Float> = _voicemailProgress.asStateFlow()

    private var callTimerJob: Job? = null
    private var voicemailJob: Job? = null

    init {
        val db = PhoneDatabase.getDatabase(application, viewModelScope)
        repository = PhoneRepository(db.phoneDao())
    }

    // Repository Flows
    val allContacts: StateFlow<List<Contact>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteContacts: StateFlow<List<Contact>> = repository.favoriteContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCallLogs: StateFlow<List<CallLogItem>> = repository.allCallLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVoicemails: StateFlow<List<Voicemail>> = repository.allVoicemails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadVoicemailCount: StateFlow<Int> = repository.unreadVoicemailCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val missedCallsCount: StateFlow<Int> = allCallLogs.map { logs ->
        logs.count { it.callType == CallType.MISSED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // T9 / Number matching suggestions for dialer
    val dialerMatchedContacts: StateFlow<List<Contact>> = combine(allContacts, _dialerInput) { contacts, input ->
        if (input.isEmpty()) {
            emptyList()
        } else {
            contacts.filter { Formatters.matchesT9(it.name, it.phoneNumber, input) }
                .take(4)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered contacts by search query
    val searchedContacts: StateFlow<List<Contact>> = combine(allContacts, _contactSearchQuery) { contacts, query ->
        if (query.isBlank()) {
            contacts
        } else {
            contacts.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.phoneNumber.contains(query, ignoreCase = true) ||
                        it.email.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation
    fun setTab(tab: PhoneTab) {
        _currentTab.value = tab
    }

    fun setRecentsFilter(filter: RecentsFilter) {
        _recentsFilter.value = filter
    }

    fun setContactSearchQuery(query: String) {
        _contactSearchQuery.value = query
    }

    // --- Dialer Actions ---
    fun onDialerDigit(char: Char) {
        toneUtil.playDtmf(char)
        toneUtil.vibrateTap(20)
        _dialerInput.value += char
    }

    fun onDialerLongPress(char: Char) {
        toneUtil.vibrateTap(40)
        when (char) {
            '0' -> _dialerInput.value += '+'
            '1' -> {
                // Speed dial to Voicemail
                startCall(name = "Voicemail Service", number = "123")
            }
            else -> {
                _dialerInput.value += char
            }
        }
    }

    fun onDialerBackspace() {
        toneUtil.vibrateTap(15)
        if (_dialerInput.value.isNotEmpty()) {
            _dialerInput.value = _dialerInput.value.dropLast(1)
        }
    }

    fun onDialerClear() {
        toneUtil.vibrateTap(30)
        _dialerInput.value = ""
    }

    // --- Call Placement ---
    fun startCall(name: String? = null, number: String, launchRealIntent: Boolean = false, context: Context? = null) {
        val cleanNumber = number.ifBlank { _dialerInput.value }
        if (cleanNumber.isBlank()) return

        // Find contact name if not provided
        val matchedName = name ?: allContacts.value.firstOrNull {
            it.phoneNumber.filter { c -> c.isDigit() } == cleanNumber.filter { c -> c.isDigit() }
        }?.name ?: cleanNumber

        toneUtil.vibrateTap(35)

        if (launchRealIntent && context != null) {
            try {
                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${Uri.encode(cleanNumber)}")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(dialIntent)
            } catch (e: Exception) {
                // Fallback to internal active call screen
            }
        }

        // Launch in-app call screen
        _activeCall.value = ActiveCallState(
            contactName = matchedName,
            phoneNumber = cleanNumber,
            status = CallStatus.DIALING
        )

        startActiveCallWorkflow()
    }

    private fun startActiveCallWorkflow() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            // DIALING -> CONNECTING -> ACTIVE
            delay(1200)
            _activeCall.update { it?.copy(status = CallStatus.CONNECTING) }
            delay(1000)
            _activeCall.update { it?.copy(status = CallStatus.ACTIVE) }

            // Active call tick
            while (_activeCall.value?.status == CallStatus.ACTIVE) {
                delay(1000)
                _activeCall.update { current ->
                    current?.copy(durationSeconds = current.durationSeconds + 1)
                }
            }
        }
    }

    fun toggleMute() {
        toneUtil.vibrateTap(20)
        _activeCall.update { it?.copy(isMuted = !(it.isMuted)) }
    }

    fun toggleSpeaker() {
        toneUtil.vibrateTap(20)
        _activeCall.update { it?.copy(isSpeakerOn = !(it.isSpeakerOn)) }
    }

    fun toggleHold() {
        toneUtil.vibrateTap(20)
        _activeCall.update { it?.copy(isOnHold = !(it.isOnHold)) }
    }

    fun toggleInCallKeypad() {
        toneUtil.vibrateTap(20)
        _activeCall.update { it?.copy(isKeypadOpen = !(it.isKeypadOpen)) }
    }

    fun sendInCallDtmf(char: Char) {
        toneUtil.playDtmf(char)
        toneUtil.vibrateTap(20)
        _activeCall.update { it?.copy(dtmfKeys = it.dtmfKeys + char) }
    }

    fun endCall() {
        val call = _activeCall.value ?: return
        toneUtil.vibrateTap(40)
        callTimerJob?.cancel()
        _activeCall.update { it?.copy(status = CallStatus.ENDED) }

        viewModelScope.launch {
            // Log call to Room Database
            repository.logCall(
                callerName = call.contactName,
                phoneNumber = call.phoneNumber,
                type = CallType.OUTGOING,
                durationSeconds = call.durationSeconds
            )
            delay(600)
            _activeCall.value = null
        }
    }

    // --- Incoming Call Simulator ---
    fun simulateIncomingCall(name: String = "Dr. Sarah Smith", number: String = "(555) 345-6789") {
        toneUtil.vibrateRingtone()
        _incomingCall.value = IncomingCallState(
            callerName = name,
            phoneNumber = number
        )
    }

    fun acceptIncomingCall() {
        val incoming = _incomingCall.value ?: return
        toneUtil.vibrateTap(30)
        _incomingCall.value = null

        _activeCall.value = ActiveCallState(
            contactName = incoming.callerName,
            phoneNumber = incoming.phoneNumber,
            status = CallStatus.ACTIVE
        )

        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (_activeCall.value?.status == CallStatus.ACTIVE) {
                delay(1000)
                _activeCall.update { current ->
                    current?.copy(durationSeconds = current.durationSeconds + 1)
                }
            }
        }
    }

    fun declineIncomingCall(sendQuickSms: String? = null) {
        val incoming = _incomingCall.value ?: return
        toneUtil.vibrateTap(30)
        _incomingCall.value = null

        viewModelScope.launch {
            repository.logCall(
                callerName = incoming.callerName,
                phoneNumber = incoming.phoneNumber,
                type = CallType.MISSED,
                durationSeconds = 0
            )
        }
    }

    // --- Contact Operations ---
    fun selectContactForDetail(contact: Contact?) {
        _selectedContactForDetail.value = contact
    }

    fun openAddContactDialog(prefilledPhone: String = "") {
        _contactDialogState.value = ContactDialogState(contact = null, initialPhone = prefilledPhone)
    }

    fun openEditContactDialog(contact: Contact) {
        _contactDialogState.value = ContactDialogState(contact = contact)
    }

    fun dismissContactDialog() {
        _contactDialogState.value = null
    }

    fun saveContact(name: String, phone: String, email: String, label: String, isFavorite: Boolean, notes: String) {
        val currentDialog = _contactDialogState.value ?: return
        val existing = currentDialog.contact

        viewModelScope.launch {
            if (existing != null) {
                val updated = existing.copy(
                    name = name.trim(),
                    phoneNumber = phone.trim(),
                    email = email.trim(),
                    label = label,
                    isFavorite = isFavorite,
                    notes = notes.trim()
                )
                repository.updateContact(updated)
                if (_selectedContactForDetail.value?.id == existing.id) {
                    _selectedContactForDetail.value = updated
                }
            } else {
                val colorHex = com.example.ui.theme.AvatarColors.random().let {
                    String.format("#%06X", (0xFFFFFF and it.value.toInt()))
                }
                val newContact = Contact(
                    name = name.trim(),
                    phoneNumber = phone.trim(),
                    email = email.trim(),
                    label = label,
                    isFavorite = isFavorite,
                    avatarColorHex = colorHex,
                    notes = notes.trim()
                )
                repository.insertContact(newContact)
            }
            _contactDialogState.value = null
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            if (_selectedContactForDetail.value?.id == contact.id) {
                _selectedContactForDetail.value = null
            }
        }
    }

    fun toggleFavorite(contact: Contact) {
        viewModelScope.launch {
            repository.setFavorite(contact.id, !contact.isFavorite)
            if (_selectedContactForDetail.value?.id == contact.id) {
                _selectedContactForDetail.value = contact.copy(isFavorite = !contact.isFavorite)
            }
        }
    }

    // --- Call Log Operations ---
    fun deleteCallLog(callLog: CallLogItem) {
        viewModelScope.launch {
            repository.deleteCallLog(callLog)
        }
    }

    fun clearAllCallLogs() {
        viewModelScope.launch {
            repository.clearAllCallLogs()
        }
    }

    // --- Voicemail Operations ---
    fun togglePlayVoicemail(voicemail: Voicemail) {
        if (_playingVoicemailId.value == voicemail.id) {
            // Stop playing
            voicemailJob?.cancel()
            _playingVoicemailId.value = null
            _voicemailProgress.value = 0f
        } else {
            // Start playing
            voicemailJob?.cancel()
            _playingVoicemailId.value = voicemail.id
            _voicemailProgress.value = 0f

            // Mark as read
            if (!voicemail.isRead) {
                viewModelScope.launch {
                    repository.markVoicemailAsRead(voicemail.id)
                }
            }

            voicemailJob = viewModelScope.launch {
                val totalSteps = (voicemail.durationSeconds * 10).coerceAtLeast(10)
                for (step in 1..totalSteps) {
                    delay(100)
                    _voicemailProgress.value = step.toFloat() / totalSteps
                }
                _playingVoicemailId.value = null
                _voicemailProgress.value = 0f
            }
        }
    }

    fun deleteVoicemail(voicemail: Voicemail) {
        if (_playingVoicemailId.value == voicemail.id) {
            voicemailJob?.cancel()
            _playingVoicemailId.value = null
        }
        viewModelScope.launch {
            repository.deleteVoicemail(voicemail)
        }
    }

    override fun onCleared() {
        super.onCleared()
        toneUtil.release()
        callTimerJob?.cancel()
        voicemailJob?.cancel()
    }
}
