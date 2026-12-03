# WIM 100 — Historias de usuario y propuesta de commits

Las historias sirven como tablero inicial para dividir el trabajo entre dos integrantes. Ajustar responsables y estados de Trello al equipo real. Las capas nombradas se refieren a `ui`, `viewmodel`, `domain`, `data` y `nativo`.

## HU01 — Ingresar con un perfil y validar el acceso
**Como** integrante del proceso WIM 100, **quiero** elegir Evaluadora o Dirección e ingresar con la contraseña correspondiente o biometría/PIN, **para** acceder a las funciones del perfil seleccionado.

- **Criterios de aceptación:** el selector de perfil está visible; se acepta cualquier nombre de usuario no vacío de hasta 60 caracteres; `Wim100Ev` valida Evaluadora y `Wim100Dir` valida Dirección; campos vacíos y claves equivocadas muestran errores visuales; la biometría/PIN permite continuar sin contraseña solo después del éxito de `BiometricPrompt`; los intentos, inicios y cierres se registran en la bitácora.
- **Capas/archivos:** `domain/auth/AutenticadorLocal.kt`, `ui/screens/LoginScreen.kt`, `ui/navigation/WimApp.kt`, `viewmodel/SesionViewModel.kt`, `nativo/BiometricHelper.kt`, `data/repository/HistorialRepository.kt`, `docs/VALIDACION_LOGIN.md`.
- **Responsable sugerido:** Integrante 1.
- **Commit sugerido:** `feat(auth): validar credenciales y restringir permisos por rol`

## HU02 — Registrar una candidata
**Como** evaluadora, **quiero** crear un perfil con antecedentes profesionales y CV, **para** centralizar su postulación.

- **Criterios de aceptación:** se validan nombre, correo único, teléfono chileno, área, años, resumen, LinkedIn y PDF de hasta 5 MB; el formulario muestra errores junto al campo; los datos se guardan en Room y se registra el evento.
- **Capas/archivos:** `ui/screens/CandidataFormScreen.kt`, `ui/components/Componentes.kt`, `viewmodel/CandidataFormViewModel.kt`, `domain/validation/CandidataValidator.kt`, `data/repository/CandidataRepository.kt`, `data/local/Daos.kt`.
- **Responsable sugerido:** Integrante 1.
- **Commit sugerido:** `feat(candidatas): agregar formulario validado y persistencia Room`

## HU03 — Explorar candidatas
**Como** usuaria, **quiero** buscar por nombre, correo o área y filtrar por estado, **para** encontrar rápidamente una candidatura.

- **Criterios de aceptación:** se muestra la lista reactiva desde Room; búsqueda y filtro trabajan al mismo tiempo; cada fila abre el detalle; las filas animan los cambios de posición.
- **Capas/archivos:** `ui/screens/CandidatasScreen.kt`, `viewmodel/CandidatasViewModel.kt`, `data/repository/CandidataRepository.kt`, `data/local/Daos.kt`.
- **Responsable sugerido:** Integrante 1.
- **Commit sugerido:** `feat(candidatas): agregar búsqueda y filtro por estado`

## HU04 — Consultar antecedentes y CV
**Como** evaluadora o integrante de Dirección, **quiero** consultar datos profesionales, LinkedIn y el PDF, **para** revisar los antecedentes sin buscar archivos externos.

- **Criterios de aceptación:** el detalle muestra información de contacto y resumen; permite abrir el perfil público de LinkedIn; permite renderizar el CV en un diálogo y compartirlo con una URI segura.
- **Capas/archivos:** `ui/screens/DetalleCandidataScreen.kt`, `ui/components/Componentes.kt`, `nativo/ArchivoHelper.kt`, `nativo/ShareHelper.kt`, `app/src/main/res/xml/file_paths.xml`.
- **Responsable sugerido:** Integrante 2.
- **Commit sugerido:** `feat(cv): visualizar y compartir currículums PDF`

## HU05 — Evaluar con matriz ponderada
**Como** evaluadora, **quiero** puntuar cinco criterios y dejar justificaciones, **para** obtener un resultado comparable entre candidatas.

