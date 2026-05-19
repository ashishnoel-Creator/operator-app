"""Pydantic schemas — request/response models for the API."""
from datetime import date, datetime
from typing import Literal
from pydantic import BaseModel, ConfigDict


# ===== Enums (Literal types — easy to extend) =====
Role = Literal["admin", "site_spoc", "ops_lead", "logistics", "ground_ops", "site_supervisor"]
UserStatus = Literal["active", "inactive"]
ProjectStatus = Literal["planned", "active", "closed", "halted"]
InventoryStatus = Literal["in_hq", "dispatched", "on_project", "in_repair", "retired"]
SiteStatus = Literal["prospective", "approved", "active", "closed"]
MountType = Literal["head", "wrist"]
MountReason = Literal["initial", "after_lunch", "after_shift", "after_break", "worker_switch"]
WorkerStatus = Literal["active", "inactive"]


# ============= AUTH =============
class UserRegister(BaseModel):
    user_id: str
    name: str
    email_or_phone: str
    password: str
    role: Role


class Token(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user_id: str
    role: Role


class UserRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    user_id: str
    name: str
    email_or_phone: str
    role: Role
    active_project_id: str | None
    status: UserStatus
    created_at: datetime


class UserUpdate(BaseModel):
    name: str | None = None
    role: Role | None = None
    active_project_id: str | None = None
    status: UserStatus | None = None


# ============= SITE =============
class SiteCreate(BaseModel):
    site_id: str
    name: str
    address: str
    owner_name: str | None = None
    owner_phone: str | None = None
    factory_consent_url: str | None = None
    gps_lat: float | None = None
    gps_lng: float | None = None
    status: SiteStatus = "prospective"


class SiteRead(SiteCreate):
    model_config = ConfigDict(from_attributes=True)
    created_at: datetime


# ============= PROJECT =============
class ProjectCreate(BaseModel):
    project_id: str
    project_name: str
    site_id: str
    site_spoc_user_id: str
    status: ProjectStatus = "planned"
    start_date: date
    end_date: date | None = None
    approved_cameras: int
    approved_workers: int
    notes: str | None = None


class ProjectRead(ProjectCreate):
    model_config = ConfigDict(from_attributes=True)
    created_at: datetime


# ============= TASK TYPE =============
class TaskTypeCreate(BaseModel):
    task_id: str
    project_id: str
    task_name: str
    description: str | None = None
    active: bool = True


class TaskTypeRead(TaskTypeCreate):
    model_config = ConfigDict(from_attributes=True)
    created_at: datetime


# ============= CAMERA =============
class CameraCreate(BaseModel):
    camera_id: str
    qr_code_value: str
    serial_number: str
    mount_type: MountType
    status: InventoryStatus = "in_hq"
    current_project_id: str | None = None


class CameraRead(CameraCreate):
    model_config = ConfigDict(from_attributes=True)
    created_at: datetime


# ============= SD CARD BOX =============
class SdCardBoxCreate(BaseModel):
    box_id: str
    qr_code_value: str
    status: InventoryStatus = "in_hq"
    current_project_id: str | None = None


class SdCardBoxRead(SdCardBoxCreate):
    model_config = ConfigDict(from_attributes=True)
    created_at: datetime


# ============= WORKER =============
class WorkerCreate(BaseModel):
    project_id: str
    biometric_token: str
    status: WorkerStatus = "active"


class WorkerRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    worker_id: str
    project_id: str
    biometric_token: str
    first_seen: datetime
    last_seen: datetime
    status: WorkerStatus


# ============= MOUNT EVENT =============
class MountEventCreate(BaseModel):
    project_id: str
    day_number: int
    camera_id: str
    worker_id: str
    task_id: str
    gps_lat: float | None = None
    gps_lng: float | None = None
    mount_reason: MountReason = "initial"
    notes: str | None = None


class MountEventRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    event_id: str
    timestamp: datetime
    project_id: str
    day_number: int
    camera_id: str
    worker_id: str
    task_id: str
    ops_user_id: str
    gps_lat: float | None
    gps_lng: float | None
    mount_reason: MountReason
    notes: str | None


# ============= SD TAG EVENT =============
class SdTagEventCreate(BaseModel):
    project_id: str
    day_number: int
    camera_id: str
    sd_box_id: str
    gps_lat: float | None = None
    gps_lng: float | None = None
    notes: str | None = None


class SdTagEventRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    event_id: str
    timestamp: datetime
    project_id: str
    day_number: int
    camera_id: str
    sd_box_id: str
    ops_user_id: str
    gps_lat: float | None
    gps_lng: float | None
    notes: str | None
