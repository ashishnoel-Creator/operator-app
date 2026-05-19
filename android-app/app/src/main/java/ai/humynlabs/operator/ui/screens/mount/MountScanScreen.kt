package ai.humynlabs.operator.ui.screens.mount

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import ai.humynlabs.operator.ui.components.rememberQrScanner
import ai.humynlabs.operator.ui.theme.HumynBlack
import ai.humynlabs.operator.ui.theme.HumynGrey200
import ai.humynlabs.operator.ui.theme.HumynGrey600
import ai.humynlabs.operator.ui.theme.HumynOrange
import ai.humynlabs.operator.ui.theme.HumynOrangeTint
import ai.humynlabs.operator.ui.theme.HumynWhite

/**
 * Single screen reused for both "Scan camera QR" (step 1) and "Scan worker QR" (step 2).
 * Branches by the [mode] arg.
 */
enum class ScanMode { Camera, Worker }

@Composable
fun MountScanScreen(
    vm: MountViewModel,
    mode: ScanMode,
    onCancel: () -> Unit,
) {
    val state by vm.ui.collectAsState()
    var manualEntry by remember { mutableStateOf("") }

    val (title, subtitle, icon) = when (mode) {
        ScanMode.Camera -> Triple(
            "Scan the camera QR",
            "Point at the QR on the camera body.",
            Icons.Outlined.CameraAlt,
        )
        ScanMode.Worker -> Triple(
            "Identify the worker",
            "Scan the worker's QR card. (V2: fingerprint hardware)",
            Icons.Outlined.Fingerprint,
        )
    }

    val launchScanner = rememberQrScanner(
        onResult = { code ->
            when (mode) {
                ScanMode.Camera -> vm.onCameraScanned(code)
                ScanMode.Worker -> vm.onWorkerScanned(code)
            }
        },
    )

    Surface(modifier = Modifier.fillMaxSize(), color = HumynWhite) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.size(4.dp))
                Text(
                    text = "Mount camera · ${if (mode == ScanMode.Camera) "1 of 4" else "2 of 4"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HumynGrey600,
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                color = HumynBlack,
            )
            Spacer(Modifier.height(8.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyLarge, color = HumynGrey600)

            Spacer(Modifier.height(28.dp))

            // Big circular scan target
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier.size(180.dp),
                    color = HumynOrangeTint,
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = HumynOrange,
                            modifier = Modifier.size(80.dp),
                        )
                    }
                }
            }

            // Already-scanned readout (camera step shows persistent value)
            val captured = when (mode) {
                ScanMode.Camera -> state.cameraId
                ScanMode.Worker -> state.workerId
            }
            if (captured != null) {
                Spacer(Modifier.height(20.dp))
                CapturedRow(label = if (mode == ScanMode.Camera) "Camera" else "Worker", value = captured)
            }

            state.error?.let {
                Spacer(Modifier.height(16.dp))
                Text(it, color = HumynOrange, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.weight(1f))

            // Primary action — scan
            Button(
                onClick = launchScanner,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HumynOrange, contentColor = HumynWhite),
                enabled = !state.isLoading,
            ) {
                Icon(Icons.Outlined.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text(if (captured == null) "Scan QR" else "Re-scan", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(12.dp))

            // Manual fallback
            OutlinedTextField(
                value = manualEntry,
                onValueChange = { manualEntry = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Or enter manually") },
                singleLine = true,
                enabled = !state.isLoading,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = {
                    val v = manualEntry.trim()
                    if (v.isNotBlank()) {
                        when (mode) {
                            ScanMode.Camera -> vm.onCameraScanned(v)
                            ScanMode.Worker -> vm.onWorkerScanned(v)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = manualEntry.isNotBlank() && !state.isLoading,
            ) {
                Text("Use this value")
            }
        }
    }
}

@Composable
private fun CapturedRow(label: String, value: String) {
    Surface(
        color = HumynOrangeTint,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$label:",
                style = MaterialTheme.typography.bodyMedium,
                color = HumynGrey600,
                modifier = Modifier.background(HumynOrangeTint),
            )
            Spacer(Modifier.size(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = HumynBlack,
            )
        }
    }
}
