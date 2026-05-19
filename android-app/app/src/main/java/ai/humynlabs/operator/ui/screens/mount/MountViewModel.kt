package ai.humynlabs.operator.ui.screens.mount

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ai.humynlabs.operator.data.api.ApiService
import ai.humynlabs.operator.data.api.MountEventCreate
import ai.humynlabs.operator.data.api.TaskTypeDto
import ai.humynlabs.operator.data.api.WorkerResolveRequest
import ai.humynlabs.operator.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class MountStep { ScanCamera, ScanWorker, PickTask, Confirm, Done }

data class MountUiState(
    val step: MountStep = MountStep.ScanCamera,
    val activeProjectId: String? = null,
    val dayNumber: Int = 1,
    val cameraId: String? = null,
    val workerId: String? = null,
    val workerCreated: Boolean = false,
    val taskTypes: List<TaskTypeDto> = emptyList(),
    val taskId: String? = null,
    val taskName: String? = null,
    val mountReason: String = "initial",
    val notes: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val submittedEventId: String? = null,
)

/**
 * Scoped to the `mount` navigation sub-graph — survives across all 4 screens of
 * the mount flow.
 */
class MountViewModel(
    private val api: ApiService,
    private val events: EventRepository,
) : ViewModel() {

    private val _ui = MutableStateFlow(MountUiState())
    val ui: StateFlow<MountUiState> = _ui.asStateFlow()

    init {
        bootstrap()
    }

    /** Fetch /auth/me → /projects/{active} → /task-types?project_id=… on flow entry. */
    private fun bootstrap() = viewModelScope.launch {
        _ui.update { it.copy(isLoading = true, error = null) }
        runCatching {
            val me = api.me()
            val projectId = me.activeProjectId
                ?: error("No active project assigned to this user")
            val project = api.getProject(projectId)
            val start = LocalDate.parse(project.startDate)
            val day = (ChronoUnit.DAYS.between(start, LocalDate.now()) + 1).toInt().coerceAtLeast(1)
            val tasks = api.listTaskTypes().filter { it.projectId == projectId && it.active }
            Triple(projectId, day, tasks)
        }.onSuccess { (pid, day, tasks) ->
            _ui.update {
                it.copy(
                    isLoading = false,
                    activeProjectId = pid,
                    dayNumber = day,
                    taskTypes = tasks,
                )
            }
        }.onFailure { e ->
            _ui.update { it.copy(isLoading = false, error = e.message ?: "Failed to load project") }
        }
    }

    fun onCameraScanned(code: String) =
        _ui.update { it.copy(cameraId = code, step = MountStep.ScanWorker, error = null) }

    fun onWorkerScanned(qrToken: String) = viewModelScope.launch {
        val projectId = _ui.value.activeProjectId ?: return@launch
        _ui.update { it.copy(isLoading = true, error = null) }
        runCatching {
            api.resolveWorker(WorkerResolveRequest(projectId = projectId, biometricToken = qrToken))
        }.onSuccess { resp ->
            _ui.update {
                it.copy(
                    isLoading = false,
                    workerId = resp.worker.workerId,
                    workerCreated = resp.created,
                    step = MountStep.PickTask,
                )
            }
        }.onFailure { e ->
            _ui.update { it.copy(isLoading = false, error = e.message ?: "Worker resolve failed") }
        }
    }

    fun onTaskPicked(task: TaskTypeDto) =
        _ui.update { it.copy(taskId = task.taskId, taskName = task.taskName, step = MountStep.Confirm) }

    fun onMountReasonChange(value: String) = _ui.update { it.copy(mountReason = value) }
    fun onNotesChange(value: String) = _ui.update { it.copy(notes = value) }

    fun goBackToStep(step: MountStep) = _ui.update { it.copy(step = step, error = null) }

    fun submit() = viewModelScope.launch {
        val s = _ui.value
        val pid = s.activeProjectId ?: return@launch
        val cam = s.cameraId ?: return@launch
        val worker = s.workerId ?: return@launch
        val task = s.taskId ?: return@launch
        _ui.update { it.copy(isLoading = true, error = null) }
        runCatching {
            // Offline-first: write to the local outbox and let SyncWorker drain it.
            events.queueMountEvent(
                MountEventCreate(
                    projectId = pid,
                    dayNumber = s.dayNumber,
                    cameraId = cam,
                    workerId = worker,
                    taskId = task,
                    mountReason = s.mountReason,
                    notes = s.notes.takeIf { it.isNotBlank() },
                )
            )
        }.onSuccess { localId ->
            _ui.update {
                it.copy(
                    isLoading = false,
                    submittedEventId = localId,
                    step = MountStep.Done,
                )
            }
        }.onFailure { e ->
            _ui.update { it.copy(isLoading = false, error = e.message ?: "Queue failed") }
        }
    }

    fun reset() {
        _ui.value = MountUiState()
        bootstrap()
    }
}
