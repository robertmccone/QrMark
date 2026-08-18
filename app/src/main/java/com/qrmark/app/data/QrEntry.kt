package com.qrmark.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A saved QR code. We persist only the decoded payload — the image is regenerated
 * from [data] on demand, so the database stays small and exports render crisply
 * at any resolution.
 *
 * [position] drives the user's manual ordering on the home list; new entries are
 * appended to the bottom.
 */
@Entity(
    tableName = "qr_entries",
    indices = [Index(value = ["name"], unique = true)],
)
data class QrEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val data: String,
    val format: String,
    val position: Int,
    val createdAt: Long,
)
