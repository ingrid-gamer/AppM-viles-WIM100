# Payloads JSON de referencia — EP4

## ms-candidatas — POST /api/candidatas

```json
{
  "nombre": "Ana Pérez",
  "correo": "ana@example.com",
  "telefono": "+56912345678",
  "area": "Tecnología",
  "aniosExperiencia": 4,
  "resumen": "Experiencia en desarrollo de software y coordinación de equipos.",
  "linkedin": "https://www.linkedin.com/in/ana-perez",
  "estado": "Postulada",
  "registradaPor": "Ingrid Araya"
}
```

## ms-candidatas — PATCH /api/candidatas/1/estado

```json
{ "estado": "Seleccionada" }
```

Valores válidos: `Postulada`, `EnEvaluacion`, `Evaluada`, `Seleccionada`, `NoSeleccionada`.

## ms-evaluaciones — POST /api/evaluaciones

```json
{
  "candidataId": 1,
  "evaluadoraClave": "ingrid-araya",
  "evaluadoraNombre": "Ingrid Araya",
  "observacionGeneral": "La candidata demuestra experiencia, liderazgo y potencial para el cargo.",
  "puntajes": [
    { "criterioId": 1, "puntaje": 4, "observacion": "Buen dominio técnico" },
    { "criterioId": 2, "puntaje": 4, "observacion": "Lidera iniciativas" },
    { "criterioId": 3, "puntaje": 3, "observacion": "Impacto positivo" },
    { "criterioId": 4, "puntaje": 4, "observacion": "Propone mejoras" },
    { "criterioId": 5, "puntaje": 5, "observacion": "Alto potencial" }
  ]
}
```

Para editar, enviar el mismo esquema a `PUT /api/evaluaciones/{id}` conservando `candidataId` y `evaluadoraClave`.

## Historial — POST /api/historial

```json
{
  "usuario": "Ingrid Araya",
  "accion": "LOGIN",
  "detalle": "Inicio de sesión con perfil Evaluadora."
}
```

La API externa Nager.Date se consulta con `GET https://nagerholidays.com/api/v4/Holidays/CL/2026`.
