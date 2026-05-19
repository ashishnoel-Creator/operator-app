package ai.humynlabs.operator.ui.screens.sdtag

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ai.humynlabs.operator.data.api.ApiService
import ai.humynlabs.operator.data.api.SdTagEventCreate
import ai.humynlabs.operator.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class SdTagStep { Form, Done }

data class SdTagUiState(
    val step: SdTagStep = SdTagStep.Form,
    val activeProjectId: String? = null,
    val dayNumber: Int = 1,
    val cameraId: String? = null,
    val sdBoxId: String? = null,
    val notes: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val submittedEventId: String? = null,
)

class SdTagViewModel(
    private val api: ApiService,
    private val events: EventRepository,
) : ViewModel() {

    private val _ui = MutableStateFlow(SdTagUiState())
    val ui: StateFlow<SdTagUiState> = _ui.asStateFlow()

    init {
        bootstrap()
    }

    private fun bootstrap() = viewModelScope.launch {
        _ui.update { it.copy(isLoading = true, error = null) }
        runCatching {
            val me = api.me()
            val projectId = me.activeProjectId
                ?: error("No active project assigned to this user")
            val project = api.getProject(projectId)
            val start = LocalDate.parse(project.startDate)
            val day = (ChronoUnit.DAYS.between(start, LocalDate.now()) + 1).toInt().coerceAtLeast(1)
            Pair(projectId, day)
        }.onSuccess { (pid, day) ->
            _ui.update {
                it.copy(isLoading = false, activeProjectId = pid, dayNumber = day)
            }
        }.onFailure { e ->
            _ui.update { it.copy(isLoading = false, error = e.message ?: "Bootstrap failed") }
        }
    }

    fun onCameraScanned(code: String) =
        _ui.update { it.copy(cameraId = code, error = null) }

    fun onSdBoxScanned(code: String) =
        _ui.update { it.copy(sdBoxId = code, error = null) }

    fun onNotesChange(value: String) = _ui.update { it.copy(notes = value) }

    fun submit() = viewModelScope.launch {
        val s = _ui.value
        val pid = s.activeProjectId ?: return@launch
        val cam = s.cameraId ?: return@launch
        val box = s.sdBoxId ?: return@launch
        _ui.update { it.copy(isLoading = true, error = null) }
        runCatching {
            events.queueSdTagEvent(
                SdTagEventCreate(
                    projectId = pid,
                    dayNumber = s.dayNumber,
                    cameraId = cam,
                    sdBoxId = box,
                    notes = s.notes.takeIf { it.isNotBlank() },
                )
            )
        }.onSuccess { localId ->
            _ui.update {
                it.copy(
                    isLoading = false,
                    submittedEventId = localId,
                    step = SdTagStep.Done,
                )
            }
        }.onFailure { e ->
            _ui.update { it.copy(isLoading = false, error = e.message ?: "Queue failed") }
        }
    }

    fun reset() {
        _ui.value = SdTagUiState()
        bootstrap()
    }
}
