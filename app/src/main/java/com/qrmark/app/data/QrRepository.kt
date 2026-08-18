package com.qrmark.app.data

import kotlinx.coroutines.flow.Flow

class QrRepository(private val dao: QrDao) {

    val entries: Flow<List<QrEntry>> = dao.observeAll()

    suspend fun nameExists(name: String): Boolean = dao.nameExists(name.trim())

    suspend fun findByData(data: String): QrEntry? = dao.findByData(data)

    suspend fun save(name: String, data: String, format: String): Long =
        dao.insert(
            QrEntry(
                name = name.trim(),
                data = data,
                format = format,
                position = dao.nextPosition(),
                createdAt = System.currentTimeMillis(),
            )
        )

    suspend fun delete(entry: QrEntry) = dao.deleteAndCompact(entry)

    suspend fun applyOrder(orderedIds: List<Long>) = dao.applyOrder(orderedIds)

    /**
     * Suggests "QR Code Name 01", bumping the number until it is free, so the
     * prefilled default in the save screen is always immediately valid.
     */
    suspend fun suggestName(): String {
        var n = 1
        while (true) {
            val candidate = "QR Code Name %02d".format(n)
            if (!dao.nameExists(candidate)) return candidate
            n++
        }
    }
}
