package com.voiceguard.data.local.dao

import androidx.room.*
import com.voiceguard.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceGuardDao {

    // Call Sessions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallSession(session: CallSessionEntity)

    @Query("SELECT * FROM call_sessions ORDER BY timestamp DESC")
    fun getAllCallSessions(): Flow<List<CallSessionEntity>>

    @Query("SELECT * FROM call_sessions WHERE overallRisk >= 80")
    fun getHighRiskSessions(): Flow<List<CallSessionEntity>>

    // Incidents
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncident(incident: IncidentEntity)

    @Query("SELECT * FROM incidents ORDER BY timestamp DESC")
    fun getAllIncidents(): Flow<List<IncidentEntity>>

    @Query("SELECT * FROM incidents WHERE incidentId = :id")
    suspend fun getIncidentById(id: String): IncidentEntity?

    // Protected Contacts
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProtectedContact(contact: ProtectedContactEntity)

    @Query("SELECT * FROM protected_contacts ORDER BY name ASC")
    fun getAllProtectedContacts(): Flow<List<ProtectedContactEntity>>

    @Query("SELECT * FROM protected_contacts WHERE phoneNumber = :phone")
    suspend fun getProtectedContactByPhone(phone: String): ProtectedContactEntity?

    @Delete
    suspend fun deleteProtectedContact(contact: ProtectedContactEntity)

    // Callers Intelligence
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCaller(caller: CallerEntity)

    @Query("SELECT * FROM callers WHERE phoneNumber = :phone")
    suspend fun getCaller(phone: String): CallerEntity?

    // Privacy Wipe
    @Query("DELETE FROM call_sessions")
    suspend fun clearAllCallSessions()

    @Query("DELETE FROM incidents")
    suspend fun clearAllIncidents()

    @Query("DELETE FROM voice_analyses")
    suspend fun clearVoiceAnalyses()

    @Query("DELETE FROM risk_events")
    suspend fun clearRiskEvents()
}
