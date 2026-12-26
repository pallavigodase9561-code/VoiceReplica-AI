package com.voiceguard.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.voiceguard.data.local.dao.VoiceGuardDao
import com.voiceguard.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        CallerEntity::class,
        ProtectedContactEntity::class,
        CallSessionEntity::class,
        VoiceAnalysisEntity::class,
        RiskEventEntity::class,
        IncidentEntity::class,
        ThreatIndicatorEntity::class,
        ModelPredictionEntity::class,
        ConsentRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VoiceGuardDatabase : RoomDatabase() {

    abstract fun voiceGuardDao(): VoiceGuardDao

    companion object {
        @Volatile
        private var INSTANCE: VoiceGuardDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): VoiceGuardDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VoiceGuardDatabase::class.java,
                    "voiceguard_secure.db"
                )
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialDemoData(database.voiceGuardDao())
                }
            }
        }

        suspend fun populateInitialDemoData(dao: VoiceGuardDao) {
            // Protected Family Contacts
            dao.insertProtectedContact(
                ProtectedContactEntity(
                    id = "contact_mom",
                    name = "Mom",
                    relationship = "Mother",
                    phoneNumber = "+91 94220 55667",
                    hasEnrolledVoice = true,
                    enrolledSamplesCount = 3,
                    baselinePitchHz = 210.0f,
                    enrolledEmbeddingJson = "[-0.12, 0.45, 0.88, ...]",
                    lastVerifiedTimestamp = System.currentTimeMillis() - 86400000L * 2
                )
            )
            dao.insertProtectedContact(
                ProtectedContactEntity(
                    id = "contact_father",
                    name = "Father",
                    relationship = "Father",
                    phoneNumber = "+91 94220 01122",
                    hasEnrolledVoice = true,
                    enrolledSamplesCount = 3,
                    baselinePitchHz = 115.0f,
                    enrolledEmbeddingJson = "[0.32, -0.15, 0.64, ...]",
                    lastVerifiedTimestamp = System.currentTimeMillis() - 86400000L * 5
                )
            )

            // Threat Intel Callers
            dao.insertCaller(
                CallerEntity(
                    phoneNumber = "+91 98765 43210",
                    callerName = "Suspected SBI Impersonator",
                    category = "Financial Fraud",
                    reputationScore = 0.92f,
                    reportsCount = 142,
                    historicalIncidents = 18,
                    isVerified = false
                )
            )
            dao.insertCaller(
                CallerEntity(
                    phoneNumber = "+91 91234 56789",
                    callerName = "Cyber Crime / Digital Arrest",
                    category = "Authority Coercion",
                    reputationScore = 0.96f,
                    reportsCount = 230,
                    historicalIncidents = 29,
                    isVerified = false
                )
            )

            // Sample Prior Incident for historical context
            dao.insertIncident(
                IncidentEntity(
                    incidentId = "VG-INC-HIST-01",
                    callSessionId = "session-001",
                    timestamp = System.currentTimeMillis() - 86400000L * 1,
                    callerNumber = "+91 98765 43210",
                    callerName = "Bank Officer Impersonator",
                    riskScore = 89,
                    threatType = "AI Voice Cloning + Bank KYC Scam",
                    language = "hi",
                    transcriptSummary = "Caller claimed SBI debit card blocked and demanded instant OTP.",
                    forensicEvidenceJson = "[\"High-frequency synthesis artifact > 3.2kHz\", \"Rigid F0 pitch (6.2 Hz std)\", \"Urgent OTP demand\"]",
                    recommendedAction = "Do not share OTP. Call 1930."
                )
            )
        }
    }
}
