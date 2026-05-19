package ai.humynlabs.operator.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String,
    @SerialName("user_id") val userId: String,
    val role: String,
)

@Serializable
data class UserDto(
    @SerialName("user_id") val userId: String,
    val name: String,
    @SerialName("email_or_phone") val emailOrPhone: String,
    val role: String,
    @SerialName("active_project_id") val activeProjectId: String?,
    val status: String,
)

@Serializable
data class ProjectDto(
    @SerialName("project_id") val projectId: String,
    @SerialName("project_name") val projectName: String,
    @SerialName("site_id") val siteId: String,
    val status: String,
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String? = null,
    @SerialName("approved_cameras") val approvedCameras: Int,
    @SerialName("approved_workers") val approvedWorkers: Int,
)

@Serializable
data class CameraDto(
    @SerialName("camera_id") val cameraId: String,
    @SerialName("qr_code_value") val qrCodeValue: String,
    @SerialName("serial_number") val serialNumber: String,
    @SerialName("mount_type") val mountType: String,
    val status: String,
)

@Serializable
data class TaskTypeDto(
    @SerialName("task_id") val taskId: String,
    @SerialName("project_id") val projectId: String,
    @SerialName("task_name") val taskName: String,
    val description: String? = null,
    val active: Boolean,
)

@Serializable
data class WorkerDto(
    @SerialName("worker_id") val workerId: String,
    @SerialName("project_id") val projectId: String,
    val status: String,
)

@Serializable
data class WorkerResolveRequest(
    @SerialName("project_id") val projectId: String,
    @SerialName("biometric_token") val biometricToken: String,
)

@Serializable
data class WorkerResolveResponse(
    val worker: WorkerDto,
    val created: Boolean,
)

@Serializable
data class MountEventCreate(
    @SerialName("project_id") val projectId: String,
    @SerialName("day_number") val dayNumber: Int,
    @SerialName("camera_id") val cameraId: String,
    @SerialName("worker_id") val workerId: String,
    @SerialName("task_id") val taskId: String,
    @SerialName("gps_lat") val gpsLat: Double? = null,
    @SerialName("gps_lng") val gpsLng: Double? = null,
    @SerialName("mount_reason") val mountReason: String = "initial",
    val notes: String? = null,
)

@Serializable
data class MountEventDto(
    @SerialName("event_id") val eventId: String,
    val timestamp: String,
    @SerialName("project_id") val projectId: String,
    @SerialName("day_number") val dayNumber: Int,
    @SerialName("camera_id") val cameraId: String,
    @SerialName("worker_id") val workerId: String,
    @SerialName("task_id") val taskId: String,
    @SerialName("ops_user_id") val opsUserId: String,
    @SerialName("mount_reason") val mountReason: String,
    val notes: String? = null,
)

@Serializable
data class SdTagEventCreate(
    @SerialName("project_id") val projectId: String,
    @SerialName("day_number") val dayNumber: Int,
    @SerialName("camera_id") val cameraId: String,
    @SerialName("sd_box_id") val sdBoxId: String,
    @SerialName("gps_lat") val gpsLat: Double? = null,
    @SerialName("gps_lng") val gpsLng: Double? = null,
    val notes: String? = null,
)

@Serializable
data class SdTagEventDto(
    @SerialName("event_id") val eventId: String,
    val timestamp: String,
    @SerialName("project_id") val projectId: String,
    @SerialName("camera_id") val cameraId: String,
    @SerialName("sd_box_id") val sdBoxId: String,
    @SerialName("ops_user_id") val opsUserId: String,
)
