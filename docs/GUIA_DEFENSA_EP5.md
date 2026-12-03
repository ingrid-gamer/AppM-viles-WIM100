# Guía de defensa individual — EP5 DSY1105 (15 minutos)

La EP5 evalúa una presentación individual del proyecto avanzado en EP4. La demostración debe ejecutarse correctamente desde el inicio. No se debe presentar como completado ningún elemento que no se haya probado.

## Preparación antes de entrar

- Android Studio abre la carpeta raíz que contiene `settings.gradle.kts`.
- Emulador iniciado (o teléfono con depuración USB); app instalada y probada.
- MySQL activo, esquemas `wim_candidatas` y `wim_evaluaciones` creados.
- `ms-candidatas` corriendo en 8081 y `ms-evaluaciones` en 8082.
- Tener lista una candidata de demostración y una evaluación completa.
- Tener abierto el resultado de `:app:testDebugUnitTest` y el HTML JaCoCo.
- APK firmado, JKS y verificación de firma disponibles, si ya fueron generados.
- GitHub con commits reales de ambos integrantes y Trello con tareas asignadas y cerradas.
- Llevar respaldo de base de datos y APK; el respaldo no sustituye la ejecución en vivo.

## Orden sugerido de 15 minutos

| Tiempo | Qué mostrar | Qué explicar |
|---|---|---|
| 0:00–1:00 | Proyecto abierto y app en emulador | Kotlin, Jetpack Compose, JDK, Gradle y dependencias principales. |
| 1:00–2:30 | Paquetes Android | MVVM: `ui` presenta; `viewmodel` administra estado; `repository` coordina datos; `data/local` usa Room; `data/remote` usa Retrofit. |
| 2:30–4:30 | Los dos microservicios | `ms-candidatas` gestiona candidatas; `ms-evaluaciones` guarda evaluaciones, puntajes y auditoría. Explicar entidades JPA, DTO, controllers, services, repositories y MySQL separado. |
| 4:30–5:30 | API externa en Perfil | Nager.Date v4 vía Retrofit: `GET /api/v4/Holidays/CL/{year}`. Distinguir API pública externa de los microservicios propios. |
| 5:30–7:00 | CRUD desde la app | Crear, consultar, editar y eliminar candidata; guardar/editar evaluación; mostrar respuesta del backend y cambio persistido. |
| 7:00–8:00 | MySQL y Room | Datos locales Room/SQLite; réplica remota en esquemas MySQL separados; mostrar IDs remotos y sincronización. |
| 8:00–9:30 | Pruebas | Ejecutar pruebas unitarias; explicar qué lógica cubre cada test, qué dependencia se mockea y qué resultado valida. Mostrar porcentaje real JaCoCo. |
| 9:30–10:30 | APK y JKS | Explicar generación de clave, configuración `WIM_KEYSTORE_*`, `assembleRelease` y verificación con `apksigner`. |
| 10:30–11:15 | GitHub y Trello | Mostrar ramas/commits propios, aportes de cada integrante, historias, responsable, estado y evidencia del tablero. |
| 11:15–14:30 | Modificación en vivo | Realizar un cambio pequeño y previamente ensayado, ejecutarlo y demostrar su efecto en app + microservicio + persistencia. |
| 14:30–15:00 | Cierre | Resumir validación final y mencionar limitaciones reales/mejoras EFT. |

## Arquitectura Android (cómo explicarla)

1. **UI / Jetpack Compose:** pantallas y componentes visuales; reciben estado y envían eventos.
2. **ViewModel:** mantiene `StateFlow`, valida acciones de pantalla y coordina casos de uso.
3. **Repository:** decide cómo leer/escribir datos locales y remotos; evita que una pantalla conozca Retrofit o SQL.
4. **Room / DAO / Entity:** persistencia local y consultas SQLite.
5. **Retrofit / DTO / Mapper:** llamadas HTTP y conversión entre objetos remotos y entidades locales.
6. **AppContainer:** composición manual de dependencias; crea la base, APIs, repositorios y factoría de ViewModels.

La app usa una estrategia local-first: guarda datos en Room y trata de sincronizarlos con el backend; `serverId` enlaza el registro local con el remoto y `syncStatus` representa su estado de sincronización.

## Microservicios y endpoints principales

### `ms-candidatas` — `http://localhost:8081`

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/candidatas` | Listar candidatas |
| GET | `/api/candidatas/{id}` | Consultar detalle |
| POST | `/api/candidatas` | Crear candidata |
| PUT | `/api/candidatas/{id}` | Actualizar datos |
| PATCH | `/api/candidatas/{id}/estado` | Cambiar estado |
| DELETE | `/api/candidatas/{id}` | Eliminar |

Entidades relevantes: `Candidata` y `EstadoCandidata`. `CandidataController` recibe HTTP, `CandidataService` aplica reglas de negocio y `CandidataJpaRepository` persiste con JPA/MySQL. Flyway gestiona el esquema.

### `ms-evaluaciones` — `http://localhost:8082`

