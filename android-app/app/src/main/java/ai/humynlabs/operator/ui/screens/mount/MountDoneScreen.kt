package ai.humynlabs.operator.ui.screens.mount

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ai.humynlabs.operator.ui.theme.HumynBlack
import ai.humynlabs.operator.ui.theme.HumynGrey600
import ai.humynlabs.operator.ui.theme.HumynOrange
import ai.humynlabs.operator.ui.theme.HumynOrangeTint
import ai.humynlabs.operator.ui.theme.HumynWhite

@Composable
fun MountDoneScreen(
    eventId: String,
    onMountAnother: () -> Unit,
    onBackToHome: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = HumynWhite) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(0.4f))

            Surface(
                modifier = Modifier.size(120.dp),
                color = HumynOrangeTint,
                shape = CircleShape,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = HumynOrange, modifier = Modifier.size(56.dp))
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Mounted",
                style = MaterialTheme.typography.displayMedium.copy(fontStyle = FontStyle.Italic),
                color = HumynBlack,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Event $eventId saved.",
                style = MaterialTheme.typography.bodyLarge,
                color = HumynGrey600,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onMountAnother,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HumynOrange, contentColor = HumynWhite),
            ) {
                Text("Mount another", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onBackToHome,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
            ) {
                Text("Back to home", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
