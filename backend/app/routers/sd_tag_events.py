"""SD tag events — created in the evening when an SD card is dropped into an SD box."""
from typing import Annotated

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.ext.asyncio import AsyncSession

from app.auth import current_user
from app.db import get_db
from app.idempotency import IdempotencyHeader, lookup_existing, record_idempotency
from app.models import SdTagEvent, User
from app.schemas import SdTagEventCreate, SdTagEventRead


router = APIRouter(prefix="/sd-tag-events", tags=["sd-tag-events"])


@router.post("", response_model=SdTagEventRead, status_code=status.HTTP_201_CREATED)
async def create_sd_tag_event(
    payload: SdTagEventCreate,
    db: Annotated[AsyncSession, Depends(get_db)],
    user: Annotated[User, Depends(current_user)],
    idempotency_key: IdempotencyHeader = None,
):
    cached = await lookup_existing(db, idempotency_key, SdTagEvent, "event_id")
    if cached:
        return cached

    obj = SdTagEvent(**payload.model_dump(), ops_user_id=user.user_id)
    db.add(obj)
    try:
        await db.commit()
    except IntegrityError as exc:
        await db.rollback()
        raise HTTPException(status.HTTP_409_CONFLICT, str(exc.orig)) from exc
    await db.refresh(obj)

    await record_idempotency(db, idempotency_key, endpoint="sd_tag_events", event_id=obj.event_id)
    return obj


@router.get("", response_model=list[SdTagEventRead])
async def list_sd_tag_events(
    db: Annotated[AsyncSession, Depends(get_db)],
    _: Annotated[User, Depends(current_user)],
    project_id: str | None = None,
    camera_id: str | None = None,
    sd_box_id: str | None = None,
    day_number: int | None = None,
    limit: int = 200,
    offset: int = 0,
):
    stmt = select(SdTagEvent)
    if project_id:
        stmt = stmt.where(SdTagEvent.project_id == project_id)
    if camera_id:
        stmt = stmt.where(SdTagEvent.camera_id == camera_id)
    if sd_box_id:
        stmt = stmt.where(SdTagEvent.sd_box_id == sd_box_id)
    if day_number is not None:
        stmt = stmt.where(SdTagEvent.day_number == day_number)
    stmt = stmt.order_by(SdTagEvent.timestamp.desc()).offset(offset).limit(limit)
    result = await db.execute(stmt)
    return list(result.scalars().all())


@router.get("/{event_id}", response_model=SdTagEventRead)
async def get_sd_tag_event(
    event_id: str,
    db: Annotated[AsyncSession, Depends(get_db)],
    _: Annotated[User, Depends(current_user)],
):
    result = await db.execute(select(SdTagEvent).where(SdTagEvent.event_id == event_id))
    event = result.scalar_one_or_none()
    if not event:
        raise HTTPException(status.HTTP_404_NOT_FOUND)
    return event
