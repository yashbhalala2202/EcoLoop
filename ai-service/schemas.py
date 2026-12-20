from enum import Enum
from typing import Annotated

from pydantic import BaseModel, ConfigDict, Field, HttpUrl


class WasteType(str, Enum):
    PLASTIC = "PLASTIC"
    ORGANIC = "ORGANIC"
    E_WASTE = "E_WASTE"
    CONSTRUCTION = "CONSTRUCTION"
    HAZARDOUS = "HAZARDOUS"
    MIXED = "MIXED"
    OTHER = "OTHER"


class SeverityLevel(str, Enum):
    LOW = "LOW"
    MEDIUM = "MEDIUM"
    HIGH = "HIGH"
    CRITICAL = "CRITICAL"


class ApiSchema(BaseModel):
    model_config = ConfigDict(extra="forbid")


class HealthResponse(ApiSchema):
    status: str
    service: str


class ClassificationRequest(ApiSchema):
    image_url: HttpUrl


class ClassificationResponse(ApiSchema):
    waste_type: WasteType
    confidence: Annotated[float, Field(ge=0.0, le=1.0)]
    is_stub: bool


class SeverityRequest(ApiSchema):
    image_url: HttpUrl
    waste_type: WasteType | None = None
    image_count: Annotated[int, Field(ge=1, le=5)] = 1


class SeverityResponse(ApiSchema):
    severity: SeverityLevel
    estimated_volume_liters: Annotated[float, Field(ge=0.0)]
    is_stub: bool


class DuplicateCheckRequest(ApiSchema):
    image_url: HttpUrl
    latitude: Annotated[float, Field(ge=-90.0, le=90.0)]
    longitude: Annotated[float, Field(ge=-180.0, le=180.0)]
    candidate_report_ids: Annotated[list[str], Field(max_length=20)] = Field(
        default_factory=list
    )


class DuplicateCheckResponse(ApiSchema):
    is_duplicate: bool
    parent_report_id: str | None
    similarity: Annotated[float, Field(ge=0.0, le=1.0)]
    is_stub: bool
