package ai.humynlabs.operator.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * Returns a lambda that, when invoked, launches Google's Code Scanner UI.
 * Uses Play Services — no camera permission needed; Google handles the camera
 * lifecycle. On first use it downloads a small scanner module (~5 MB), so the
 * very first scan requires internet.
 */
@Composable
fun rememberQrScanner(
    onResult: (String) -> Unit,
    onError: (Throwable) -> Unit = {},
): () -> Unit {
    val context = LocalContext.current
    val scanner = remember {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_CODE_128)
            .enableAutoZoom()
            .build()
        GmsBarcodeScanning.getClient(context, options)
    }
    return remember(scanner) {
        {
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    barcode.rawValue?.let(onResult)
                }
                .addOnFailureListener(onError)
        }
    }
}
