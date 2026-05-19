package ai.humynlabs.operator.ui.screens.eod

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ai.humynlabs.operator.HumynApp
import ai.humynlabs.operator.ui.theme.HumynBlack
import ai.humynlabs.operator.ui.theme.HumynGrey100
import ai.humynlabs.operator.ui.theme.HumynGrey200
import ai.humynlabs.operator.ui.theme.HumynGrey600
import ai.humynlabs.operator.ui.theme.HumynOrange
import ai.humynlabs.operator.ui.theme.HumynOrangeTint
import ai.humynlabs.operator.ui.theme.HumynWhite

@Composable
fun EodScreen(onClose: () -> Unit) {
    val app = LocalContext.current.applicationContext as HumynApp
    val vm: EodViewModel = viewModel(
        factory = viewModelFactory {
            initializer { EodViewModel(app.apiService) }
        },
    )
    val state by vm.ui.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = HumynWhite) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.size(4.dp))
                Text(
                    text = "End of day · Day ${state.dayNumber}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HumynGrey600,
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { vm.refresh() }) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Refresh")
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Today at a glance",
                style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                color = HumynBlack,
            )
            Spacer(Modifier.height(20.dp))

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = HumynOrange)
                }
                return@Column
            }

            state.error?.let {
                Text(it, color = HumynOrange, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
            }

            // ===== Stat grid =====
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(label = "Mounts", value = state.totalMounts.toString(), modifier = Modifier.weight(1f))
                StatTile(label = "Workers", value = state.uniqueWorkers.toString(), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(label = "Cameras used", value = state.uniqueCamerasMounted.toString(), modifier = Modifier.weight(1f))
                StatTile(label = "SD cards tagged", value = state.cardsTagged.toString(), modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(24.dp))

            // ===== Reconciliation =====
            ReconciliationBanner(
                ok = state.reconciliationOk,
                unreconciled = state.unreconciledCameraIds,
            )

            Spacer(Modifier.weight(1f))

            // ===== Submit =====
            Button(
                onClick = { vm.submit() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HumynOrange, contentColor = HumynWhite),
                enabled = state.reconciliationOk && !state.submitted,
            ) {
                Text(
                    text = when {
                        state.submitted -> "Submitted ✓"
                        state.reconciliationOk -> "Submit EOD"
                        else -> "Reconcile cameras first"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            if (state.submitted) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Text("Back to home", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(96.dp),
        color = HumynGrey100,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = HumynGrey600)
            Text(value, style = MaterialTheme.typography.displaySmall, color = HumynBlack)
        }
    }
}

@Composable
private fun ReconciliationBanner(ok: Boolean, unreconciled: List<String>) {
    val bg = if (ok) HumynOrangeTint else HumynGrey100
    val icon = if (ok) Icons.Outlined.CheckCircle else Icons.Outlined.Warning
    val tint = if (ok) HumynOrange else HumynBlack
    Surface(modifier = Modifier.fillMaxWidth(), color = bg, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
                Spacer(Modifier.size(10.dp))
                Text(
                    text = if (ok) "All cameras reconciled" else "Action required",
                    style = MaterialTheme.typography.titleMedium,
                    color = HumynBlack,
                )
            }
            if (!ok && unreconciled.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${unreconciled.size} camera(s) mounted today but no SD-tag event yet:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HumynGrey600,
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(min = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(unreconciled) { id ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("•  $id", style = MaterialTheme.typography.bodyMedium, color = HumynBlack)
                        }
                    }
                }
            }
        }
    }
}

