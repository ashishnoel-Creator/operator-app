package ai.humynlabs.operator.ui.screens.eod

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ai.humynlabs.operator.data.api.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class EodUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val activeProjectId: String? = null,
    val dayNumber: Int = 1,
    val totalMounts: Int = 0,
    val uniqueWorkers: Int = 0,
    val uniqueCamerasMounted: Int = 0,
    val cardsTagged: Int = 0,
    val unreconciledCameraIds: List<String> = emptyList(),
    val reconciliationOk: Boolean = false,
    val submitted: Boolean = false,
)

/**
 * Aggregates today's mount + sd-tag events client-side and surfaces a daily summary.
 * V2 will add a /daily-summaries endpoint that does this server-side.
 */
class EodViewModel(private val api: ApiService) : ViewModel() {

    private val _ui = MutableStateFlow(EodUiState())
    val ui: StateFlow<EodUiState> = _ui.asStateFlow()

    init {
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        _ui.update { it.copy(isLoading = true, error = null) }
        runCatching {
            val me = api.me()
            val projectId = me.activeProjectId
                ?: error("No active project assigned to this user")
            val project = api.getProject(projectId)
            val start = LocalDate.parse(project.startDate)
            val day = (ChronoUnit.DAYS.between(start, LocalDate.now()) + 1).toInt().coerceAtLeast(1)
            val mounts = api.listMountEvents(projectId = projectId, dayNumber = day)
            val tags = api.listSdTagEvents(projectId = projectId, dayNumber = day)
            EodUiState(
                isLoading = false,
                activeProjectId = projectId,
                dayNumber = day,
                totalMounts = mounts.size,
                uniqueWorkers = mounts.map { it.workerId }.toSet().size,
                uniqueCamerasMounted = mounts.map { it.cameraId }.toSet().size,
                cardsTagged = tags.size,
                unreconciledCameraIds = (mounts.map { it.cameraId }.toSet() - tags.map { it.cameraId }.toSet()).toList(),
                reconciliationOk = mounts.map { it.cameraId }.toSet() == tags.map { it.cameraId }.toSet() && mounts.isNotEmpty(),
            )
        }.onSuccess { state ->
            _ui.value = state
        }.onFailure { e ->
            _ui.update { it.copy(isLoading = false, error = e.message ?: "Failed to load EOD") }
        }
    }

    /** V1: just flips local flag. V2: POST /daily-summaries. */
    fun submit() = _ui.update { it.copy(submitted = true) }
}
