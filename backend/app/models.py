"""SQLAlchemy models — mirrors the Field Dictionary.
   9 tables: users, sites, projects, task_types, cameras, sd_card_boxes,
             workers, mount_events, sd_tag_events
"""
import uuid
from datetime import date, datetime
from sqlalchemy import Boolean, Date, DateTime, Float, ForeignKey, Integer, String, Text
from sqlalchemy.orm import Mapped, mapped_column
from sqlalchemy.sql import func

from app.db import Base


def uuid_str() -> str:
    return str(uuid.uuid4())


# =========================== USERS ===========================
class User(Base):
    __tablename__ = "users"

    user_id: Mapped[str] = mapped_column(String(64), primary_key=True)
    name: Mapped[str] = mapped_column(String(120))
    email_or_phone: Mapped[str] = mapped_column(String(120), unique=True, index=True)
    password_hash: Mapped[str] = mapped_column(String(255))
    role: Mapped[str] = mapped_column(String(40))
    # Soft reference to projects.project_id — kept as plain string to avoid the
    # users <-> projects circular FK. App-level integrity.
    active_project_id: Mapped[str | None] = mapped_column(String(64), nullable=True)
    status: Mapped[str] = mapped_column(String(20), default="active")
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


# =========================== SITES ===========================
class Site(Base):
    __tablename__ = "sites"

    site_id: Mapped[str] = mapped_column(String(64), primary_key=True)
    name: Mapped[str] = mapped_column(String(200))
    address: Mapped[str] = mapped_column(Text)
    owner_name: Mapped[str | None] = mapped_column(String(120), nullable=True)
    owner_phone: Mapped[str | None] = mapped_column(String(40), nullable=True)
    factory_consent_url: Mapped[str | None] = mapped_column(String(500), nullable=True)
    gps_lat: Mapped[float | None] = mapped_column(Float, nullable=True)
    gps_lng: Mapped[float | None] = mapped_column(Float, nullable=True)
    status: Mapped[str] = mapped_column(String(40), default="prospective")
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


# =========================== PROJECTS ===========================
class Project(Base):
    __tablename__ = "projects"

    project_id: Mapped[str] = mapped_column(String(64), primary_key=True)
    project_name: Mapped[str] = mapped_column(String(200))
    site_id: Mapped[str] = mapped_column(ForeignKey("sites.site_id"))
    site_spoc_user_id: Mapped[str] = mapped_column(ForeignKey("users.user_id"))
    status: Mapped[str] = mapped_column(String(40), default="planned")
    start_date: Mapped[date] = mapped_column(Date)
    end_date: Mapped[date | None] = mapped_column(Date, nullable=True)
    approved_cameras: Mapped[int] = mapped_column(Integer)
    approved_workers: Mapped[int] = mapped_column(Integer)
    notes: Mapped[str | None] = mapped_column(Text, nullable=True)
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


# =========================== TASK TYPES ===========================
class TaskType(Base):
    __tablename__ = "task_types"

    task_id: Mapped[str] = mapped_column(String(64), primary_key=True)
    project_id: Mapped[str] = mapped_column(ForeignKey("projects.project_id"))
    task_name: Mapped[str] = mapped_column(String(200))
    description: Mapped[str | None] = mapped_column(Text, nullable=True)
    active: Mapped[bool] = mapped_column(Boolean, default=True)
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


# =========================== CAMERAS ===========================
class Camera(Base):
    __tablename__ = "cameras"

    camera_id: Mapped[str] = mapped_column(String(64), primary_key=True)
    qr_code_value: Mapped[str] = mapped_column(String(200), unique=True, index=True)
    serial_number: Mapped[str] = mapped_column(String(120))
    mount_type: Mapped[str] = mapped_column(String(20))
    status: Mapped[str] = mapped_column(String(40), default="in_hq")
    current_project_id: Mapped[str | None] = mapped_column(
        ForeignKey("projects.project_id"), nullable=True
    )
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


# =========================== SD CARD BOXES ===========================
class SdCardBox(Base):
    __tablename__ = "sd_card_boxes"

    box_id: Mapped[str] = mapped_column(String(64), primary_key=True)
    qr_code_value: Mapped[str] = mapped_column(String(200), unique=True, index=True)
    status: Mapped[str] = mapped_column(String(40), default="in_hq")
    current_project_id: Mapped[str | None] = mapped_column(
        ForeignKey("projects.project_id"), nullable=True
    )
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


# =========================== WORKERS ===========================
class Worker(Base):
    __tablename__ = "workers"

    worker_id: Mapped[str] = mapped_column(String(64), primary_key=True, default=uuid_str)
    project_id: Mapped[str] = mapped_column(ForeignKey("projects.project_id"))
    biometric_token: Mapped[str] = mapped_column(String(500), index=True)
    first_seen: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())
    last_seen: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), server_default=func.now(), onupdate=func.now()
    )
    status: Mapped[str] = mapped_column(String(20), default="active")


# =========================== MOUNT EVENTS ===========================
class MountEvent(Base):
    __tablename__ = "mount_events"

    event_id: Mapped[str] = mapped_column(String(64), primary_key=True, default=uuid_str)
    timestamp: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())
    project_id: Mapped[str] = mapped_column(ForeignKey("projects.project_id"))
    day_number: Mapped[int] = mapped_column(Integer)
    camera_id: Mapped[str] = mapped_column(ForeignKey("cameras.camera_id"))
    worker_id: Mapped[str] = mapped_column(ForeignKey("workers.worker_id"))
    task_id: Mapped[str] = mapped_column(ForeignKey("task_types.task_id"))
    ops_user_id: Mapped[str] = mapped_column(ForeignKey("users.user_id"))
    gps_lat: Mapped[float | None] = mapped_column(Float, nullable=True)
    gps_lng: Mapped[float | None] = mapped_column(Float, nullable=True)
    mount_reason: Mapped[str] = mapped_column(String(40), default="initial")
    notes: Mapped[str | None] = mapped_column(Text, nullable=True)


# =========================== IDEMPOTENCY KEYS ===========================
class IdempotencyKey(Base):
    """Maps a client-supplied Idempotency-Key (UUID from the Android outbox) to
    the server-side event_id it produced. On a duplicate POST, the router
    returns the cached event instead of creating a second one.
    """
    __tablename__ = "idempotency_keys"

    key: Mapped[str] = mapped_column(String(64), primary_key=True)
    endpoint: Mapped[str] = mapped_column(String(40))   # "mount_events" | "sd_tag_events"
    response_event_id: Mapped[str] = mapped_column(String(64))
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


# =========================== SD TAG EVENTS ===========================
class SdTagEvent(Base):
    __tablename__ = "sd_tag_events"

    event_id: Mapped[str] = mapped_column(String(64), primary_key=True, default=uuid_str)
    timestamp: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())
    project_id: Mapped[str] = mapped_column(ForeignKey("projects.project_id"))
    day_number: Mapped[int] = mapped_column(Integer)
    camera_id: Mapped[str] = mapped_column(ForeignKey("cameras.camera_id"))
    sd_box_id: Mapped[str] = mapped_column(ForeignKey("sd_card_boxes.box_id"))
    ops_user_id: Mapped[str] = mapped_column(ForeignKey("users.user_id"))
    gps_lat: Mapped[float | None] = mapped_column(Float, nullable=True)
    gps_lng: Mapped[float | None] = mapped_column(Float, nullable=True)
    notes: Mapped[str | None] = mapped_column(Text, nullable=True)
