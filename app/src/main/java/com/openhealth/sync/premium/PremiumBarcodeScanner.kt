package com.openhealth.sync.premium

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

internal object PremiumBarcodeScanner {
    private tailrec fun activity(context: Context): Activity? =
        when (context) {
            is Activity -> context
            is ContextWrapper -> {
                if (context.baseContext === context) null
                else activity(context.baseContext)
            }
            else -> null
        }

    fun start(
        context: Context,
        onValue: (String) -> Unit,
        onUnavailable: () -> Unit,
        onCancelled: () -> Unit,
    ) {
        val activity = activity(context)

        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onUnavailable()
            return
        }

        val status = GoogleApiAvailability.getInstance()
            .isGooglePlayServicesAvailable(activity)

        if (status != ConnectionResult.SUCCESS) {
            onUnavailable()
            return
        }

        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_ITF,
            )
            .enableAutoZoom()
            .build()

        try {
            GmsBarcodeScanning.getClient(activity, options)
                .startScan()
                .addOnSuccessListener(activity) { barcode ->
                    val raw = barcode.rawValue.orEmpty().trim()

                    if (PremiumNutritionEngine.validGtin(raw)) {
                        onValue(raw)
                    } else {
                        onUnavailable()
                    }
                }
                .addOnCanceledListener(activity) {
                    onCancelled()
                }
                .addOnFailureListener(activity) {
                    onUnavailable()
                }
        } catch (_: RuntimeException) {
            onUnavailable()
        }
    }
}
