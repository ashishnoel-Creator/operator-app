"""FastAPI entry point. Wires routers, CORS, and table-creation on startup."""
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import settings
from app.db import Base, engine
from app import models  # noqa: F401 — ensures models register with Base.metadata
from app.routers import (
    auth_router,
    cameras_router,
    mount_events_router,
    projects_router,
    sd_boxes_router,
    sd_tag_events_router,
    sites_router,
    task_types_router,
    users_router,
    workers_router,
)


@asynccontextmanager
async def lifespan(app: FastAPI):
    # Dev convenience — create tables if missing. Production should use Alembic.
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield


app = FastAPI(
    title="Humyn Operator API",
    description="Backend for the Humyn Labs operator app — site ops, ingest, sync.",
    version="0.1.0",
    lifespan=lifespan,
)

origins = ["*"] if settings.cors_origins == "*" else [o.strip() for o in settings.cors_origins.split(",")]
app.add_middleware(
    CORSMiddleware,
    allow_origins=origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/", tags=["meta"])
async def root():
    return {"service": "humyn-operator-api", "version": "0.1.0"}


@app.get("/health", tags=["meta"])
async def health():
    return {"status": "ok"}


app.include_router(auth_router)
app.include_router(users_router)
app.include_router(sites_router)
app.include_router(projects_router)
app.include_router(task_types_router)
app.include_router(cameras_router)
app.include_router(sd_boxes_router)
app.include_router(workers_router)
app.include_router(mount_events_router)
app.include_router(sd_tag_events_router)
