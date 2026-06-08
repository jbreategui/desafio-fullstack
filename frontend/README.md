# Frontend: Mantenedor de Usuarios

SPA en React + TypeScript (Vite) con Tailwind CSS que consume la API de usuarios.

## Ejecución

```bash
npm install
npm run dev
```

Disponible en http://localhost:5173 (requiere el backend corriendo en el puerto 8080).

## Scripts

| Comando | Descripción |
|---|---|
| `npm run dev` | Servidor de desarrollo |
| `npm run build` | Build de producción (`dist/`) |
| `npm run preview` | Sirve el build localmente |
| `npm run lint` | ESLint |

## Estructura

```
src/
├── components/   # ui/ (genéricos), users/ (dominio), layout/
├── context/      # Estado global de UI (toasts)
├── hooks/        # useUsers (estado + operaciones CRUD)
├── pages/        # UsersPage
├── services/     # Cliente HTTP y servicio de usuarios
├── types/        # Tipos del dominio
└── utils/        # RUT (módulo 11) y fechas
```
