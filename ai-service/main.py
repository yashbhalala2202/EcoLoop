from fastapi import FastAPI

from schemas import (
    ClassificationRequest,
    ClassificationResponse,
    DuplicateCheckRequest,
    DuplicateCheckResponse,
    HealthResponse,
    SeverityRequest,
    SeverityResponse,
)

app = FastAPI(
    title="EcoLoop AI Service",
    description="Stub API for EcoLoop image classification and report analysis.",
    version="0.1.0",
)


@app.get("/health", response_model=HealthResponse, tags=["health"])
def health_check() -> HealthResponse:
    return HealthResponse(status="ok", service="ai-service")


@app.post(
    "/classify",
    response_model=ClassificationResponse,
    tags=["analysis"],
)
def classify_image(
    request: ClassificationRequest,
) -> ClassificationResponse:
    del request
    return ClassificationResponse(waste_type="MIXED", confidence=0.0, is_stub=True)


@app.post(
    "/severity",
    response_model=SeverityResponse,
    tags=["analysis"],
)
def estimate_severity(request: SeverityRequest) -> SeverityResponse:
    del request
    return SeverityResponse(
        severity="LOW",
        estimated_volume_liters=0.0,
        is_stub=True,
    )


@app.post(
    "/duplicate-check",
    response_model=DuplicateCheckResponse,
    tags=["analysis"],
)
def check_duplicate(
    request: DuplicateCheckRequest,
) -> DuplicateCheckResponse:
    del request
    return DuplicateCheckResponse(
        is_duplicate=False,
        parent_report_id=None,
        similarity=0.0,
        is_stub=True,
    )
