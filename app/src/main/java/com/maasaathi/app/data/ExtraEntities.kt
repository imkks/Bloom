package com.maasaathi.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Lane C minimal entities for journal / kegel / bump-photo data.
 *
 * These tables did not exist in the lane copy (fc9e3ad); they are created
 * here so legacy `.apt` import (Pregnancy migration), complete backup,
 * and CSV export have somewhere faithful to put that data. Coordinator:
 * if another lane adds richer journal/kegel/bump entities, keep these
 * table/column names (or migrate) — backup v4 and .apt mapping already
 * read/write them.
 *
 * Migration 2 -> 3 SQL (mirrored in Database.kt MIGRATION_2_3):
 *   journal_entries: see JournalData.kt (lane B entity, unified at merge)
 *   CREATE TABLE IF NOT EXISTS `kegel_trainings` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `level` INTEGER NOT NULL, `day` INTEGER NOT NULL, `dateEpochDay` INTEGER NOT NULL)
 *   CREATE TABLE IF NOT EXISTS `kegel_statistics` (`dateEpochDay` INTEGER NOT NULL, `seconds` INTEGER NOT NULL, PRIMARY KEY(`dateEpochDay`))
 *   CREATE TABLE IF NOT EXISTS `bump_photos` (`slot` TEXT NOT NULL, `updatedEpochMs` INTEGER NOT NULL, `byteSize` INTEGER NOT NULL, PRIMARY KEY(`slot`))
 *
 * Bump photo bytes live as files `filesDir/bump/<slot>.jpg` (slot =
 * week5..week40 or baby_born, the legacy .apt allowlist); this table is
 * only the index so backup/delete-all can account for them.
 */

@Entity(tableName = "bump_photos")
data class BumpPhoto(
    @PrimaryKey val slot: String,
    val updatedEpochMs: Long = 0,
    val byteSize: Long = 0
)

@Dao
interface BumpDao {
    @Query("SELECT * FROM bump_photos ORDER BY slot ASC")
    fun photos(): Flow<List<BumpPhoto>>

    @Query("SELECT * FROM bump_photos ORDER BY slot ASC")
    suspend fun exportAll(): List<BumpPhoto>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(photo: BumpPhoto)

    @Query("DELETE FROM bump_photos WHERE slot = :slot")
    suspend fun deleteSlot(slot: String)

    @Query("DELETE FROM bump_photos") suspend fun clearAll()
}

/** Legacy bump slot allowlist: week5..week40 plus baby_born (37 slots). */
object BumpSlots {
    val ALL: List<String> = (5..40).map { "week$it" } + "baby_born"
    private val allowed = ALL.toSet()
    fun isAllowed(slot: String): Boolean = slot in allowed
}
