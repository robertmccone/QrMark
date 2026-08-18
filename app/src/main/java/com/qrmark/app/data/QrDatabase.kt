package com.qrmark.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [QrEntry::class], version = 1, exportSchema = false)
abstract class QrDatabase : RoomDatabase() {

    abstract fun qrDao(): QrDao

    companion object {
        @Volatile private var instance: QrDatabase? = null

        fun get(context: Context): QrDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QrDatabase::class.java,
                    "qrmark.db",
                ).build().also { instance = it }
            }
    }
}
