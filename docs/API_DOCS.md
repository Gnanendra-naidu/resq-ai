# RESQ AI Backend REST API Reference

Base URL: `http://localhost:4000/api`

| Method | Endpoint | Auth / Role | Description |
|---|---|---|---|
| `GET` | `/health` | Public | Server, SQLite, AI (`GEMINI_API_KEY`), and Weather config status |
| `POST` | `/auth/register` | Public | Register `CITIZEN`, `VOLUNTEER`, or `SUPPLIER` (scrypt password hash) |
| `POST` | `/auth/login` | Public | Authenticate user and receive HMAC-signed Bearer token |
| `GET` | `/hubs` | Public | List emergency relief centers and coordinates |
| `GET` | `/inventory` | Public | List hub supply inventory |
| `PATCH` | `/inventory/:id` | `SUPPLIER`, `RELIEF_ADMIN`, `SUPER_ADMIN` | Update stock quantity |
| `GET` | `/requests` | Authenticated | List supply requests |
| `POST` | `/requests` | Authenticated | Create supply request with AI Supply/Route staging |
| `POST` | `/requests/:id/approve` | `RELIEF_ADMIN`, `SUPER_ADMIN` | Approve dispatch, decrement inventory, create delivery |
| `GET` | `/deliveries` | Authenticated | List active & completed deliveries |
| `POST` | `/sos` | Authenticated | Idempotent SOS submission (`idempotencyKey`) |
| `POST` | `/assistant/query` | Authenticated | Online AI query (uses `GEMINI_API_KEY` if set, else rule safety reply) |
| `GET` | `/hostel-maps` | Public | List admin-verified hostel safety maps |
| `POST` | `/hostel-maps` | `RELIEF_ADMIN`, `SUPER_ADMIN` | Add verified hostel building floor/exit map |
| `POST` | `/sync` | Authenticated | Idempotent offline sync record reconciliation |
| `GET` | `/weather` | Public | Weather telemetry (`DEMO` unless `OPENWEATHER_API_KEY` configured) |
