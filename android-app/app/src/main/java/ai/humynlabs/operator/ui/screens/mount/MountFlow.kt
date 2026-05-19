package ai.humynlabs.operator.ui.screens.mount

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ai.humynlabs.operator.HumynApp

/**
 * The whole mount flow is a single composable that internally switches on
 * `state.step`. We do this (instead of multiple Compose-Nav destinations)
 * because the flow state lives in MountViewModel and the screens are tightly
 * coupled — it's simpler to keep them in one place than to thread the VM
 * through nav graph scoping.
 */
@Composable
fun MountFlow(
    onClose: () -> Unit,
) {
    val app = LocalContext.current.applicationContext as HumynApp
    val vm: MountViewModel = viewModel(
        factory = viewModelFactory {
            initializer { MountViewModel(app.apiService, app.eventRepository) }
        },
    )
    val state by vm.ui.collectAsState()

    when (state.step) {
        MountStep.ScanCamera -> MountScanScreen(
            vm = vm,
            mode = ScanMode.Camera,
            onCancel = onClose,
        )
        MountStep.ScanWorker -> MountScanScreen(
            vm = vm,
            mode = ScanMode.Worker,
            onCancel = { vm.goBackToStep(MountStep.ScanCamera) },
        )
        MountStep.PickTask -> MountTaskScreen(
            vm = vm,
            onBack = { vm.goBackToStep(MountStep.ScanWorker) },
        )
        MountStep.Confirm -> MountConfirmScreen(
            vm = vm,
            onBack = { vm.goBackToStep(MountStep.PickTask) },
        )
        MountStep.Done -> MountDoneScreen(
            eventId = state.submittedEventId.orEmpty(),
            onMountAnother = { vm.reset() },
            onBackToHome = onClose,
        )
    }
}
