"""Application factory and OpenAPI configuration."""
from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.openapi.utils import get_openapi
from fastapi.responses import JSONResponse

from app.repository import RouteRepository
from app.routes import router
from app.schemas import RouteCreate


def create_app() -> FastAPI:
    app = FastAPI(
        title="Transport Service API",
        description="REST API for managing transport routes. In-memory storage.",
        version="1.0.0",
    )
    app.state.repository = RouteRepository()
    app.state.repository.create(RouteCreate(
        name="Гомель — Минск", origin="Гомель",
        destination="Минск", distance_km=310.0,
    ))
    app.state.repository.create(RouteCreate(
        name="Гомель — Добруш", origin="Гомель",
        destination="Добруш", distance_km=25.0,
    ))
    app.include_router(router)

    @app.exception_handler(RequestValidationError)
    async def validation_error(request: Request, exc: RequestValidationError):
        # The assignment uses HTTP 400 rather than FastAPI's default 422.
        errors = [
            f"{'.'.join(map(str, error['loc']))}: {error['msg']}"
            for error in exc.errors()
        ]
        return JSONResponse(status_code=400, content={"detail": "; ".join(errors)})

    @app.get("/health", tags=["Service"], summary="Health check")
    def health() -> dict[str, str]:
        return {"status": "ok"}

    def custom_openapi():
        if app.openapi_schema is None:
            schema = get_openapi(
                title=app.title, version=app.version,
                description=app.description, routes=app.routes,
            )
            # Keep the generated documentation aligned with the actual handler.
            for path in schema["paths"].values():
                for operation in path.values():
                    operation.get("responses", {}).pop("422", None)
            schema.get("components", {}).get("schemas", {}).pop("HTTPValidationError", None)
            schema.get("components", {}).get("schemas", {}).pop("ValidationError", None)
            app.openapi_schema = schema
        return app.openapi_schema

    app.openapi = custom_openapi
    return app


app = create_app()
