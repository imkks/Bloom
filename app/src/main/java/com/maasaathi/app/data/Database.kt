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
    @Query("SELECT * FROM movement_sessions ORDER BY startEpochMs DESC LIMIT 200")
    fun movementSessions(): Flow<List<MovementSession>>
    @Insert suspend fun insertMovement(m: MovementSession): Long
    @Update suspend fun updateMovement(m: MovementSession)
    @Delete suspend fun deleteMovement(m: MovementSession)
    /** Live counter rows, for per-tap persistence + orphan recovery. */
    @Query("SELECT * FROM movement_sessions WHERE inProgress = 1 ORDER BY startEpochMs DESC")
    suspend fun openMovementSessions(): List<MovementSession>

    // Contractions
    @Insert suspend fun insertContractionSession(s: ContractionSession): Long
    @Update suspend fun updateContractionSession(s: ContractionSession)
    @Delete suspend fun deleteContractionSession(s: ContractionSession)
    @Insert suspend fun insertContractionEvent(e: ContractionEvent): Long
    @Update suspend fun updateContractionEvent(e: ContractionEvent)
    @Delete suspend fun deleteContractionEvent(e: ContractionEvent)
    @Query("SELECT * FROM contraction_events WHERE sessionId = :sessionId ORDER BY startEpochMs")
    fun contractionEvents(sessionId: Long): Flow<List<ContractionEvent>>
    @Query("SELECT * FROM contraction_events ORDER BY startEpochMs")
    fun allContractionEvents(): Flow<List<ContractionEvent>>
    @Query("DELETE FROM contraction_events WHERE sessionId = :sessionId")
    suspend fun deleteContractionEventsForSession(sessionId: Long)
    @Query("SELECT * FROM contraction_sessions ORDER BY startEpochMs DESC LIMIT 50")
    fun contractionSessions(): Flow<List<ContractionSession>>
    /** Open sessions (endEpochMs IS NULL), for stale cleanup + recovery. */
    @Query("SELECT * FROM contraction_sessions WHERE endEpochMs IS NULL ORDER BY startEpochMs DESC")
    suspend fun openContractionSessions(): List<ContractionSession>
    @Query("SELECT * FROM contraction_events WHERE sessionId = :sessionId ORDER BY startEpochMs")
    suspend fun contractionEventsOnce(sessionId: Long): List<ContractionEvent>

    // Health logs
    @Query("SELECT * FROM health_logs ORDER BY dateEpochDay DESC, id DESC LIMIT 100")
    fun healthLogs(): Flow<List<HealthLog>>
    @Insert suspend fun insertHealthLog(h: HealthLog): Long
    @Delete suspend fun deleteHealthLog(h: HealthLog)
    /** Weight records only (kind = 'weight', value1 = kg), newest first. */
    @Query("SELECT * FROM health_logs WHERE kind = 'weight' ORDER BY dateEpochDay DESC, id DESC LIMIT 300")
    fun weightLogs(): Flow<List<HealthLog>>
    /** One weight record per date: clear that date before inserting. */
    @Query("DELETE FROM health_logs WHERE kind = 'weight' AND dateEpochDay = :dateEpochDay")
    suspend fun deleteWeightOnDate(dateEpochDay: Long)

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

    // Complete-backup export queries: NO LIMIT (the UI flows above cap
    // at 30/10/100/60 rows and must never be used for export).
    @Query("SELECT * FROM visit_records ORDER BY dateEpochDay ASC, id ASC")
    suspend fun exportVisits(): List<VisitRecord>
    @Query("SELECT * FROM checklist_state ORDER BY itemId ASC")
    suspend fun exportChecklist(): List<ChecklistState>
    @Query("SELECT * FROM supplement_logs ORDER BY dateEpochDay ASC")
    suspend fun exportSupplements(): List<SupplementLog>
    @Query("SELECT * FROM movement_sessions ORDER BY startEpochMs ASC, id ASC")
    suspend fun exportMovement(): List<MovementSession>
    @Query("SELECT * FROM contraction_sessions ORDER BY startEpochMs ASC, id ASC")
    suspend fun exportContractionSessions(): List<ContractionSession>
    @Query("SELECT * FROM contraction_events ORDER BY startEpochMs ASC, id ASC")
    suspend fun exportContractionEvents(): List<ContractionEvent>
    @Query("SELECT * FROM health_logs ORDER BY dateEpochDay ASC, id ASC")
    suspend fun exportHealth(): List<HealthLog>
    @Query("SELECT * FROM symptom_logs ORDER BY dateEpochDay ASC, id ASC")
    suspend fun exportSymptoms(): List<SymptomLog>
    @Query("SELECT * FROM contacts ORDER BY role ASC")
    suspend fun exportContacts(): List<Contact>
    @Query("SELECT * FROM saved_topics ORDER BY topicId ASC")
    suspend fun exportSavedTopics(): List<SavedTopic>
    @Query("SELECT * FROM questions ORDER BY createdEpochMs ASC, id ASC")
    suspend fun exportQuestions(): List<Question>
    @Query("SELECT * FROM plan_fields ORDER BY key ASC")
    suspend fun exportPlanFields(): List<PlanField>

    // Import helpers (natural-key lookups for idempotent merge).
    @Query("SELECT * FROM contraction_sessions WHERE startEpochMs = :start LIMIT 1")
    suspend fun contractionSessionAt(start: Long): ContractionSession?
    @Query("SELECT * FROM movement_sessions WHERE startEpochMs = :start LIMIT 1")
    suspend fun movementAt(start: Long): MovementSession?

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
    @Query("DELETE FROM journal_entries") suspend fun clearJournal()
    @Query("DELETE FROM kegel_trainings") suspend fun clearKegelTrainings()
    @Query("DELETE FROM kegel_statistics") suspend fun clearKegelStatistics()
    @Query("DELETE FROM bump_photos") suspend fun clearBumpPhotos()
    @Query("DELETE FROM birth_plan_selections") suspend fun clearBirthPlanSelections()
    @Query("DELETE FROM hospital_bag_items") suspend fun clearHospitalBagItems()

    suspend fun clearAll() {
        clearVisits(); clearChecklist(); clearSupplements(); clearMovement()
        clearContractionSessions(); clearContractionEvents(); clearHealth()
        clearSymptoms(); clearContacts(); clearSaved(); clearQuestions(); clearPlan()
        clearJournal(); clearKegelTrainings(); clearKegelStatistics(); clearBumpPhotos()
        clearBirthPlanSelections(); clearHospitalBagItems()
    }
}