| Método | Endpoint | Función |
|---|---|---|
| POST | `/api/evaluaciones` | Crear evaluación |
| GET | `/api/evaluaciones/{id}` | Obtener evaluación |
| GET | `/api/evaluaciones?candidataId={id}` | Listar por candidata |
| PUT | `/api/evaluaciones/{id}` | Actualizar evaluación existente |
| GET | `/api/resultados/ranking` | Consultar ranking |
| GET | `/api/historial` | Consultar auditoría |
| POST | `/api/historial` | Registrar evento |

Entidades relevantes: `Evaluacion`, `PuntajeCriterio`, `Criterio` y `RegistroHistorial`. Los pesos son 25%, 25%, 20%, 15% y 15%. Las evaluaciones se identifican por candidata y evaluadora para evitar duplicados.

## API externa vs. microservicio propio

- **Nager.Date:** servicio de un tercero, se consulta por HTTPS y la app solo consume datos de feriados; no administra datos de WIM 100.
- **Microservicios propios:** backend desarrollado por el equipo, con reglas del dominio, endpoints propios, escritura/lectura MySQL y contratos DTO definidos para la aplicación.
- Ambas integraciones pueden usar Retrofit, pero eso no convierte a la API externa en un microservicio propio.

## Pruebas: qué explicar

- `CandidataValidatorTest`, `EvaluacionValidatorTest`: reglas puras y límites de entrada.
- `CalculadoraPuntajeTest`, `ComparadorEvaluacionTest`: cálculo ponderado y comparación de ediciones.
- `AutenticadorLocalTest`: reglas de acceso de los perfiles de demostración.
- Tests de `Repository`/`ViewModel`: coordinación de datos y estado de pantalla; dependencias externas se sustituyen con MockK/fakes cuando corresponde.
- Tests de backend: contrato HTTP/controlador, validaciones y respuestas del servicio.

**Importante:** mostrar el resultado real, no solo archivos `Test.kt`. La pauta EP4 fija 80% de lógica. Ejecuta `:app:jacocoCoverageVerification` y usa el reporte HTML para decir el porcentaje medido.

## Modificación en vivo (preparación)

La pauta da un peso alto a la modificación funcional. No conviene improvisar una refactorización grande. Lleva preparada una mejora pequeña, que comprendas y puedas completar en menos de cuatro minutos. Debe dejar evidencia visible en tres puntos: app móvil, microservicio y persistencia.

Una opción de práctica es ajustar una regla de negocio en `backend/ms-candidatas/.../CandidataService.java`, probar el endpoint `PATCH /api/candidatas/{id}/estado`, comprobar la respuesta HTTP y revisar el estado almacenado en MySQL. Para que demuestre integración completa, también debes comprobar cómo la app maneja el resultado de la petición y el estado de sincronización local. No basta con editar Java: reinicia el servicio, ejecuta la acción desde la app y verifica el dato remoto.

Otra opción es modificar una regla de cálculo/validación que exista tanto en Kotlin como en Spring Boot, agregar o ajustar una prueba unitaria en cada lado, guardar un nuevo registro de evaluación y mostrar el resultado persistido. Mantén la misma regla en ambas capas para que no existan resultados distintos.

Antes de la defensa, ensaya exactamente la modificación que elegirás, guarda el código original en Git y comprueba que puedes volver al estado inicial. No uses una base con datos importantes.

## Preguntas frecuentes que pueden hacerte

- **¿Por qué MVVM?** Separa la interfaz de la lógica de estado y permite probar ViewModels sin interactuar directamente con la UI.
- **¿Por qué Repository?** Aísla la fuente de datos y coordina Room con servicios remotos.
- **¿Por qué dos microservicios?** Candidatas y evaluaciones tienen responsabilidades y bases separadas; no se comparte una FK entre bases distintas.
- **¿Qué es DTO?** Objeto que define lo que el endpoint recibe o responde, sin exponer directamente la entidad JPA.
- **¿Qué diferencia hay entre Entity y DTO?** Entity representa persistencia; DTO representa el contrato HTTP.
- **¿Qué hace Retrofit?** Genera el cliente HTTP a partir de interfaces anotadas.
- **¿Qué hace Room?** Persistencia local SQLite y observación de consultas mediante Flow.
- **¿Qué hace Flyway?** Ejecuta migraciones versionadas del esquema de cada microservicio.
- **¿Qué se mockea?** Las dependencias externas de una unidad para verificar la lógica aislada; no se mockea el comportamiento que el test pretende validar.
- **¿Cómo se verifica la firma?** `apksigner verify --verbose --print-certs` y `keytool -list -v` sobre el JKS.
- **¿Qué falta para producción?** Autenticación/autorización de backend, transporte HTTPS, protección de datos personales, gestión segura de secretos, estrategia de reintentos fiable y pruebas de integración/de despliegue.
