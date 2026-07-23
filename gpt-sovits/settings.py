from __future__ import annotations
import os
from typing import Dict, Optional, TYPE_CHECKING

from pydantic import BaseModel, Field, model_validator

from cjjai.core.envs import Environment, Resource
from cjjai.settings.appenvs import  podenv_settings
from cjjai.settings.base import BaseSettings, SettingsConfigDict

if TYPE_CHECKING:
    from s3fs import S3FileSystem


class Redis(BaseModel):
    host: str = 'localhost'
    port: int = 6379
    db: int = 0

    def create_redis(self, **kwargs):
        import redis
        return redis.Redis(self.host, self.port, self.db, **kwargs)

    def __call__(self, **kwargs):
        return self.create_redis(**kwargs)


class OSS(BaseModel):
    key: Optional[str] = Field(default=None)
    secret: Optional[str] = Field(default=None)
    endpoint_url: Optional[str] = None

    internal: Optional[bool] = None
    bucket: str = "lattebank-emr-sit"  # "lattebank-gptsovits-bigdatasit"
    prefix_path: str = 'gptsovits-cache'

    @model_validator(mode='before')
    @classmethod
    def set_endpoint_url(cls, values: dict) -> dict:
        if values.get('endpoint_url') is None:
            if values.get('internal') is None:
                values['internal'] = Environment.from_resource(Resource.where(), raises=False) != Environment.LOCAL
            values['endpoint_url'] = f"https://oss-cn-beijing{'-internal' if values['internal'] else ''}.aliyuncs.com"
        return values

    def create_s3fs(self, **kwargs) -> "S3FileSystem":
        from s3fs import S3FileSystem

        (
            kwargs.setdefault("config_kwargs", {}) # ensure config_kwargs
            .setdefault("s3", {})  # ensure s3
            .update({"addressing_style": "virtual"})  # Aliyun OSS MUST be virtual
        )
        return S3FileSystem(
            key=self.key,
            secret=self.secret,
            endpoint_url=self.endpoint_url,
            **kwargs
        )

    def __call__(self, **kwargs) -> "S3FileSystem":
        return self.create_s3fs(**kwargs)


class Settings(BaseSettings):
    redis: Redis = Field(default_factory=Redis)
    oss: OSS = Field(default_factory=OSS)

    model_config = SettingsConfigDict(
        app_name=podenv_settings.APP_NAME,
        fallback=False,
        env_file=".env",
        env_file_encoding='utf-8',
        env_prefix="GPTSOVITS_",
        env_nested_delimiter='__',
        extra='ignore'
    )


_FROM_ENV_CACHE: Dict[int, Settings] = {}


def get_current_settings() -> Settings:
    cache_key = hash(tuple((key, value) for key, value in os.environ.items()))

    if cache_key not in _FROM_ENV_CACHE:
        _FROM_ENV_CACHE[cache_key] = Settings()

    return _FROM_ENV_CACHE[cache_key]


def load_settings() -> None:
    get_current_settings()


if __name__ == "__main__":
    import os
    import logging
    from rich import print
    from rich.console import Console
    from rich.logging import RichHandler

    logging.basicConfig(level=logging.INFO, handlers=[RichHandler(console=Console())], format="%(message)s")
    logging.getLogger('cjjai').setLevel(logging.DEBUG)
    logging.getLogger('tml_discovery').setLevel(logging.DEBUG)
    logging.getLogger(__name__).setLevel(logging.DEBUG)

    print(
        Settings()
    )
