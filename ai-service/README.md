# EcoLoop AI service

FastAPI service foundation for EcoLoop image analysis. The analysis endpoints
currently return **mock stub responses**; no model inference is implemented yet.

## Requirements

- Python 3.11 or newer (the initial setup was verified with Python 3.13)
- pip

## Set up on Windows (PowerShell)

From the repository root, create and activate a virtual environment:

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r ai-service\requirements.txt
```

If PowerShell blocks activation, use the interpreter directly instead:

```powershell
.\.venv\Scripts\python.exe -m pip install -r ai-service\requirements.txt
```

## Run locally

```powershell
Set-Location ai-service
uvicorn main:app --reload
```

The service listens at `http://127.0.0.1:8000`. Interactive OpenAPI docs are at
`http://127.0.0.1:8000/docs`; health check is `GET /health`.

## Endpoints

- `GET /health` — service health response.
- `POST /classify` — accepts an image URL; returns a stub MIXED classification.
- `POST /severity` — accepts an image URL and optional waste type/image count;
  returns a stub LOW severity and zero estimated volume.
- `POST /duplicate-check` — accepts an image URL, coordinates, and optional
  candidate report IDs; returns a stub non-duplicate result.

Request and response models validate inputs and are published in the generated
OpenAPI schema. The analysis results are placeholders and must not be treated as
real predictions.

## Run tests

From the repository root:

```powershell
.\.venv\Scripts\python.exe -m pytest ai-service\test_main.py
```

## Docker (optional)

Build and run from the repository root:

```powershell
docker build -t ecoloop-ai-service -f ai-service\Dockerfile ai-service
docker run --rm -p 8000:8000 ecoloop-ai-service
```
