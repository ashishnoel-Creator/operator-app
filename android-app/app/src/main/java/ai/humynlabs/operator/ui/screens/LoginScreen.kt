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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ai.humynlabs.operator.HumynApp
import ai.humynlabs.operator.ui.theme.HumynBlack
import ai.humynlabs.operator.ui.theme.HumynGrey200
import ai.humynlabs.operator.ui.theme.HumynGrey600
import ai.humynlabs.operator.ui.theme.HumynOrange
import ai.humynlabs.operator.ui.theme.HumynWhite

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val app = LocalContext.current.applicationContext as HumynApp
    val vm: LoginViewModel = remember { LoginViewModel(app.authRepository) }
    val state by vm.ui.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = HumynBlack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // ===== Top: H / Y mark =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(top = 64.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(HumynOrange, RoundedCornerShape(2.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("H", color = HumynWhite, style = MaterialTheme.typography.displayMedium)
                    }
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(HumynWhite, RoundedCornerShape(2.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Y", color = HumynBlack, style = MaterialTheme.typography.displayMedium)
                    }
                }
            }

            // ===== Middle: login card =====
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = HumynWhite,
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                ) {
                    Text(
                        text = "Welcome",
                        style = MaterialTheme.typography.displayMedium.copy(fontStyle = FontStyle.Italic),
                        color = HumynBlack,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Sign in to start your shift",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HumynGrey600,
                    )

                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = state.emailOrPhone,
                        onValueChange = vm::onEmailOrPhoneChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email or phone") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        enabled = !state.isLoading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HumynOrange,
                            unfocusedBorderColor = HumynGrey200,
                        ),
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = state.password,
                        onValueChange = vm::onPasswordChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        enabled = !state.isLoading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HumynOrange,
                            unfocusedBorderColor = HumynGrey200,
                        ),
                    )

                    state.errorMessage?.let { msg ->
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = msg,
                            color = HumynOrange,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = { vm.submit(onLoginSuccess) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HumynOrange,
                            contentColor = HumynWhite,
                        ),
                        enabled = !state.isLoading,
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                color = HumynWhite,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Text(
                                text = "Sign in",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = HumynGrey200)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Trouble logging in? Contact your ops lead.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HumynGrey600,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // ===== Bottom: footer =====
            Text(
                text = "Humyn Labs · Operator v0.1",
                style = MaterialTheme.typography.bodyMedium,
                color = HumynWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}
