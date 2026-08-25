package com.example.data

import androidx.room.*
import com.example.model.CallLogItem
import com.example.model.CallType
import com.example.model.Contact
import com.example.model.Voicemail
import kotlinx.coroutines.flow.Flow

@Dao
interface PhoneDao {
    // --- Contacts ---
    @Query("SELECT * FROM contacts ORDER BY name COLLATE NOCASE ASC")
    fun getAllContacts(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE isFavorite = 1 ORDER BY name COLLATE NOCASE ASC")
    fun getFavoriteContacts(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE name LIKE '%' || :query || '%' OR phoneNumber LIKE '%' || :query || '%' ORDER BY name COLLATE NOCASE ASC")
    fun searchContacts(query: String): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE id = :id LIMIT 1")
    suspend fun getContactById(id: Long): Contact?

    @Query("SELECT * FROM contacts WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getContactByPhone(phone: String): Contact?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<Contact>)

    @Update
    suspend fun updateContact(contact: Contact)

    @Delete
    suspend fun deleteContact(contact: Contact)

    @Query("UPDATE contacts SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    // --- Call Logs ---
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun getAllCallLogs(): Flow<List<CallLogItem>>

    @Query("SELECT * FROM call_logs WHERE callType = :type ORDER BY timestamp DESC")
    fun getCallLogsByType(type: CallType): Flow<List<CallLogItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLogItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLogs(callLogs: List<CallLogItem>)

    @Delete
    suspend fun deleteCallLog(callLog: CallLogItem)

    @Query("DELETE FROM call_logs")
    suspend fun clearAllCallLogs()

    // --- Voicemails ---
    @Query("SELECT * FROM voicemails ORDER BY timestamp DESC")
    fun getAllVoicemails(): Flow<List<Voicemail>>

    @Query("SELECT COUNT(*) FROM voicemails WHERE isRead = 0")
    fun getUnreadVoicemailCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoicemail(voicemail: Voicemail): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoicemails(voicemails: List<Voicemail>)

    @Query("UPDATE voicemails SET isRead = 1 WHERE id = :id")
    suspend fun markVoicemailAsRead(id: Long)

    @Delete
    suspend fun deleteVoicemail(voicemail: Voicemail)
}
