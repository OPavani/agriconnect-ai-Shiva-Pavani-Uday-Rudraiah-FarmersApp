# AgriConnect AI — API Overview (Phase 1–2)

Base URL: `/api/v1`

## Standardized Response Envelope

All responses use `ApiResponse<T>`:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2026-12-27T08:00:00Z"
}
```

Error responses:

```json
{
  "success": false,
  "message": "Validation failed",
  "error": {
    "code": "VALIDATION_ERROR",
    "details": {
      "cultivatedArea": "Allocated area exceeds remaining usable field area"
    }
  },
  "timestamp": "2026-12-27T08:00:00Z"
}
```

## Headers
- `Authorization: Bearer <accessToken>` for all authenticated routes.
- `Accept-Language: te` (default) or `en`.

## Implemented Endpoint Groups

| Group | Method & Path | Auth |
|-------|---------------|------|
| Auth | `POST /auth/send-otp`, `POST /auth/verify-otp`, `POST /auth/refresh`, `POST /auth/logout` | Public (refresh/logout accept token) |
| Users | `GET /users/me`, `PUT /users/me` | Authenticated |
| Locations | `GET /locations/districts`, `GET /locations/mandals?districtId=`, `GET /locations/villages?mandalId=` | Public / Auth |
| Farmers | `POST /farmers`, `GET /farmers/me`, `PUT /farmers/me` | `ROLE_FARMER` |
| Master Data | `GET /master/soil-types`, `GET /master/irrigation-types`, `GET /master/seasons`, `GET /master/crops`, `GET /master/crops/{cropId}/varieties`, `GET /master/crops/{cropId}/stages` | Public / Auth |
| Farms | `POST /farms`, `GET /farms`, `GET /farms/{farmId}`, `PUT /farms/{farmId}` | `ROLE_FARMER` (owner) |
| Fields | `POST /farms/{farmId}/fields`, `GET /farms/{farmId}/fields`, `GET /fields/{fieldId}`, `PUT /fields/{fieldId}` | `ROLE_FARMER` (owner) |
| Cultivations | `POST /fields/{fieldId}/cultivations`, `GET /fields/{fieldId}/cultivations`, `GET /cultivations/{fieldCropId}`, `PUT /cultivations/{fieldCropId}`, `PATCH /cultivations/{fieldCropId}/status`, `POST /cultivations/{fieldCropId}/stage-history`, `GET /cultivations/{fieldCropId}/history`, `POST /cultivations/{fieldCropId}/activities`, `POST /cultivations/{fieldCropId}/fertilizer-applications`, `POST /cultivations/{fieldCropId}/treatments` | `ROLE_FARMER` (owner) |
| Dashboard | `GET /dashboard/farmer`, `GET /dashboard/farmer/crops`, `GET /dashboard/farmer/reminders` | `ROLE_FARMER` |

Interactive Swagger UI is served at `/swagger-ui.html` and raw OpenAPI JSON at `/v3/api-docs`.
Static contract file: [`api-contracts/openapi-v1.yaml`](../../api-contracts/openapi-v1.yaml).
