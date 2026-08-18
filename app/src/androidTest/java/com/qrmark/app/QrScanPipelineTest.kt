package com.qrmark.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.qrmark.app.util.QrGenerator
import com.google.android.gms.tasks.Tasks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * Exercises the real decode path: generate a QR with the same ZXing code the app
 * uses, then hand the bitmap to the same ML Kit scanner the camera analyzer uses.
 */
@RunWith(AndroidJUnit4::class)
class QrScanPipelineTest {

    private fun roundTrip(payload: String): String? {
        val bitmap = QrGenerator.generate(payload, 800)
        assertNotNull("QR generation failed for: $payload", bitmap)
        val scanner = BarcodeScanning.getClient()
        val image = InputImage.fromBitmap(bitmap!!, 0)
        val barcodes = Tasks.await(scanner.process(image), 30, TimeUnit.SECONDS)
        scanner.close()
        return barcodes.firstOrNull()?.rawValue
    }

    @Test
    fun decodesUrlPayload() {
        val payload = "https://qrmark.test/scanned-by-camera"
        assertEquals(payload, roundTrip(payload))
    }

    @Test
    fun decodesWifiPayload() {
        val payload = "WIFI:S:HomeNet;T:WPA;P:hunter2;;"
        assertEquals(payload, roundTrip(payload))
    }

    @Test
    fun decodesUnicodeAndLongPayload() {
        val payload = "café ☕ " + "x".repeat(300)
        assertEquals(payload, roundTrip(payload))
    }
}
