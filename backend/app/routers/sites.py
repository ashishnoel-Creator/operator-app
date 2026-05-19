from app.models import Site
from app.routers._crud import build_crud_router
from app.schemas import SiteCreate, SiteRead

router = build_crud_router(
    model=Site,
    create_schema=SiteCreate,
    read_schema=SiteRead,
    pk_field="site_id",
    prefix="/sites",
    tags=["sites"],
)
