# Instrucciones de Ejecución

Mantenedor de usuarios (CRUD) con:

- **Backend** (`backend/`): Java 17, Spring Boot 3.4.x, Spring Data JPA, H2 en memoria, Maven
- **Frontend** (`frontend/`): React, TypeScript, Vite, Tailwind CSS

## Opción A: Docker Compose

Requisitos: Docker 24+ con Compose v2.

```bash
docker compose up --build
```

| Servicio | URL |
|---|---|
| Aplicación web | http://localhost:3000 |
| API REST | http://localhost:8080/api/v1/users |
| Swagger UI | http://localhost:8080/swagger-ui.html |

Para detener: `Ctrl+C` y `docker compose down`.

## Opción B: Ejecución manual

Requisitos: JDK 17+, Maven 3.8+, Node.js 20+.

**Backend:**

```bash
cd backend
mvn spring-boot:run
```

**Frontend** (en otra terminal, con el backend ya corriendo):

```bash
cd frontend
npm install
npm run dev
```

La aplicación queda en http://localhost:5173.

**Tests del backend:**

```bash
cd backend
mvn test
```

## Datos de ejemplo

Al levantar el backend se ejecutan automáticamente `schema.sql` (crea la tabla `users`) y `data.sql` (inserta 25 usuarios de demostración). Como H2 es en memoria, esto ocurre en cada arranque.

## API

Documentación completa en [`openapi.yaml`](./openapi.yaml) y en Swagger UI.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/users` | Listar usuarios (paginado: `page`, `size`, `search`, `sort`) |
| GET | `/api/v1/users/{id}` | Buscar por ID |
| POST | `/api/v1/users` | Crear usuario |
| PUT | `/api/v1/users/{id}` | Actualizar usuario |
| DELETE | `/api/v1/users/{id}` | Eliminar usuario |

## Estructura

```
.
├── backend/        # API Spring Boot (controller / service / repository / entity / dto / mapper)
├── frontend/       # SPA React + TypeScript (components / hooks / context / services / pages)
├── docker-compose.yml
├── openapi.yaml
└── INSTRUCTIONS.md
```
