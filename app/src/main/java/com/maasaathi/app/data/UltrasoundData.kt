package com.maasaathi.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * One ultrasound (scan) the mother chose to record. Everything is copied
 * by hand from the paper report and stays on this phone. There is no
 * photo attachment and no field for the baby's sex, by design.
 *
 * [scanKind] is a stable key: dating | nt | anomaly | growth | late | other
 * (see content/UltrasoundGuide.kt for labels and the schedule guide).
 * [measurements] is free text exactly as written on the report
 * (for example CRL, BPD or estimated weight), never interpreted by Bloom.
 */
@Entity(tableName = "ultrasound_records")
data class UltrasoundRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val scanKind: String = "other",
    val place: String = "",
    val gestationalWeeks: Int? = null,
    val gestationalDays: Int? = null,
    val measurements: String = "",
    val notes: String = "",
    val nextDateEpochDay: Long? = null,
    val createdEpochMs: Long = 0,
)

@Dao
interface UltrasoundDao {
    @Query("SELECT * FROM ultrasound_records ORDER BY dateEpochDay DESC, id DESC")
    fun records(): Flow<List<UltrasoundRecord>>

    /** Complete-backup export: every record, no LIMIT. */
    @Query("SELECT * FROM ultrasound_records ORDER BY dateEpochDay ASC, id ASC")
    suspend fun exportAll(): List<UltrasoundRecord>

    @Insert suspend fun insert(record: UltrasoundRecord): Long

    @Update suspend fun update(record: UltrasoundRecord)

    @Delete suspend fun delete(record: UltrasoundRecord)

    // Wipe (delete-all-data)
    @Query("DELETE FROM ultrasound_records") suspend fun clearAllRecords()
}
