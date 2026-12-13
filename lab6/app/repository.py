"""Thread-safe in-memory repository; data resets on application restart."""
from threading import Lock

from app.schemas import RouteCreate, RouteRead


class RouteRepository:
    def __init__(self):
        self._lock = Lock()
        self._routes: dict[int, RouteRead] = {}
        self._next_id = 1

    def list(self) -> list[RouteRead]:
        with self._lock:
            return [self._routes[key] for key in sorted(self._routes)]

    def get(self, route_id: int) -> RouteRead | None:
        with self._lock:
            return self._routes.get(route_id)

    def create(self, data: RouteCreate) -> RouteRead:
        with self._lock:
            route = RouteRead(id=self._next_id, **data.model_dump())
            self._routes[route.id] = route
            self._next_id += 1
            return route

    def delete(self, route_id: int) -> RouteRead | None:
        with self._lock:
            return self._routes.pop(route_id, None)