@Database(
    entities = [
        VisitRecord::class, ChecklistState::class, SupplementLog::class,
        MovementSession::class, ContractionSession::class, ContractionEvent::class,
        HealthLog::class, SymptomLog::class, Contact::class, SavedTopic::class,
        Question::class, PlanField::class,
        UserListItem::class, UltrasoundRecord::class,
        JournalEntry::class, KegelTraining::class,
        KegelStatistics::class, BumpPhoto::class, UserAppointment::class,
        BirthPlanSelection::class, HospitalBagItem::class
    ],
    version = 4,
    exportSchema = false
)
abstract class MaaDatabase : RoomDatabase() {
    abstract fun dao(): MaaDao
    abstract fun listsDao(): ListsDao
    abstract fun ultrasoundDao(): UltrasoundDao
    abstract fun journalDao(): JournalDao
    abstract fun kegelDao(): KegelDao
    abstract fun bumpDao(): BumpDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun birthPlanDao(): BirthPlanDao
    abstract fun hospitalBagDao(): HospitalBagDao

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

        /** v3: journal, appointments, kegel, bump-photo index. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `journal_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `timeMinutes` INTEGER, `name` TEXT NOT NULL, `details` TEXT NOT NULL, `type` TEXT NOT NULL, `subtype` TEXT NOT NULL, `createdEpochMs` INTEGER NOT NULL, `updatedEpochMs` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `user_appointments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `timeMinutes` INTEGER, `place` TEXT NOT NULL, `notes` TEXT NOT NULL, `reminderMinutesBefore` INTEGER, `done` INTEGER NOT NULL, `createdEpochMs` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `kegel_trainings` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `level` INTEGER NOT NULL, `day` INTEGER NOT NULL, `dateEpochDay` INTEGER NOT NULL, `completedEpochMs` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `kegel_statistics` (`dateEpochDay` INTEGER NOT NULL, `seconds` INTEGER NOT NULL, PRIMARY KEY(`dateEpochDay`))"
                )
                db.execSQL(
                    "ALTER TABLE `movement_sessions` ADD COLUMN `inProgress` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bump_photos` (`slot` TEXT NOT NULL, `updatedEpochMs` INTEGER NOT NULL, `byteSize` INTEGER NOT NULL, PRIMARY KEY(`slot`))"
                )
            }
        }

        /** v4: structured birth plan, multi-bag hospital packing, question categories/answers, visit fetal heart rate. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `birth_plan_selections` (`itemKey` TEXT NOT NULL, `category` TEXT NOT NULL, `customText` TEXT NOT NULL, `status` TEXT NOT NULL, `note` TEXT NOT NULL, `updatedEpochMs` INTEGER NOT NULL, PRIMARY KEY(`itemKey`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `hospital_bag_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `bag` TEXT NOT NULL, `templateKey` TEXT, `label` TEXT NOT NULL, `packed` INTEGER NOT NULL, `optional` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, `createdEpochMs` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "ALTER TABLE `visit_records` ADD COLUMN `babyHeartRateBpm` INTEGER"
                )
                db.execSQL(
                    "ALTER TABLE `questions` ADD COLUMN `category` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE `questions` ADD COLUMN `templateKey` TEXT"
                )
                db.execSQL(
                    "ALTER TABLE `questions` ADD COLUMN `answer` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        @Volatile private var instance: MaaDatabase? = null
        fun get(context: Context): MaaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, MaaDatabase::class.java, "maasaathi.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
            }
    }
}
