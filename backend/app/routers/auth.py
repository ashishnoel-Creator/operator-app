"""Auth endpoints: register, login (OAuth2 password flow), me."""
from typing import Annotated

from fastapi import APIRouter, Depends, HTTPException, status
from fastapi.security import OAuth2PasswordRequestForm
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.auth import create_token, current_user, hash_password, verify_password
from app.db import get_db
from app.models import User
from app.schemas import Token, UserRead, UserRegister


router = APIRouter(prefix="/auth", tags=["auth"])


@router.post("/register", response_model=UserRead, status_code=status.HTTP_201_CREATED)
async def register(
    payload: UserRegister,
    db: Annotated[AsyncSession, Depends(get_db)],
):
    """Bootstrap-friendly: open while no users exist; admin-only afterwards."""
    count = (await db.execute(select(User))).scalars().all()
    if count:
        # Once there's at least one user, require an admin token to create more.
        raise HTTPException(
            status.HTTP_403_FORBIDDEN,
            "system already initialized — use POST /users with an admin token to create users",
        )

    user = User(
        user_id=payload.user_id,
        name=payload.name,
        email_or_phone=payload.email_or_phone,
        password_hash=hash_password(payload.password),
        role=payload.role,
        status="active",
    )
    db.add(user)
    await db.commit()
    await db.refresh(user)
    return user


@router.post("/login", response_model=Token)
async def login(
    form: Annotated[OAuth2PasswordRequestForm, Depends()],
    db: Annotated[AsyncSession, Depends(get_db)],
):
    """OAuth2 password flow.

    `username` field accepts email or phone; `password` is the user's password.
    """
    result = await db.execute(select(User).where(User.email_or_phone == form.username))
    user = result.scalar_one_or_none()
    if not user or not verify_password(form.password, user.password_hash):
        raise HTTPException(status.HTTP_401_UNAUTHORIZED, "invalid credentials")
    if user.status != "active":
        raise HTTPException(status.HTTP_403_FORBIDDEN, "user not active")
    token = create_token(user.user_id, user.role)
    return Token(access_token=token, user_id=user.user_id, role=user.role)


@router.get("/me", response_model=UserRead)
async def me(user: Annotated[User, Depends(current_user)]):
    return user
