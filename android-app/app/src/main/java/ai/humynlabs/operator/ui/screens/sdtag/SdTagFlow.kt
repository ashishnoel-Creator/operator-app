package ai.humynlabs.operator.ui.screens.sdtag

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ai.humynlabs.operator.HumynApp

@Composable
fun SdTagFlow(onClose: () -> Unit) {
    val app = LocalContext.current.applicationContext as HumynApp
    val vm: SdTagViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SdTagViewModel(app.apiService, app.eventRepository) }
        },
    )
    val state by vm.ui.collectAsState()

    when (state.step) {
        SdTagStep.Form -> SdTagFormScreen(vm = vm, onClose = onClose)
        SdTagStep.Done -> SdTagDoneScreen(
            eventId = state.submittedEventId.orEmpty(),
            onTagAnother = { vm.reset() },
            onBackToHome = onClose,
        )
    }
}
