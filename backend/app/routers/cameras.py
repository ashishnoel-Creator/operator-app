from app.models import Camera
from app.routers._crud import build_crud_router
from app.schemas import CameraCreate, CameraRead

router = build_crud_router(
    model=Camera,
    create_schema=CameraCreate,
    read_schema=CameraRead,
    pk_field="camera_id",
    prefix="/cameras",
    tags=["cameras"],
)
