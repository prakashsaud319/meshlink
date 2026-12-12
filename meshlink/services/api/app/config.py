from functools import lru_cache
from pydantic_settings import BaseSettings, SettingsConfigDict

class Settings(BaseSettings):
    database_url: str = "sqlite:///./meshlink-dev.db"
    bootstrap_token: str = ""
    model_config = SettingsConfigDict(env_prefix="MESHLINK_", env_file=".env")

@lru_cache
def settings() -> Settings:
    return Settings()
