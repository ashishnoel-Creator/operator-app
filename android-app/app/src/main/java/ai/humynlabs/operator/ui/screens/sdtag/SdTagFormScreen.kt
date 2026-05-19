package ai.humynlabs.operator.ui.screens.sdtag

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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.SdCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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

@Composable
fun SdTagFormScreen(vm: SdTagViewModel, onClose: () -> Unit) {
    val state by vm.ui.collectAsState()

    val scanCamera = rememberQrScanner(onResult = vm::onCameraScanned)
    val scanBox = rememberQrScanner(onResult = vm::onSdBoxScanned)

    Surface(modifier = Modifier.fillMaxSize(), color = HumynWhite) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.size(4.dp))
                Text("Tag SD card · Day ${state.dayNumber}", style = MaterialTheme.typography.bodyMedium, color = HumynGrey600)
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Pair camera with SD box",
                style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                color = HumynBlack,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Scan the camera that just got pulled, then the box you're dropping the card into.",
                style = MaterialTheme.typography.bodyMedium,
                color = HumynGrey600,
            )

            Spacer(Modifier.height(24.dp))

            // ===== Step 1: Camera =====
            ScanRow(
                stepNumber = 1,
                label = "Camera",
                icon = Icons.Outlined.CameraAlt,
                value = state.cameraId,
                onScan = scanCamera,
                enabled = !state.isLoading,
            )

            Spacer(Modifier.height(16.dp))

            // ===== Step 2: SD Box =====
            ScanRow(
                stepNumber = 2,
                label = "SD box",
                icon = Icons.Outlined.SdCard,
                value = state.sdBoxId,
                onScan = scanBox,
                enabled = !state.isLoading && state.cameraId != null,
            )

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = state.notes,
                onValueChange = vm::onNotesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") },
                maxLines = 2,
            )

            state.error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = HumynOrange, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { vm.submit() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HumynOrange, contentColor = HumynWhite),
                enabled = !state.isLoading && state.cameraId != null && state.sdBoxId != null,
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = HumynWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Save tag", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ScanRow(
    stepNumber: Int,
    label: String,
    icon: ImageVector,
    value: String?,
    onScan: () -> Unit,
    enabled: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (value != null) HumynOrangeTint else HumynWhite,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (value != null) HumynOrange else HumynGrey200,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // step badge
            Box(
                modifier = Modifier.size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(color = HumynBlack, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "$stepNumber",
                            color = HumynWhite,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.bodyMedium, color = HumynGrey600)
                Text(
                    text = value ?: "Not scanned yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (value != null) HumynBlack else HumynGrey600,
                )
            }
            Spacer(Modifier.size(8.dp))
            Button(
                onClick = onScan,
                shape = RoundedCornerShape(20.dp),
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HumynOrange,
                    contentColor = HumynWhite,
                ),
            ) {
                Icon(
                    Icons.Outlined.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.size(4.dp))
                Text(if (value == null) "Scan" else "Re-scan", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
