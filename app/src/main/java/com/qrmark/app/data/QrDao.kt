package com.qrmark.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QrDao {

    @Query("SELECT * FROM qr_entries ORDER BY position ASC")
    fun observeAll(): Flow<List<QrEntry>>

    @Query("SELECT * FROM qr_entries ORDER BY position ASC")
    suspend fun getAll(): List<QrEntry>

    /** Case-insensitive name lookup — used to enforce unique names in the save screen. */
    @Query("SELECT EXISTS(SELECT 1 FROM qr_entries WHERE name = :name COLLATE NOCASE)")
    suspend fun nameExists(name: String): Boolean

    /** Returns the first entry whose payload matches, so we can name it in the duplicate warning. */
    @Query("SELECT * FROM qr_entries WHERE data = :data LIMIT 1")
    suspend fun findByData(data: String): QrEntry?

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM qr_entries")
    suspend fun nextPosition(): Int

    @Insert
    suspend fun insert(entry: QrEntry): Long

    @Update
    suspend fun update(entry: QrEntry)

    @Delete
    suspend fun delete(entry: QrEntry)

    @Query("UPDATE qr_entries SET position = :position WHERE id = :id")
    suspend fun updatePosition(id: Long, position: Int)

    /**
     * Rewrites every row's position to match its index in [orderedIds]. Done in one
     * transaction so a drag-reorder can never leave the list half-renumbered.
     */
    @Transaction
    suspend fun applyOrder(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id -> updatePosition(id, index) }
    }

    /** Closes gaps left by a deletion so positions stay dense (0..n-1). */
    @Transaction
    suspend fun deleteAndCompact(entry: QrEntry) {
        delete(entry)
        getAll().forEachIndexed { index, e ->
            if (e.position != index) updatePosition(e.id, index)
        }
    }
}
