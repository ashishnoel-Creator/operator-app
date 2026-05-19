"""Generic async CRUD router factory.

Usage:
    router = build_crud_router(
        model=Site,
        create_schema=SiteCreate,
        read_schema=SiteRead,
        pk_field="site_id",
        prefix="/sites",
        tags=["sites"],
    )

Endpoints generated:
    POST   /<prefix>             create
    GET    /<prefix>             list (limit / offset query params)
    GET    /<prefix>/{id}        retrieve
    DELETE /<prefix>/{id}        delete (204)

All endpoints require an authenticated user via the `current_user` dependency.
"""
from typing import Annotated, Type

from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel
from sqlalchemy import select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.ext.asyncio import AsyncSession

from app.auth import current_user
from app.db import Base, get_db


def build_crud_router(
    *,
    model: Type[Base],
    create_schema: Type[BaseModel],
    read_schema: Type[BaseModel],
    pk_field: str,
    prefix: str,
    tags: list[str],
) -> APIRouter:
    router = APIRouter(prefix=prefix, tags=tags, dependencies=[Depends(current_user)])

    @router.post("", response_model=read_schema, status_code=status.HTTP_201_CREATED)
    async def create_item(
        payload: create_schema,  # type: ignore[valid-type]
        db: Annotated[AsyncSession, Depends(get_db)],
    ):
        obj = model(**payload.model_dump())
        db.add(obj)
        try:
            await db.commit()
        except IntegrityError as exc:
            await db.rollback()
            raise HTTPException(status.HTTP_409_CONFLICT, str(exc.orig)) from exc
        await db.refresh(obj)
        return obj

    @router.get("", response_model=list[read_schema])
    async def list_items(
        db: Annotated[AsyncSession, Depends(get_db)],
        limit: int = 100,
        offset: int = 0,
    ):
        stmt = select(model).offset(offset).limit(limit)
        result = await db.execute(stmt)
        return list(result.scalars().all())

    @router.get("/{item_id}", response_model=read_schema)
    async def get_item(
        item_id: str,
        db: Annotated[AsyncSession, Depends(get_db)],
    ):
        stmt = select(model).where(getattr(model, pk_field) == item_id)
        result = await db.execute(stmt)
        item = result.scalar_one_or_none()
        if not item:
            raise HTTPException(status.HTTP_404_NOT_FOUND, f"{prefix.strip('/')}/{item_id} not found")
        return item

    @router.delete("/{item_id}", status_code=status.HTTP_204_NO_CONTENT)
    async def delete_item(
        item_id: str,
        db: Annotated[AsyncSession, Depends(get_db)],
    ):
        stmt = select(model).where(getattr(model, pk_field) == item_id)
        result = await db.execute(stmt)
        item = result.scalar_one_or_none()
        if not item:
            raise HTTPException(status.HTTP_404_NOT_FOUND)
        await db.delete(item)
        await db.commit()

    return router
