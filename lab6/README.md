# Transport Service API — лабораторная работа №6

Микросервис REST для управления транспортными маршрутами на FastAPI.
Хранение в памяти, автоматическая документация OpenAPI, Docker Compose и CI.

## Запуск

Требуется Docker с Compose. Из корня репозитория:

```bash
docker compose up -d --build
docker compose ps
```

Swagger UI: http://localhost:8000/docs

OpenAPI JSON: http://localhost:8000/openapi.json

Проверка доступности: `curl http://localhost:8000/health`.
Остановка: `docker compose down`.
Если установлен старый Compose, используйте `docker-compose` вместо `docker compose`.

Без Docker (Python 3.11, Linux):

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements-dev.txt
python -m uvicorn app.main:app --reload
```

## DTO

Исходная UML-диаграмма не приложена. Поэтому выбрана демонстрационная
сущность Route согласно пути из задания. Для точного совпадения с прежней UML
нужно сопоставить её атрибуты с `app/schemas.py` и при необходимости изменить
репозиторий и тесты. Расстояния в начальных записях условные, не справочные.

| Поле | Тип | Ограничение |
|---|---|---|
| id | integer | положительный, генерируется сервером |
| name | string | 1–100 символов |
| origin | string | 1–100 символов |
| destination | string | 1–100 символов, отличается от origin |
| distance_km | number | конечное число больше нуля |

RouteCreate не принимает id; RouteRead содержит id. ErrorResponse содержит detail.
Хранилище запускается с двумя демонстрационными маршрутами; после перезапуска
процесса изменения теряются. Запускать с одним worker, поскольку память не общая.

## REST API

| Метод | Путь | Результаты |
|---|---|---|
| GET | `/api/v1/routes/` | 200 — список, включая пустой |
| GET | `/api/v1/routes/{id}` | 200, 400, 404 |
| POST | `/api/v1/routes/` | 201, 400 |
| DELETE | `/api/v1/routes/{id}` | 200, 400, 404 |

POST возвращает объект и заголовок Location. DELETE возвращает удалённый объект.
Для ошибочного тела запроса или некорректного id возвращается 400 вместо
стандартного 422 FastAPI; спецификация OpenAPI отражает это решение.

Пример тела POST:

```json
{
  "name": "Гомель — Речица",
  "origin": "Гомель",
  "destination": "Речица",
  "distance_km": 50.0
}
```

```bash
curl -i http://localhost:8000/api/v1/routes/
curl -i -X POST http://localhost:8000/api/v1/routes/ \
  -H 'Content-Type: application/json' \
  -d '{"name":"Test","origin":"A","destination":"B","distance_km":25}'
curl -i http://localhost:8000/api/v1/routes/3
curl -i -X DELETE http://localhost:8000/api/v1/routes/3
curl -i http://localhost:8000/api/v1/routes/3
```

ID 3 предполагает свежий запуск сервиса и первый POST. В иных случаях берите id
из результата создания.

## Проверка

```bash
python -m flake8 app tests --count --show-source --statistics
python -m pytest -q
docker build -t transport-service:test .
```

CI автоматически запускается при push в main, PR в main и вручную через Actions.
Он проверяет стиль, тесты, сборку и доступность запущенного Docker-контейнера.

## Архитектура

`app/main.py` — фабрика приложения, обработка ошибок, OpenAPI, health.
`app/schemas.py` — Pydantic DTO и правила валидации.
`app/repository.py` — потокобезопасное In-Memory-хранилище.
`app/routes.py` — HTTP-эндпоинты и внедрение репозитория.
`tests/test_routes.py` — функциональные тесты с TestClient.
