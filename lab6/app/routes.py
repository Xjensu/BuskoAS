"""REST endpoints for the Route resource."""
from typing import Annotated

from fastapi import APIRouter, Depends, HTTPException, Path, Request, Response

from app.repository import RouteRepository
from app.schemas import ErrorResponse, RouteCreate, RouteRead

router = APIRouter(prefix="/api/v1/routes", tags=["Routes"])
BAD_REQUEST = {"model": ErrorResponse, "description": "Invalid request data"}
NOT_FOUND = {"model": ErrorResponse, "description": "Route not found"}


def get_repository(request: Request) -> RouteRepository:
    return request.app.state.repository


Repository = Annotated[RouteRepository, Depends(get_repository)]
RouteId = Annotated[int, Path(gt=0, description="Positive route identifier")]


@router.get("/", response_model=list[RouteRead], summary="List routes")
def list_routes(repository: Repository) -> list[RouteRead]:
    return repository.list()


@router.get(
    "/{id}", response_model=RouteRead, summary="Get route by ID",
    responses={400: BAD_REQUEST, 404: NOT_FOUND},
)
def get_route(id: RouteId, repository: Repository) -> RouteRead:
    route = repository.get(id)
    if route is None:
        raise HTTPException(status_code=404, detail="Route not found")
    return route


@router.post(
    "/", response_model=RouteRead, status_code=201, summary="Create route",
    responses={
        201: {"description": "Route created", "headers": {
            "Location": {"description": "New route URI", "schema": {"type": "string"}}
        }},
        400: BAD_REQUEST,
    },
)
def create_route(data: RouteCreate, repository: Repository, response: Response) -> RouteRead:
    route = repository.create(data)
    response.headers["Location"] = f"/api/v1/routes/{route.id}"
    return route


@router.delete(
    "/{id}", response_model=RouteRead, summary="Delete route",
    responses={400: BAD_REQUEST, 404: NOT_FOUND},
)
def delete_route(id: RouteId, repository: Repository) -> RouteRead:
    route = repository.delete(id)
    if route is None:
        raise HTTPException(status_code=404, detail="Route not found")
    return route
