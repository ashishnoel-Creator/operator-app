package ai.humynlabs.operator.data.api

import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // ===== Auth =====
    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String,
    ): TokenResponse

    @GET("auth/me")
    suspend fun me(): UserDto

    // ===== Projects =====
    @GET("projects")
    suspend fun listProjects(@Query("limit") limit: Int = 100): List<ProjectDto>

    @GET("projects/{id}")
    suspend fun getProject(@Path("id") id: String): ProjectDto

    // ===== Cameras =====
    @GET("cameras")
    suspend fun listCameras(@Query("limit") limit: Int = 100): List<CameraDto>

    @GET("cameras/{id}")
    suspend fun getCamera(@Path("id") id: String): CameraDto

    // ===== Task Types =====
    @GET("task-types")
    suspend fun listTaskTypes(@Query("limit") limit: Int = 100): List<TaskTypeDto>

    // ===== Workers =====
    @POST("workers/resolve")
    suspend fun resolveWorker(@Body req: WorkerResolveRequest): WorkerResolveResponse

    // ===== Mount Events =====
    @POST("mount-events")
    suspend fun createMountEvent(
        @Body req: MountEventCreate,
        @Header("Idempotency-Key") idempotencyKey: String? = null,
    ): MountEventDto

    @GET("mount-events")
    suspend fun listMountEvents(
        @Query("project_id") projectId: String? = null,
        @Query("day_number") dayNumber: Int? = null,
    ): List<MountEventDto>

    // ===== SD Tag Events =====
    @POST("sd-tag-events")
    suspend fun createSdTagEvent(
        @Body req: SdTagEventCreate,
        @Header("Idempotency-Key") idempotencyKey: String? = null,
    ): SdTagEventDto

    @GET("sd-tag-events")
    suspend fun listSdTagEvents(
        @Query("project_id") projectId: String? = null,
        @Query("day_number") dayNumber: Int? = null,
    ): List<SdTagEventDto>
}
