package com.maasaathi.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MaaDao {
    // Visits
    @Query("SELECT * FROM visit_records ORDER BY dateEpochDay DESC")
    fun visits(): Flow<List<VisitRecord>>
    @Insert suspend fun insertVisit(v: VisitRecord): Long
    @Delete suspend fun deleteVisit(v: VisitRecord)

    // Checklist
    @Query("SELECT * FROM checklist_state")
    fun checklist(): Flow<List<ChecklistState>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklist(c: ChecklistState)

    // Supplements
    @Query("SELECT * FROM supplement_logs ORDER BY dateEpochDay DESC LIMIT 60")
    fun supplements(): Flow<List<SupplementLog>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupplement(s: SupplementLog)

    // Movement
    @Query("SELECT * FROM movement_sessions ORDER BY startEpochMs DESC LIMIT 30")
    fun movementSessions(): Flow<List<MovementSession>>
    @Insert suspend fun insertMovement(m: MovementSession): Long
    @Update suspend fun updateMovement(m: MovementSession)

    // Contractions
    @Insert suspend fun insertContractionSession(s: ContractionSession): Long
    @Update suspend fun updateContractionSession(s: ContractionSession)
    @Insert suspend fun insertContractionEvent(e: ContractionEvent): Long
    @Update suspend fun updateContractionEvent(e: ContractionEvent)
    @Query("SELECT * FROM contraction_events WHERE sessionId = :sessionId ORDER BY startEpochMs")
    fun contractionEvents(sessionId: Long): Flow<List<ContractionEvent>>
    @Query("SELECT * FROM contraction_sessions ORDER BY startEpochMs DESC LIMIT 10")
    fun contractionSessions(): Flow<List<ContractionSession>>

    // Health logs
    @Query("SELECT * FROM health_logs ORDER BY dateEpochDay DESC, id DESC LIMIT 100")
    fun healthLogs(): Flow<List<HealthLog>>
    @Insert suspend fun insertHealthLog(h: HealthLog): Long
    @Delete suspend fun deleteHealthLog(h: HealthLog)

    // Symptoms
    @Query("SELECT * FROM symptom_logs ORDER BY dateEpochDay DESC, id DESC LIMIT 60")
    fun symptomLogs(): Flow<List<SymptomLog>>
    @Insert suspend fun insertSymptomLog(s: SymptomLog): Long

    // Contacts
    @Query("SELECT * FROM contacts")
    fun contacts(): Flow<List<Contact>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContact(c: Contact)

    // Saved topics
    @Query("SELECT * FROM saved_topics")
    fun savedTopics(): Flow<List<SavedTopic>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTopic(t: SavedTopic)
    @Query("DELETE FROM saved_topics WHERE topicId = :id")
    suspend fun unsaveTopic(id: String)

    // Questions
    @Query("SELECT * FROM questions ORDER BY asked ASC, createdEpochMs DESC")
    fun questions(): Flow<List<Question>>
    @Insert suspend fun insertQuestion(q: Question): Long
    @Update suspend fun updateQuestion(q: Question)
    @Delete suspend fun deleteQuestion(q: Question)

    // Plan fields
    @Query("SELECT * FROM plan_fields")
    fun planFields(): Flow<List<PlanField>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlanField(p: PlanField)

    // Wipe (delete-all-data)
    @Query("DELETE FROM visit_records") suspend fun clearVisits()
    @Query("DELETE FROM checklist_state") suspend fun clearChecklist()
    @Query("DELETE FROM supplement_logs") suspend fun clearSupplements()
    @Query("DELETE FROM movement_sessions") suspend fun clearMovement()
    @Query("DELETE FROM contraction_sessions") suspend fun clearContractionSessions()
    @Query("DELETE FROM contraction_events") suspend fun clearContractionEvents()
    @Query("DELETE FROM health_logs") suspend fun clearHealth()
    @Query("DELETE FROM symptom_logs") suspend fun clearSymptoms()
    @Query("DELETE FROM contacts") suspend fun clearContacts()
    @Query("DELETE FROM saved_topics") suspend fun clearSaved()
    @Query("DELETE FROM questions") suspend fun clearQuestions()
    @Query("DELETE FROM plan_fields") suspend fun clearPlan()

    suspend fun clearAll() {
        clearVisits(); clearChecklist(); clearSupplements(); clearMovement()
        clearContractionSessions(); clearContractionEvents(); clearHealth()
        clearSymptoms(); clearContacts(); clearSaved(); clearQuestions(); clearPlan()
    }
}

@Database(
    entities = [
        VisitRecord::class, ChecklistState::class, SupplementLog::class,
        MovementSession::class, ContractionSession::class, ContractionEvent::class,
        HealthLog::class, SymptomLog::class, Contact::class, SavedTopic::class,
        Question::class, PlanField::class,
        UserListItem::class, UltrasoundRecord::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MaaDatabase : RoomDatabase() {
    abstract fun dao(): MaaDao
    abstract fun listsDao(): ListsDao
    abstract fun ultrasoundDao(): UltrasoundDao

    companion object {
        /** Phase 1: to-do/shopping lists + ultrasound records. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `user_list_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `kind` TEXT NOT NULL, `templateKey` TEXT, `title` TEXT NOT NULL, `done` INTEGER NOT NULL, `createdEpochMs` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ultrasound_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `scanKind` TEXT NOT NULL, `place` TEXT NOT NULL, `gestationalWeeks` INTEGER, `gestationalDays` INTEGER, `measurements` TEXT NOT NULL, `notes` TEXT NOT NULL, `nextDateEpochDay` INTEGER, `createdEpochMs` INTEGER NOT NULL)"
                )
            }
        }

        @Volatile private var instance: MaaDatabase? = null
        fun get(context: Context): MaaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, MaaDatabase::class.java, "maasaathi.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
