package com.qrmark.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qrmark.app.QrMarkApp
import com.qrmark.app.data.QrEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QrViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as QrMarkApp).repository

    val entries: StateFlow<List<QrEntry>> = repo.entries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun delete(entry: QrEntry) = viewModelScope.launch { repo.delete(entry) }

    fun applyOrder(orderedIds: List<Long>) = viewModelScope.launch { repo.applyOrder(orderedIds) }

    suspend fun suggestName(): String = repo.suggestName()

    suspend fun nameExists(name: String): Boolean = repo.nameExists(name)

    suspend fun findByData(data: String): QrEntry? = repo.findByData(data)

    suspend fun save(name: String, data: String, format: String): Boolean =
        if (repo.nameExists(name)) {
            false
        } else {
            repo.save(name, data, format)
            true
        }
}
