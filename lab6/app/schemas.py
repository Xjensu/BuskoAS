"""Typed DTOs for the REST API."""
from pydantic import BaseModel, ConfigDict, Field, model_validator


class RouteCreate(BaseModel):
    model_config = ConfigDict(extra="forbid", str_strip_whitespace=True)

    name: str = Field(min_length=1, max_length=100, examples=["Гомель — Минск"])
    origin: str = Field(min_length=1, max_length=100, examples=["Гомель"])
    destination: str = Field(min_length=1, max_length=100, examples=["Минск"])
    distance_km: float = Field(gt=0, allow_inf_nan=False, examples=[310.0])

    @model_validator(mode="after")
    def distinct_endpoints(self):
        if self.origin.casefold() == self.destination.casefold():
            raise ValueError("Origin and destination must be different")
        return self


class RouteRead(RouteCreate):
    id: int = Field(gt=0, examples=[1])


class ErrorResponse(BaseModel):
    detail: str
