from fastapi.testclient import TestClient

from main import app

client = TestClient(app)
IMAGE_URL = "https://example.com/waste.jpg"


def test_health_endpoint() -> None:
    response = client.get("/health")

    assert response.status_code == 200
    assert response.json() == {"status": "ok", "service": "ai-service"}


def test_classification_stub_response() -> None:
    response = client.post("/classify", json={"image_url": IMAGE_URL})

    assert response.status_code == 200
    assert response.json() == {
        "waste_type": "MIXED",
        "confidence": 0.0,
        "is_stub": True,
    }


def test_severity_stub_response() -> None:
    response = client.post(
        "/severity",
        json={"image_url": IMAGE_URL, "waste_type": "PLASTIC", "image_count": 2},
    )

    assert response.status_code == 200
    assert response.json() == {
        "severity": "LOW",
        "estimated_volume_liters": 0.0,
        "is_stub": True,
    }


def test_duplicate_check_stub_response() -> None:
    response = client.post(
        "/duplicate-check",
        json={
            "image_url": IMAGE_URL,
            "latitude": 23.0225,
            "longitude": 72.5714,
            "candidate_report_ids": ["report-123"],
        },
    )

    assert response.status_code == 200
    assert response.json() == {
        "is_duplicate": False,
        "parent_report_id": None,
        "similarity": 0.0,
        "is_stub": True,
    }


def test_invalid_classification_url_is_rejected() -> None:
    response = client.post("/classify", json={"image_url": "not-a-url"})

    assert response.status_code == 422


def test_invalid_duplicate_coordinates_are_rejected() -> None:
    response = client.post(
        "/duplicate-check",
        json={
            "image_url": IMAGE_URL,
            "latitude": 120,
            "longitude": 23,
        },
    )

    assert response.status_code == 422
