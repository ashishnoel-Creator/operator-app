"""Router exports — kept flat so main.py imports stay clean."""
from app.routers.auth import router as auth_router
from app.routers.cameras import router as cameras_router
from app.routers.mount_events import router as mount_events_router
from app.routers.projects import router as projects_router
from app.routers.sd_boxes import router as sd_boxes_router
from app.routers.sd_tag_events import router as sd_tag_events_router
from app.routers.sites import router as sites_router
from app.routers.task_types import router as task_types_router
from app.routers.users import router as users_router
from app.routers.workers import router as workers_router

__all__ = [
    "auth_router",
    "cameras_router",
    "mount_events_router",
    "projects_router",
    "sd_boxes_router",
    "sd_tag_events_router",
    "sites_router",
    "task_types_router",
    "users_router",
    "workers_router",
]
