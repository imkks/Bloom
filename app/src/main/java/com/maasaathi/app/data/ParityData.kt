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
import java.security.MessageDigest

/**
 * Room v4 parity entities:
 *  - [BirthPlanSelection]: structured birth preferences across 14 categories
 *    plus user-added custom wishes (status: prefer | discuss | skip).
 *  - [HospitalBagItem]: multi-bag packing checklist (mum | baby | partner | docs)
 *    with custom additions, optional tag, and packed state.
 *  - [AppLockUtil]: pure on-device PIN hashing for optional privacy lock.
 */

object BirthPlanStatus {
    const val PREFER = "prefer"
    const val DISCUSS = "discuss"
    const val SKIP = "skip"
    val ALL = setOf(PREFER, DISCUSS, SKIP)
}

object HospitalBagKind {
    const val MUM = "mum"
    const val BABY = "baby"
    const val PARTNER = "partner"
    const val DOCS = "docs"
    val ALL = listOf(MUM, BABY, PARTNER, DOCS)
    val SET = ALL.toSet()
}

@Entity(tableName = "birth_plan_selections")
data class BirthPlanSelection(
    @PrimaryKey val itemKey: String,
    val category: String,
    val customText: String = "",
    val status: String = BirthPlanStatus.PREFER,
    val note: String = "",
    val updatedEpochMs: Long = 0
)

@Entity(tableName = "hospital_bag_items")
data class HospitalBagItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bag: String, // mum | baby | partner | docs
    val templateKey: String? = null,
    val label: String,
    val packed: Boolean = false,
    val optional: Boolean = false,
    val sortOrder: Int = 0,
    val createdEpochMs: Long = 0
)

@Dao
interface BirthPlanDao {
    @Query("SELECT * FROM birth_plan_selections ORDER BY category ASC, itemKey ASC")
    fun selections(): Flow<List<BirthPlanSelection>>

    @Query("SELECT * FROM birth_plan_selections ORDER BY category ASC, itemKey ASC")
    suspend fun exportAll(): List<BirthPlanSelection>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(selection: BirthPlanSelection)

    @Query("DELETE FROM birth_plan_selections WHERE itemKey = :key")
    suspend fun deleteKey(key: String)

    @Query("DELETE FROM birth_plan_selections")
    suspend fun clearAll()
}

@Dao
interface HospitalBagDao {
    @Query("SELECT * FROM hospital_bag_items ORDER BY packed ASC, sortOrder ASC, id ASC")
    fun items(): Flow<List<HospitalBagItem>>

    @Query("SELECT * FROM hospital_bag_items WHERE bag = :bag ORDER BY packed ASC, sortOrder ASC, id ASC")
    fun itemsForBag(bag: String): Flow<List<HospitalBagItem>>

    @Query("SELECT * FROM hospital_bag_items ORDER BY bag ASC, sortOrder ASC, id ASC")
    suspend fun exportAll(): List<HospitalBagItem>

    @Insert
    suspend fun insert(item: HospitalBagItem): Long

    @Update
    suspend fun update(item: HospitalBagItem)

    @Delete
    suspend fun delete(item: HospitalBagItem)

    @Query("DELETE FROM hospital_bag_items")
    suspend fun clearAll()
}

/**
 * Pure JVM helper for the optional on-device 4-digit privacy PIN lock.
 * Salted SHA-256 keeps the PIN out of plaintext preferences.
 */
object AppLockUtil {
    private const val SALT = "bloom.offline.pin.v1:"

    fun isValidPin(pin: String): Boolean = pin.length == 4 && pin.all { it.isDigit() }

    fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((SALT + pin).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(pin: String, storedHash: String): Boolean {
        if (storedHash.isBlank() || !isValidPin(pin)) return false
        return MessageDigest.isEqual(
            hashPin(pin).toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }
}
