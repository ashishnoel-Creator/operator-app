"""Workers — supports look-up by biometric_token + project_id, with auto-create."""
from typing import Annotated

from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.sql import func

from app.auth import current_user
from app.db import get_db
from app.models import Worker
from app.schemas import WorkerCreate, WorkerRead


router = APIRouter(prefix="/workers", tags=["workers"], dependencies=[Depends(current_user)])


class WorkerResolveRequest(BaseModel):
    project_id: str
    biometric_token: str


class WorkerResolveResponse(BaseModel):
    worker: WorkerRead
    created: bool


@router.post("/resolve", response_model=WorkerResolveResponse)
async def resolve_worker(
    payload: WorkerResolveRequest,
    db: Annotated[AsyncSession, Depends(get_db)],
):
    """Given a biometric token + project_id, return existing Worker or create new.

    This is the endpoint the Android app calls after a fingerprint scan during a mount.
    Workers are project-scoped: same finger in different project = different worker_id.
    """
    stmt = select(Worker).where(
        Worker.project_id == payload.project_id,
        Worker.biometric_token == payload.biometric_token,
    )
    result = await db.execute(stmt)
    worker = result.scalar_one_or_none()
    if worker:
        worker.last_seen = func.now()
        await db.commit()
        await db.refresh(worker)
        return WorkerResolveResponse(worker=WorkerRead.model_validate(worker), created=False)

    worker = Worker(
        project_id=payload.project_id,
        biometric_token=payload.biometric_token,
        status="active",
    )
    db.add(worker)
    await db.commit()
    await db.refresh(worker)
    return WorkerResolveResponse(worker=WorkerRead.model_validate(worker), created=True)


@router.post("", response_model=WorkerRead, status_code=status.HTTP_201_CREATED)
async def create_worker(
    payload: WorkerCreate,
    db: Annotated[AsyncSession, Depends(get_db)],
):
    obj = Worker(**payload.model_dump())
    db.add(obj)
    await db.commit()
    await db.refresh(obj)
    return obj


@router.get("", response_model=list[WorkerRead])
async def list_workers(
    db: Annotated[AsyncSession, Depends(get_db)],
    project_id: str | None = None,
    limit: int = 100,
    offset: int = 0,
):
    stmt = select(Worker)
    if project_id:
        stmt = stmt.where(Worker.project_id == project_id)
    stmt = stmt.offset(offset).limit(limit)
    result = await db.execute(stmt)
    return list(result.scalars().all())


@router.get("/{worker_id}", response_model=WorkerRead)
async def get_worker(
    worker_id: str,
    db: Annotated[AsyncSession, Depends(get_db)],
):
    result = await db.execute(select(Worker).where(Worker.worker_id == worker_id))
    worker = result.scalar_one_or_none()
    if not worker:
        raise HTTPException(status.HTTP_404_NOT_FOUND)
    return worker