- **Criterios de aceptación:** cada criterio acepta una nota 1–5; peso total del programa es 100%; puntaje se actualiza en vivo; las notas 1 y 2 necesitan justificación; observación general entre 20 y 400 caracteres; se registra una notificación al guardar.
- **Capas/archivos:** `ui/screens/EvaluacionScreen.kt`, `viewmodel/EvaluacionViewModel.kt`, `domain/calculation/CalculadoraPuntaje.kt`, `domain/validation/EvaluacionValidator.kt`, `data/repository/EvaluacionRepository.kt`, `nativo/NotificacionHelper.kt`.
- **Responsable sugerido:** Integrante 2.
- **Commit sugerido:** `feat(evaluacion): calcular puntaje ponderado y validar notas`

## HU06 — Impedir evaluaciones duplicadas
**Como** responsable del concurso, **quiero** que una evaluadora no califique dos veces a la misma candidata, **para** evitar sesgos y doble contabilización.

- **Criterios de aceptación:** el repositorio comprueba duplicados; el índice único `(candidataId, evaluadoraClave)` sirve de segunda barrera; el guardado es transaccional; un intento duplicado queda registrado aunque se revierta la operación.
- **Capas/archivos:** `data/local/Entities.kt`, `data/local/Daos.kt`, `data/repository/EvaluacionRepository.kt`, `data/repository/HistorialRepository.kt`.
- **Responsable sugerido:** Integrante 2.
- **Commit sugerido:** `fix(evaluacion): bloquear duplicados y auditar intentos`

## HU07 — Revisar ranking consolidado
**Como** integrante de Dirección, **quiero** consultar candidatas y puntajes ordenados, **para** comparar resultados antes de tomar una decisión.

- **Criterios de aceptación:** el ranking se alimenta de datos persistidos; muestra puntaje y categoría; las barras presentan animación de carga; puede compartirse el resumen de ranking.
- **Capas/archivos:** `ui/screens/ResultadosScreen.kt`, `viewmodel/ResultadosViewModel.kt`, `data/repository/EvaluacionRepository.kt`, `data/repository/CandidataRepository.kt`, `nativo/ShareHelper.kt`.
- **Responsable sugerido:** Integrante 1.
- **Commit sugerido:** `feat(ranking): mostrar resultados ordenados y compartir resumen`

## HU08 — Resolver la selección final
**Como** integrante de Dirección, **quiero** cambiar el estado final de una candidata a Seleccionada o No seleccionada, **para** formalizar la decisión del proceso.

- **Criterios de aceptación:** las opciones aparecen al rol Dirección; el estado se persiste; cada resolución queda en historial; Evaluadora no ve controles de decisión.
- **Capas/archivos:** `ui/screens/DetalleCandidataScreen.kt`, `viewmodel/CandidatasViewModel.kt`, `data/repository/CandidataRepository.kt`, `domain/model/Models.kt`.
- **Responsable sugerido:** Integrante 1.
- **Commit sugerido:** `feat(direccion): guardar resolución final de candidatas`

## HU09 — Auditar acciones del proceso
**Como** responsable de trazabilidad, **quiero** revisar acciones de acceso, evaluación y resolución, **para** entender quién realizó cada operación y cuándo.

- **Criterios de aceptación:** el historial ordena los eventos por fecha; tiene búsqueda; no usa claves foráneas hacia las tablas operativas; quedan registrados accesos, cierres, alta de candidatura, evaluación, resolución e intentos duplicados.
- **Capas/archivos:** `ui/screens/HistorialScreen.kt`, `viewmodel/HistorialViewModel.kt`, `data/local/Entities.kt`, `data/local/Daos.kt`, `data/repository/HistorialRepository.kt`.
- **Responsable sugerido:** Integrante 2.
- **Commit sugerido:** `feat(auditoria): registrar y consultar historial de acciones`

## HU10 — Comprobar permisos y ejecutar pruebas
**Como** integrante del equipo, **quiero** comprobar permisos nativos y tests, **para** demostrar que las funciones esenciales se pueden verificar antes de la entrega.

- **Criterios de aceptación:** Perfil informa disponibilidad de biometría/notificaciones; existe acceso a Ajustes; los tests cubren límites correctos e incorrectos; README relaciona los requisitos con el código; la defensa en vivo está documentada.
- **Capas/archivos:** `ui/screens/PerfilScreen.kt`, `nativo/BiometricHelper.kt`, `nativo/NotificacionHelper.kt`, `app/src/test/`, `README.md`, `docs/PRACTICA_DEFENSA.md`.
- **Responsable sugerido:** ambas integrantes.
- **Commit sugerido:** `test(docs): cubrir lógica de dominio y documentar defensa`


