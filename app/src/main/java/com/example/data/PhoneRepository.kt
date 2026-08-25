package com.example.data

import com.example.model.CallLogItem
import com.example.model.CallType
import com.example.model.Contact
import com.example.model.Voicemail
import kotlinx.coroutines.flow.Flow

class PhoneRepository(private val dao: PhoneDao) {
    val allContacts: Flow<List<Contact>> = dao.getAllContacts()
    val favoriteContacts: Flow<List<Contact>> = dao.getFavoriteContacts()
    val allCallLogs: Flow<List<CallLogItem>> = dao.getAllCallLogs()
    val allVoicemails: Flow<List<Voicemail>> = dao.getAllVoicemails()
    val unreadVoicemailCount: Flow<Int> = dao.getUnreadVoicemailCount()

    fun searchContacts(query: String): Flow<List<Contact>> = dao.searchContacts(query)
    fun getCallLogsByType(type: CallType): Flow<List<CallLogItem>> = dao.getCallLogsByType(type)

    suspend fun getContactById(id: Long): Contact? = dao.getContactById(id)
    suspend fun getContactByPhone(phone: String): Contact? = dao.getContactByPhone(phone)

    suspend fun insertContact(contact: Contact): Long = dao.insertContact(contact)
    suspend fun updateContact(contact: Contact) = dao.updateContact(contact)
    suspend fun deleteContact(contact: Contact) = dao.deleteContact(contact)
    suspend fun setFavorite(id: Long, isFavorite: Boolean) = dao.setFavorite(id, isFavorite)

    suspend fun logCall(callerName: String, phoneNumber: String, type: CallType, durationSeconds: Int = 0): Long {
        val callLog = CallLogItem(
            callerName = callerName,
            phoneNumber = phoneNumber,
            callType = type,
            timestamp = System.currentTimeMillis(),
            durationSeconds = durationSeconds
        )
        return dao.insertCallLog(callLog)
    }

    suspend fun deleteCallLog(callLog: CallLogItem) = dao.deleteCallLog(callLog)
    suspend fun clearAllCallLogs() = dao.clearAllCallLogs()

    suspend fun insertVoicemail(voicemail: Voicemail) = dao.insertVoicemail(voicemail)
    suspend fun markVoicemailAsRead(id: Long) = dao.markVoicemailAsRead(id)
    suspend fun deleteVoicemail(voicemail: Voicemail) = dao.deleteVoicemail(voicemail)
}
