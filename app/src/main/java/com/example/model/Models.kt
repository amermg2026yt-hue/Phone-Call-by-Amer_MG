package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val email: String = "",
    val label: String = "Mobile", // Mobile, Home, Work, Other
    val isFavorite: Boolean = false,
    val avatarColorHex: String = "#3B82F6",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class CallType {
    INCOMING,
    OUTGOING,
    MISSED
}

@Entity(tableName = "call_logs")
data class CallLogItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val contactId: Long? = null,
    val callerName: String,
    val phoneNumber: String,
    val callType: CallType,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0
)

@Entity(tableName = "voicemails")
data class Voicemail(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val callerName: String,
    val phoneNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 18,
    val transcription: String = "",
    val isRead: Boolean = false
)
