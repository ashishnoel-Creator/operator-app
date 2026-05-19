from app.models import SdCardBox
from app.routers._crud import build_crud_router
from app.schemas import SdCardBoxCreate, SdCardBoxRead

router = build_crud_router(
    model=SdCardBox,
    create_schema=SdCardBoxCreate,
    read_schema=SdCardBoxRead,
    pk_field="box_id",
    prefix="/sd-boxes",
    tags=["sd-boxes"],
)
