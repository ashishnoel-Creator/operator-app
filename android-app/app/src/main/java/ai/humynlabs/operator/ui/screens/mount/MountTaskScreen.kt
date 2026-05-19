package ai.humynlabs.operator.ui.screens.mount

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import ai.humynlabs.operator.ui.theme.HumynBlack
import ai.humynlabs.operator.ui.theme.HumynGrey200
import ai.humynlabs.operator.ui.theme.HumynGrey600
import ai.humynlabs.operator.ui.theme.HumynOrange
import ai.humynlabs.operator.ui.theme.HumynOrangeTint
import ai.humynlabs.operator.ui.theme.HumynWhite

@Composable
fun MountTaskScreen(vm: MountViewModel, onBack: () -> Unit) {
    val state by vm.ui.collectAsState()

    Surface(modifier = Modifier.fillMaxSize(), color = HumynWhite) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.size(4.dp))
                Text("Mount camera · 3 of 4", style = MaterialTheme.typography.bodyMedium, color = HumynGrey600)
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "What task?",
                style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                color = HumynBlack,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Pick what this worker is doing right now.",
                style = MaterialTheme.typography.bodyLarge,
                color = HumynGrey600,
            )

            Spacer(Modifier.height(20.dp))

            if (state.taskTypes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (state.isLoading) "Loading tasks…" else "No tasks defined for this project",
                        style = MaterialTheme.typography.bodyLarge,
                        color = HumynGrey600,
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.taskTypes) { task ->
                        val selected = state.taskId == task.taskId
                        Surface(
                            modifier = Modifier.fillMaxWidth().height(72.dp),
                            color = if (selected) HumynOrangeTint else HumynWhite,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) HumynOrange else HumynGrey200,
                            ),
                            onClick = { vm.onTaskPicked(task) },
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = task.taskName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = HumynBlack,
                                )
                                task.description?.takeIf { it.isNotBlank() }?.let {
                                    Text(it, style = MaterialTheme.typography.bodyMedium, color = HumynGrey600)
                                }
                            }
                        }
                    }
                }
            }

            state.error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = HumynOrange, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
