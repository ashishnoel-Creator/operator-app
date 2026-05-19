from app.models import Project
from app.routers._crud import build_crud_router
from app.schemas import ProjectCreate, ProjectRead

router = build_crud_router(
    model=Project,
    create_schema=ProjectCreate,
    read_schema=ProjectRead,
    pk_field="project_id",
    prefix="/projects",
    tags=["projects"],
)
