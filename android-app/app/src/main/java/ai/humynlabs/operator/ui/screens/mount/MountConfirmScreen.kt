package ai.humynlabs.operator.ui.screens.mount

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import ai.humynlabs.operator.ui.theme.HumynBlack
import ai.humynlabs.operator.ui.theme.HumynGrey100
import ai.humynlabs.operator.ui.theme.HumynGrey200
import ai.humynlabs.operator.ui.theme.HumynGrey600
import ai.humynlabs.operator.ui.theme.HumynOrange
import ai.humynlabs.operator.ui.theme.HumynOrangeTint
import ai.humynlabs.operator.ui.theme.HumynWhite

private val MOUNT_REASONS = listOf(
    "initial" to "Initial mount",
    "after_break" to "After break",
    "after_lunch" to "After lunch",
    "after_shift" to "After shift",
    "worker_switch" to "Worker switch",
)

@Composable
fun MountConfirmScreen(vm: MountViewModel, onBack: () -> Unit) {
    val state by vm.ui.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = HumynWhite) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.size(4.dp))
                Text("Mount camera · 4 of 4", style = MaterialTheme.typography.bodyMedium, color = HumynGrey600)
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Confirm mount",
                style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                color = HumynBlack,
            )

            Spacer(Modifier.height(20.dp))

            // ===== Review card =====
            Surface(
                color = HumynGrey100,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    ReviewRow("Camera", state.cameraId.orEmpty())
                    HorizontalDivider(color = HumynGrey200, modifier = Modifier.padding(vertical = 10.dp))
                    ReviewRow(
                        "Worker",
                        state.workerId.orEmpty() + if (state.workerCreated) "  (new)" else "",
                    )
                    HorizontalDivider(color = HumynGrey200, modifier = Modifier.padding(vertical = 10.dp))
                    ReviewRow("Task", state.taskName.orEmpty())
                    HorizontalDivider(color = HumynGrey200, modifier = Modifier.padding(vertical = 10.dp))
                    ReviewRow("Day", "Day ${state.dayNumber}")
                }
            }

            Spacer(Modifier.height(24.dp))

            // ===== Mount reason picker =====
            Text(
                text = "Why are you mounting now?",
                style = MaterialTheme.typography.titleMedium,
                color = HumynBlack,
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MOUNT_REASONS) { (key, label) ->
                    val selected = state.mountReason == key
                    Surface(
                        modifier = Modifier.height(40.dp),
                        color = if (selected) HumynOrange else HumynWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (selected) HumynOrange else HumynGrey200,
                        ),
                        onClick = { vm.onMountReasonChange(key) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) HumynWhite else HumynBlack,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ===== Notes =====
            OutlinedTextField(
                value = state.notes,
                onValueChange = vm::onNotesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") },
                maxLines = 3,
            )

            state.error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = HumynOrange, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.weight(1f))

            // ===== Submit =====
            Button(
                onClick = { vm.submit() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HumynOrange, contentColor = HumynWhite),
                enabled = !state.isLoading,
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
                    Text("Confirm mount", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = HumynGrey600,
            modifier = Modifier.weight(0.35f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = HumynBlack,
            modifier = Modifier.weight(0.65f),
        )
    }
}
