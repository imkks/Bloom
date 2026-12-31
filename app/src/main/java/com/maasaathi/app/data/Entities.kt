package com.maasaathi.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visit_records")
data class VisitRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val place: String = "",
    val weightKg: Double? = null,
    val bpSystolic: Int? = null,
    val bpDiastolic: Int? = null,
    val haemoglobin: Double? = null,
    val notes: String = "",
    val nextDateEpochDay: Long? = null,
    val babyHeartRateBpm: Int? = null
)

@Entity(tableName = "checklist_state")
data class ChecklistState(
    @PrimaryKey val itemId: String,
    val done: Boolean = false,
    val updatedEpochMs: Long = 0
)

@Entity(tableName = "supplement_logs")
data class SupplementLog(
    @PrimaryKey val dateEpochDay: Long,
    val taken: Boolean,
    val updatedEpochMs: Long = 0
)

@Entity(tableName = "movement_sessions")
data class MovementSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startEpochMs: Long,
    /** Last tap time while in progress; finish time once completed. */
    val endEpochMs: Long? = null,
    val count: Int = 0,
    /** True while the counter is live (persisted per tap, survives process death). */
    val inProgress: Boolean = false
)

@Entity(tableName = "contraction_sessions")
data class ContractionSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startEpochMs: Long,
    val endEpochMs: Long? = null
)

@Entity(tableName = "contraction_events")
data class ContractionEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val startEpochMs: Long,
    val endEpochMs: Long? = null
)

@Entity(tableName = "health_logs")
data class HealthLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val kind: String, // weight | bp | sugar
    val value1: Double,
    val value2: Double? = null,
    val note: String = ""
)

@Entity(tableName = "symptom_logs")
data class SymptomLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val symptom: String = "",
    val mood: String = "",
    val sleep: String = "",
    val note: String = ""
)

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey val role: String, // asha | family | facility | ambulance | driver | donor
    val name: String = "",
    val phone: String = ""
)

@Entity(tableName = "saved_topics")
data class SavedTopic(
    @PrimaryKey val topicId: String,
    val savedEpochMs: Long = 0
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val asked: Boolean = false,
    val createdEpochMs: Long = 0,
    val category: String = "",
    val templateKey: String? = null,
    val answer: String = ""
)

@Entity(tableName = "plan_fields")
data class PlanField(
    @PrimaryKey val key: String,
    val value: String = ""
)
