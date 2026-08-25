package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.CallLogItem
import com.example.model.CallType
import com.example.model.Contact
import com.example.model.Voicemail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Contact::class, CallLogItem::class, Voicemail::class],
    version = 1,
    exportSchema = false
)
abstract class PhoneDatabase : RoomDatabase() {
    abstract fun phoneDao(): PhoneDao

    companion object {
        @Volatile
        private var INSTANCE: PhoneDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): PhoneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PhoneDatabase::class.java,
                    "phone_database"
                )
                    .addCallback(PhoneDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class PhoneDatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.phoneDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: PhoneDao) {
            val now = System.currentTimeMillis()
            val hour = 3600 * 1000L
            val day = 24 * hour

            val seedContacts = listOf(
                Contact(
                    name = "Mom ❤️",
                    phoneNumber = "(555) 234-5678",
                    email = "mom@family.home",
                    label = "Home",
                    isFavorite = true,
                    avatarColorHex = "#E11D48",
                    notes = "Birthday on Oct 14th"
                ),
                Contact(
                    name = "Alexander Wright",
                    phoneNumber = "(555) 987-6543",
                    email = "alex.wright@workspace.io",
                    label = "Work",
                    isFavorite = true,
                    avatarColorHex = "#2563EB",
                    notes = "Project Lead on Android Core"
                ),
                Contact(
                    name = "Dr. Sarah Smith",
                    phoneNumber = "(555) 345-6789",
                    email = "clinic@smithmed.org",
                    label = "Work",
                    isFavorite = false,
                    avatarColorHex = "#059669",
                    notes = "Family doctor - appointment Tuesdays"
                ),
                Contact(
                    name = "David Miller",
                    phoneNumber = "(555) 456-7890",
                    email = "david.m@apex.net",
                    label = "Mobile",
                    isFavorite = true,
                    avatarColorHex = "#7C3AED",
                    notes = "Weekend hiking buddy"
                ),
                Contact(
                    name = "Elena Rostova",
                    phoneNumber = "(555) 567-8901",
                    email = "elena.r@design.studio",
                    label = "Mobile",
                    isFavorite = false,
                    avatarColorHex = "#D97706",
                    notes = "UX Designer"
                ),
                Contact(
                    name = "Emergency Services",
                    phoneNumber = "911",
                    email = "",
                    label = "Emergency",
                    isFavorite = true,
                    avatarColorHex = "#DC2626",
                    notes = "Local emergency dispatch"
                ),
                Contact(
                    name = "Luigi's Pizza & Bistro",
                    phoneNumber = "(555) 888-7766",
                    email = "orders@luigispizza.com",
                    label = "Work",
                    isFavorite = false,
                    avatarColorHex = "#EA580C",
                    notes = "Best wood-fired Margherita"
                ),
                Contact(
                    name = "Tech Support Desk",
                    phoneNumber = "(800) 555-0199",
                    email = "help@cloudservices.com",
                    label = "Work",
                    isFavorite = false,
                    avatarColorHex = "#0891B2",
                    notes = "Toll free 24/7 hotline"
                )
            )
            dao.insertContacts(seedContacts)

            val seedCallLogs = listOf(
                CallLogItem(
                    callerName = "Mom ❤️",
                    phoneNumber = "(555) 234-5678",
                    callType = CallType.INCOMING,
                    timestamp = now - (25 * 60 * 1000L),
                    durationSeconds = 184
                ),
                CallLogItem(
                    callerName = "Alexander Wright",
                    phoneNumber = "(555) 987-6543",
                    callType = CallType.MISSED,
                    timestamp = now - (2 * hour),
                    durationSeconds = 0
                ),
                CallLogItem(
                    callerName = "David Miller",
                    phoneNumber = "(555) 456-7890",
                    callType = CallType.OUTGOING,
                    timestamp = now - (5 * hour),
                    durationSeconds = 67
                ),
                CallLogItem(
                    callerName = "Unknown Caller",
                    phoneNumber = "(555) 123-9900",
                    callType = CallType.MISSED,
                    timestamp = now - day,
                    durationSeconds = 0
                ),
                CallLogItem(
                    callerName = "Dr. Sarah Smith",
                    phoneNumber = "(555) 345-6789",
                    callType = CallType.INCOMING,
                    timestamp = now - (2 * day),
                    durationSeconds = 312
                )
            )
            dao.insertCallLogs(seedCallLogs)

            val seedVoicemails = listOf(
                Voicemail(
                    callerName = "Alexander Wright",
                    phoneNumber = "(555) 987-6543",
                    timestamp = now - (2 * hour),
                    durationSeconds = 24,
                    transcription = "Hey! Just wanted to confirm our design review call tomorrow at 10 AM. Give me a ring when you're free.",
                    isRead = false
                ),
                Voicemail(
                    callerName = "Luigi's Pizza & Bistro",
                    phoneNumber = "(555) 888-7766",
                    timestamp = now - (3 * day),
                    durationSeconds = 15,
                    transcription = "Hello! Your special catering order has been prepared and is ready for pickup anytime before 9 PM.",
                    isRead = true
                )
            )
            dao.insertVoicemails(seedVoicemails)
        }
    }
}
