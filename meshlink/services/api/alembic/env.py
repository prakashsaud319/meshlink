from logging.config import fileConfig
from alembic import context
from sqlalchemy import engine_from_config, pool
from app.config import settings
from app.db import Base
from app import models

config = context.config
config.set_main_option("sqlalchemy.url", settings().database_url.replace("%", "%%"))
if config.config_file_name: fileConfig(config.config_file_name)
target_metadata = Base.metadata

def include_object(obj, name, type_, reflected, compare_to):
    if reflected and type_ == "table" and name not in target_metadata.tables:
        return False
    if reflected and type_ in ("column", "index") and getattr(getattr(obj, "table", None), "name", None) == "resources" and name in ("location", "ix_resources_location"):
        return False
    return True

def offline():
    context.configure(url=settings().database_url, target_metadata=target_metadata, include_object=include_object, literal_binds=True)
    with context.begin_transaction(): context.run_migrations()

def online():
    engine = engine_from_config(config.get_section(config.config_ini_section), prefix="sqlalchemy.", poolclass=pool.NullPool)
    with engine.connect() as connection:
        context.configure(connection=connection, target_metadata=target_metadata, include_object=include_object)
        with context.begin_transaction(): context.run_migrations()

if context.is_offline_mode(): offline()
else: online()
