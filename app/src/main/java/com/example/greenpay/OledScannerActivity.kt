package com.example.greenpay

import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.google.zxing.DecodeHintType
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import java.util.*

class OledScannerActivity : CaptureActivity() {

    private lateinit var barcodeView: DecoratedBarcodeView

    override fun initializeContent(): DecoratedBarcodeView {
        setContentView(R.layout.activity_oled_scanner)
        barcodeView = findViewById(R.id.zxing_barcode_scanner)
        return barcodeView
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Camera Settings
        val settings = barcodeView.barcodeView.cameraSettings
        settings.isContinuousFocusEnabled = true
        
        // 2. Optimized Hints
        val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java)
        hints[DecodeHintType.TRY_HARDER] = true 
        hints[DecodeHintType.POSSIBLE_FORMATS] = listOf(BarcodeFormat.QR_CODE)
        
        // 3. SCAN TYPE BOTH (2)
        barcodeView.barcodeView.decoderFactory = DefaultDecoderFactory(
            listOf(BarcodeFormat.QR_CODE), 
            hints, 
            "UTF-8", 
            2 
        )

        // Forcefully hide the status text view by finding it by ID
        try {
            val statusView = findViewById<TextView>(com.google.zxing.client.android.R.id.zxing_status_view)
            statusView?.visibility = View.GONE
        } catch (e: Exception) {
            // Fallback: set text to empty if ID finding fails
            barcodeView.setStatusText("")
        }
    }
}