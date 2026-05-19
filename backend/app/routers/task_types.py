from app.models import TaskType
from app.routers._crud import build_crud_router
from app.schemas import TaskTypeCreate, TaskTypeRead

router = build_crud_router(
    model=TaskType,
    create_schema=TaskTypeCreate,
    read_schema=TaskTypeRead,
    pk_field="task_id",
    prefix="/task-types",
    tags=["task-types"],
)
