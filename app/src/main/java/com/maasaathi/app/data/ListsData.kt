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
 * One row of the user's own to-do / shopping list. Stored only on this
 * phone, like every other Bloom table.
 *
 * [kind] is "todo" or "shop" (see LIST_KIND_TODO / LIST_KIND_SHOP in
 * content/ListTemplates.kt). Template items carry the stable template
 * item key in [templateKey] and an empty [title], so their label can be
 * shown in whichever language the user has chosen; custom items have a
 * null [templateKey] and the user's own words in [title].
 *
 * Coordinator integration: register this entity + [ListsDao] in
 * MaaDatabase (v1 -> v2 migration) and expose the DAO as
 * `val listsDao: ListsDao` on AppEnv. Room's expected schema for the
 * migration is:
 *
 * CREATE TABLE IF NOT EXISTS `user_list_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `kind` TEXT NOT NULL, `templateKey` TEXT, `title` TEXT NOT NULL, `done` INTEGER NOT NULL, `createdEpochMs` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL)
 */
@Entity(tableName = "user_list_items")
data class UserListItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String, // todo | shop
    val templateKey: String? = null,
    val title: String = "",
    val done: Boolean = false,
    val createdEpochMs: Long = 0,
    val sortOrder: Int = 0
)

@Dao
interface ListsDao {
    /** Pending items first, then the order they were added in. */
    @Query(
        "SELECT * FROM user_list_items WHERE kind = :kind " +
            "ORDER BY done ASC, sortOrder ASC, createdEpochMs ASC, id ASC"
    )
    fun items(kind: String): Flow<List<UserListItem>>

    /** Complete-backup export: every list item, no LIMIT. */
    @Query("SELECT * FROM user_list_items ORDER BY kind ASC, sortOrder ASC, createdEpochMs ASC, id ASC")
    suspend fun exportAll(): List<UserListItem>

    @Insert suspend fun insert(item: UserListItem): Long

    @Insert suspend fun insertAll(items: List<UserListItem>)

    @Update suspend fun update(item: UserListItem)

    @Delete suspend fun delete(item: UserListItem)

    // Wipe (delete-all-data) — coordinator adds this to clearAll().
    @Query("DELETE FROM user_list_items") suspend fun clearAllItems()
}
