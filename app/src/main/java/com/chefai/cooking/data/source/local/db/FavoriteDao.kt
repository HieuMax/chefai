package com.chefai.cooking.data.source.local.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

enum class SyncState { SYNCED, PENDING_UPLOAD, PENDING_DELETE }

/**
 * One saved recipe of one owner: a Firebase uid or [GUEST_OWNER]. A removed favorite stays as
 * PENDING_DELETE until the cloud copy is gone, so a sync cannot bring it back.
 */
@Entity(tableName = "favorites", primaryKeys = ["ownerId", "recipeId"])
data class FavoriteEntity(
    val ownerId: String,
    val recipeId: String,
    val savedAt: Long,
    val syncState: SyncState,
)

const val GUEST_OWNER = "guest"

@Dao
interface FavoriteDao {

    @Query(
        "SELECT recipes.payload FROM favorites JOIN recipes ON recipes.id = favorites.recipeId " +
            "WHERE ownerId = :ownerId AND syncState != 'PENDING_DELETE' ORDER BY savedAt DESC",
    )
    fun observePayloads(ownerId: String): Flow<List<String>>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM favorites " +
            "WHERE ownerId = :ownerId AND recipeId = :recipeId AND syncState != 'PENDING_DELETE')",
    )
    fun observeIsFavorite(ownerId: String, recipeId: String): Flow<Boolean>

    @Query("SELECT * FROM favorites WHERE ownerId = :ownerId")
    suspend fun getAll(ownerId: String): List<FavoriteEntity>

    @Upsert
    suspend fun upsert(favorite: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(favorite: FavoriteEntity)

    /** [expected] guards against a change made by the user while a sync was running. */
    @Query("DELETE FROM favorites WHERE ownerId = :ownerId AND recipeId = :recipeId AND syncState = :expected")
    suspend fun deleteIf(ownerId: String, recipeId: String, expected: SyncState)

    @Query("UPDATE favorites SET syncState = 'SYNCED' WHERE ownerId = :ownerId AND recipeId = :recipeId AND syncState = 'PENDING_UPLOAD'")
    suspend fun markUploaded(ownerId: String, recipeId: String)

    @Query("UPDATE favorites SET syncState = 'PENDING_DELETE' WHERE ownerId = :ownerId AND recipeId = :recipeId")
    suspend fun markDeleted(ownerId: String, recipeId: String)

    @Query("DELETE FROM favorites WHERE ownerId = :ownerId")
    suspend fun deleteAll(ownerId: String)

    @Transaction
    suspend fun moveOwner(from: String, to: String) {
        getAll(from).filter { it.syncState != SyncState.PENDING_DELETE }.forEach {
            upsert(it.copy(ownerId = to, syncState = SyncState.PENDING_UPLOAD))
        }
        deleteAll(from)
    }
}