---

# Evaluación Parcial 4 — DSY1105

## Tablero sugerido

Listas: `Backlog EP4` → `Por hacer` → `En progreso` → `En revisión` → `Hecho`. Cada tarjeta debe tener responsable, criterios de aceptación, evidencia y enlace al PR/commit. No marcar como terminada hasta ejecutar la prueba correspondiente.

| ID | Tarjeta | Responsable | Criterio de aceptación |
|---|---|---|---|
| EP4-01 | Crear esquema MySQL y ms-candidatas | Ingrid Araya | Flyway inicia y CRUD GET/POST/PUT/PATCH/DELETE responde correctamente |
| EP4-02 | Crear ms-evaluaciones, puntajes y criterios | Oliver Salinas | Guarda cinco criterios, calcula promedio ponderado y mantiene ID al editar |
| EP4-03 | DTO, validaciones y manejo global de errores | Ingrid Araya | Errores 400/404/409/500 con JSON uniforme |
| EP4-04 | Historial y ranking en ms-evaluaciones | Oliver Salinas | GET ranking e historial y POST auditoría funcionan |
| EP4-05 | Cliente Retrofit para ms-candidatas | Ingrid Araya | Android puede crear, listar, consultar, actualizar estado y eliminar |
| EP4-06 | Cliente Retrofit para ms-evaluaciones | Oliver Salinas | Android puede crear/editar evaluación, consultar detalle, ranking e historial |
| EP4-07 | Room v2→v3 y estado de sincronización | Ingrid Araya | Migración conserva datos y registra serverId/estado de sincronización |
| EP4-08 | API externa Nager.Date en Perfil | Oliver Salinas | Tarjeta muestra feriados y estados de carga/error sin bloquear la app |
| EP4-09 | Pruebas ViewModels y repositorios | Ingrid Araya | Tests automatizados reproducibles para los ViewModels y repositorios asignados |
| EP4-10 | Pruebas backend y validación de CRUD | Oliver Salinas | Tests de integración backend pasan en H2 y MySQL local se valida manualmente |
| EP4-11 | JaCoCo y revisión de cobertura | Ingrid Araya | Reporte HTML generado y umbral ≥80% demostrado con evidencia real |
| EP4-12 | Firma de APK y documentación release | Oliver Salinas | APK release se instala y firma se verifica con apksigner |
| EP4-13 | README, capturas y checklist final | Ambos | Seis apartados obligatorios completos y evidencias enlazadas |
| EP4-14 | Revisión cruzada y cierre Trello | Ambos | App y dos servicios se ejecutan desde cero sin errores bloqueantes |

## Plan sugerido de commits técnicos

### Ingrid Araya — app y ms-candidatas

1. `feat(ms-candidatas): create Spring Boot service and Flyway schema`
2. `feat(ms-candidatas): implement candidate CRUD and validation`
3. `feat(android): add Retrofit candidate API and DTO mapping`
4. `feat(room): add remote IDs and sync status migration v2-v3`
5. `feat(repository): synchronize candidate CRUD with local Room cache`
6. `test(android): cover candidate ViewModel and repository flows`
7. `test(coverage): configure JaCoCo report and review logical coverage`

### Oliver Salinas — app y ms-evaluaciones

1. `feat(ms-evaluaciones): add evaluation entities and criteria migration`
2. `feat(ms-evaluaciones): implement evaluation create-update and duplicate guard`
3. `feat(ms-evaluaciones): add ranking and audit history endpoints`
4. `feat(android): add Retrofit evaluation and audit APIs`
5. `feat(api): integrate Nager.Date v4 holidays into profile screen`
6. `test(backend): add evaluation and audit integration tests`
7. `build(release): configure signed APK build and release instructions`

### Commits conjuntos

- `docs(ep4): update README endpoints and run instructions`
- `docs(trello): record EP4 task owners and evidence`
- `test(ep4): verify app plus both microservices end-to-end`
- `chore(release): prepare final EP4 source and evidence package`

**Regla de colaboración:** ambos integrantes deben realizar commits propios en los repositorios móvil y backend. No se deben crear commits ficticios ni dividir commits de una persona para aparentar participación. Registrar las tareas reales en Trello y asociarlas a PR o commits verificables.
