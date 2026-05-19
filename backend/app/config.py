"""Application configuration. Reads from env vars / .env file.

Two ways to configure the DB connection:
  1. DATABASE_URL (single env var, used by docker-compose + local dev)
  2. DB_HOST / DB_PORT / DB_USER / DB_PASSWORD / DB_NAME (used by AWS ECS,
     since Secrets Manager can only inject one value per env var).
"""
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", extra="ignore", case_sensitive=False)

    # Option 1: single URL
    database_url: str = ""

    # Option 2: component pieces (AWS-friendly)
    db_host: str = ""
    db_port: str = "5432"
    db_user: str = ""
    db_password: str = ""
    db_name: str = ""

    jwt_secret: str = "dev_secret_change_in_prod"
    jwt_algorithm: str = "HS256"
    jwt_expire_minutes: int = 1440  # 24h
    cors_origins: str = "*"

    @property
    def effective_database_url(self) -> str:
        if self.database_url:
            return self.database_url
        if self.db_host and self.db_user and self.db_name:
            return (
                f"postgresql+asyncpg://{self.db_user}:{self.db_password}"
                f"@{self.db_host}:{self.db_port}/{self.db_name}"
            )
        # Local-dev default — matches docker-compose
        return "postgresql+asyncpg://humyn:humyn_dev@localhost:5432/humyn_operator"


settings = Settings()
