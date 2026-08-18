package com.qrmark.app

import android.app.Application
import com.qrmark.app.data.QrDatabase
import com.qrmark.app.data.QrRepository

class QrMarkApp : Application() {
    val repository: QrRepository by lazy { QrRepository(QrDatabase.get(this).qrDao()) }
}
