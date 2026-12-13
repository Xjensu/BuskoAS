import pytest
from fastapi.testclient import TestClient

from app.main import create_app


@pytest.fixture
def client():
    with TestClient(create_app()) as test_client:
        yield test_client


BASE = "/api/v1/routes/"
PAYLOAD = {
    "name": "Test route", "origin": "A", "destination": "B", "distance_km": 12.5,
}


def test_list_routes(client):
    response = client.get(BASE)
    assert response.status_code == 200
    assert [route["id"] for route in response.json()] == [1, 2]


def test_get_route(client):
    response = client.get(BASE + "1")
    assert response.status_code == 200
    assert response.json()["id"] == 1


def test_create_route(client):
    response = client.post(BASE, json=PAYLOAD)
    assert response.status_code == 201
    route = response.json()
    assert route == {**PAYLOAD, "id": 3}
    assert response.headers["Location"] == BASE + "3"
    assert client.get(BASE + "3").json() == route
    assert len(client.get(BASE).json()) == 3


def test_delete_route(client):
    response = client.delete(BASE + "1")
    assert response.status_code == 200
    assert response.json()["id"] == 1
    assert client.get(BASE + "1").status_code == 404
    assert client.delete(BASE + "1").status_code == 404
    assert [route["id"] for route in client.get(BASE).json()] == [2]
    assert client.post(BASE, json=PAYLOAD).json()["id"] == 3


@pytest.mark.parametrize("method", ["get", "delete"])
def test_missing_route(client, method):
    response = getattr(client, method)(BASE + "999")
    assert response.status_code == 404
    assert response.json() == {"detail": "Route not found"}


@pytest.mark.parametrize("value", ["0", "-1", "abc"])
@pytest.mark.parametrize("method", ["get", "delete"])
def test_bad_id(client, method, value):
    response = getattr(client, method)(BASE + value)
    assert response.status_code == 400
    assert isinstance(response.json()["detail"], str)


@pytest.mark.parametrize("overrides", [
    {"distance_km": 0}, {"distance_km": -5}, {"distance_km": "bad"},
    {"origin": "  "}, {"destination": "a"}, {"name": ""},
    {"extra": True}, {"id": 22}, {"distance_km": "NaN"},
])
def test_invalid_create(client, overrides):
    response = client.post(BASE, json={**PAYLOAD, **overrides})
    assert response.status_code == 400
    assert isinstance(response.json()["detail"], str)
    assert len(client.get(BASE).json()) == 2


def test_missing_field(client):
    assert client.post(BASE, json={"name": "Test"}).status_code == 400


def test_malformed_json(client):
    response = client.post(BASE, content="{", headers={"Content-Type": "application/json"})
    assert response.status_code == 400


def test_docs_and_openapi(client):
    assert client.get("/docs").status_code == 200
    response = client.get("/openapi.json")
    assert response.status_code == 200
    schema = response.json()
    paths = schema["paths"]
    assert set(paths[BASE]) == {"get", "post"}
    assert set(paths[BASE + "{id}"]) == {"get", "delete"}
    assert set(paths[BASE]["get"]["responses"]) == {"200"}
    assert set(paths[BASE]["post"]["responses"]) == {"201", "400"}
    for method in ("get", "delete"):
        assert set(paths[BASE + "{id}"][method]["responses"]) == {"200", "400", "404"}
    models = schema["components"]["schemas"]
    assert models["RouteRead"]["properties"]["id"]["type"] == "integer"
    assert models["RouteCreate"]["properties"]["distance_km"]["type"] == "number"


def test_health(client):
    assert client.get("/health").json() == {"status": "ok"}
