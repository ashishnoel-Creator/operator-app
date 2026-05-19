"""Idempotency-Key handling.

Clients (the Android outbox sync worker) send `Idempotency-Key: <local-uuid>`
on every POST that creates an event. The server records the (key → event_id)
mapping on first success and returns the cached event on every retry.

This closes the duplicate-event hole when sync POSTs succeed on the server but
the response is lost in transit.
"""
from typing import Annotated, Optional, Type, TypeVar

from fastapi import Header, HTTPException, status
from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.ext.asyncio import AsyncSession

from app.db import Base
from app.models import IdempotencyKey


IdempotencyHeader = Annotated[Optional[str], Header(alias="Idempotency-Key")]

T = TypeVar("T", bound=Base)


async def lookup_existing(
    db: AsyncSession,
    key: Optional[str],
    model: Type[T],
    pk_field: str,
) -> Optional[T]:
    """If `key` is set and we've processed it before, return the original record."""
    if not key:
        return None
    result = await db.execute(select(IdempotencyKey).where(IdempotencyKey.key == key))
    record = result.scalar_one_or_none()
    if not record:
        return None
    # Fetch the cached event by ID
    cached = await db.execute(select(model).where(getattr(model, pk_field) == record.response_event_id))
    return cached.scalar_one_or_none()


async def record_idempotency(
    db: AsyncSession,
    key: Optional[str],
    endpoint: str,
    event_id: str,
) -> None:
    """After a successful create, store the (key → event_id) mapping. Silently
    ignores duplicate-key races — the caller already has the record."""
    if not key:
        return
    db.add(IdempotencyKey(key=key, endpoint=endpoint, response_event_id=event_id))
    try:
        await db.commit()
    except IntegrityError:
        await db.rollback()  # someone else won the race; that's fine
