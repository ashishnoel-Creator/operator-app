package ai.humynlabs.operator.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.SdCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import ai.humynlabs.operator.HumynApp
import ai.humynlabs.operator.data.api.UserDto
import ai.humynlabs.operator.ui.theme.HumynBlack
import ai.humynlabs.operator.ui.theme.HumynGrey100
import ai.humynlabs.operator.ui.theme.HumynGrey200
import ai.humynlabs.operator.ui.theme.HumynGrey600
import ai.humynlabs.operator.ui.theme.HumynOrange
import ai.humynlabs.operator.ui.theme.HumynOrangeTint
import ai.humynlabs.operator.ui.theme.HumynWhite
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onMountCamera: () -> Unit = {},
    onTagSdCard: () -> Unit = {},
    onScanQr: () -> Unit = {},
    onEodSummary: () -> Unit = {},
) {
    val app = LocalContext.current.applicationContext as HumynApp
    var user by remember { mutableStateOf<UserDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val pendingCount by app.eventRepository.pendingCountFlow.collectAsState(initial = 0)

    LaunchedEffect(Unit) {
        app.authRepository.me()
            .onSuccess { user = it }
            .onFailure { error = it.message }
    }

    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize(), color = HumynWhite) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            // ===== Header =====
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Hello,",
                        style = MaterialTheme.typography.bodyLarge,
                        color = HumynGrey600,
                    )
                    Text(
                        text = user?.name ?: "—",
                        style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                        color = HumynBlack,
                    )
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            app.authRepository.logout()
                            onLogout()
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Logout")
                }
            }

            Spacer(Modifier.height(16.dp))

            // ===== Active project chip =====
            Surface(
                color = HumynOrangeTint,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Active project",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HumynGrey600,
                    )
                    Text(
                        text = user?.activeProjectId ?: "No project assigned",
                        style = MaterialTheme.typography.titleLarge,
                        color = HumynBlack,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "What do you want to do?",
                style = MaterialTheme.typography.titleMedium,
                color = HumynBlack,
            )

            Spacer(Modifier.height(12.dp))

            // ===== Action grid (2 wide) =====
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile(
                    label = "Mount camera",
                    icon = { Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(28.dp), tint = HumynOrange) },
                    modifier = Modifier.weight(1f),
                    onClick = onMountCamera,
                )
                ActionTile(
                    label = "Tag SD card",
                    icon = { Icon(Icons.Outlined.SdCard, null, modifier = Modifier.size(28.dp), tint = HumynOrange) },
                    modifier = Modifier.weight(1f),
                    onClick = onTagSdCard,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile(
                    label = "Scan QR",
                    icon = { Icon(Icons.Outlined.QrCode2, null, modifier = Modifier.size(28.dp), tint = HumynOrange) },
                    modifier = Modifier.weight(1f),
                    onClick = onScanQr,
                )
                ActionTile(
                    label = "EOD summary",
                    icon = { Icon(Icons.Outlined.Assignment, null, modifier = Modifier.size(28.dp), tint = HumynOrange) },
                    modifier = Modifier.weight(1f),
                    onClick = onEodSummary,
                )
            }

            Spacer(Modifier.height(24.dp))

            error?.let { msg ->
                Surface(
                    color = HumynGrey100,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "API error: $msg",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HumynBlack,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // ===== Footer =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HumynBlack, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                val syncLabel = when {
                    pendingCount == 0 -> "All events synced"
                    pendingCount == 1 -> "1 event pending sync"
                    else -> "$pendingCount events pending sync"
                }
                Text(
                    text = "$syncLabel · ${user?.role ?: "—"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HumynWhite,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ActionTile(
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .height(120.dp),
        color = HumynWhite,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, HumynGrey200),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = HumynBlack,
            )
        }
    }
}
