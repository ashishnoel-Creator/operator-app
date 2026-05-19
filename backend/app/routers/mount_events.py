"""Mount events — created by the operator app when a camera is mounted on a worker."""
from typing import Annotated

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.ext.asyncio import AsyncSession

from app.auth import current_user
from app.db import get_db
from app.idempotency import IdempotencyHeader, lookup_existing, record_idempotency
from app.models import MountEvent, User
from app.schemas import MountEventCreate, MountEventRead


router = APIRouter(prefix="/mount-events", tags=["mount-events"])


@router.post("", response_model=MountEventRead, status_code=status.HTTP_201_CREATED)
async def create_mount_event(
    payload: MountEventCreate,
    db: Annotated[AsyncSession, Depends(get_db)],
    user: Annotated[User, Depends(current_user)],
    idempotency_key: IdempotencyHeader = None,
):
    """ops_user_id is taken from the JWT — clients don't supply it.

    If `Idempotency-Key` header is present and matches a prior successful POST,
    returns the cached event without creating a new one.
    """
    cached = await lookup_existing(db, idempotency_key, MountEvent, "event_id")
    if cached:
        return cached

    obj = MountEvent(**payload.model_dump(), ops_user_id=user.user_id)
    db.add(obj)
    try:
        await db.commit()
    except IntegrityError as exc:
        await db.rollback()
        raise HTTPException(status.HTTP_409_CONFLICT, str(exc.orig)) from exc
    await db.refresh(obj)

    await record_idempotency(db, idempotency_key, endpoint="mount_events", event_id=obj.event_id)
    return obj


@router.get("", response_model=list[MountEventRead])
async def list_mount_events(
    db: Annotated[AsyncSession, Depends(get_db)],
    _: Annotated[User, Depends(current_user)],
    project_id: str | None = None,
    camera_id: str | None = None,
    worker_id: str | None = None,
    day_number: int | None = None,
    limit: int = 200,
    offset: int = 0,
):
    stmt = select(MountEvent)
    if project_id:
        stmt = stmt.where(MountEvent.project_id == project_id)
    if camera_id:
        stmt = stmt.where(MountEvent.camera_id == camera_id)
    if worker_id:
        stmt = stmt.where(MountEvent.worker_id == worker_id)
    if day_number is not None:
        stmt = stmt.where(MountEvent.day_number == day_number)
    stmt = stmt.order_by(MountEvent.timestamp.desc()).offset(offset).limit(limit)
    result = await db.execute(stmt)
    return list(result.scalars().all())


@router.get("/{event_id}", response_model=MountEventRead)
async def get_mount_event(
    event_id: str,
    db: Annotated[AsyncSession, Depends(get_db)],
    _: Annotated[User, Depends(current_user)],
):
    result = await db.execute(select(MountEvent).where(MountEvent.event_id == event_id))
    event = result.scalar_one_or_none()
    if not event:
        raise HTTPException(status.HTTP_404_NOT_FOUND)
    return event
