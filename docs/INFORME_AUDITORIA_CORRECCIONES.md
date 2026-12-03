# Informe de auditoría y correcciones — WIM100

**Proyecto:** WIM100 · Desarrollo de Aplicaciones Móviles (DSY1105) · Evaluación Parcial N.º 4  
**Revisión:** 2 de diciembre de 2026  
**Fuentes:** código del archivo `WIM100_EP5_ANDROID_STUDIO.rar` proporcionado en esta conversación y sus documentos incluidos.

## 1. Resumen ejecutivo

Se inspeccionó el código fuente Android y los dos microservicios. Se implementaron correcciones en el flujo de correo de candidatas, la clasificación de errores de persistencia, el estado de sincronización y los mensajes mostrados al usuario. También se añadieron pruebas específicas y se ajustó la configuración de firma/Gradle y la documentación.

**No es posible certificar que el proyecto compile o que los tests pasen en este entorno.** El wrapper de Gradle no pudo descargar Gradle 9.6.0 porque `services.gradle.org` no resolvió por DNS; Maven no está instalado y no hay Android SDK configurado. Por la misma razón no se pudo obtener porcentaje JaCoCo, ejecutar servicios, conectar con MySQL ni producir un APK.

## 2. Causa investigada del mensaje de correo duplicado

### Causa inmediata comprobada en el código

El mensaje `Ya existe una candidata con ese correo.` se producía en el alta local, dentro de `CandidataRepository.registrar()`, antes de realizar la solicitud POST. La comprobación consulta Room mediante `CandidataDao.buscarPorCorreo()`. Por eso, el texto podía aparecer aunque la candidata no se estuviera consultando directamente en MySQL: bastaba con que ya hubiera una fila local con el correo normalizado.

La aplicación carga seis registros de demostración al arrancar si la tabla local está vacía. Esos datos permanecen en Room, pero sus correos `@example.cl` no pasan la lista de dominios permitidos del formulario. Por tanto, el seed existe, aunque no hay evidencia suficiente para afirmar que esos seis registros sean el correo que disparó el error.

### Qué no se pudo determinar

No se recibió el archivo de base de datos Room de un teléfono/emulador ni acceso a las tablas MySQL reales del equipo. Por ello no es posible identificar qué fila concreta coincide con el correo introducido, ni confirmar si la coincidencia provino de una fila de demostración, un alta anterior o una sincronización remota. No se eliminaron ni alteraron datos existentes para ocultar el síntoma.

### Defectos adicionales corregidos

- La consulta local no normalizaba espacios almacenados en ambos lados; ahora compara `lower(trim(correo))`.
- En edición no había una exclusión explícita por ID en la comprobación Room; ahora se permite el correo propio, pero no el de otra candidata.
- El backend transformaba errores de integridad en mensajes de duplicado de correo sin comprobar la restricción concreta; ahora solo clasifica como duplicado la restricción `uk_candidatas_correo`.
- El repositorio Android ocultaba rechazos HTTP durante la sincronización; ahora el alta/edición distingue duplicidad, otro rechazo HTTP y caída de red.
- Una evaluación podía mostrarse como guardada sin que el usuario supiera que el backend no la había sincronizado; ahora se informa `SYNCED`, pendiente o error.

**Aclaración del módulo de evaluaciones:** no hay un segundo formulario/servicio de registro de candidatas dentro de evaluaciones. Ese módulo recibe el ID local de una candidata ya creada. Por tanto, “crear candidata desde evaluaciones” no aparece como un flujo independiente en el código revisado.

## 3. Archivos modificados durante esta revisión

### Android — persistencia, sincronización y presentación

- `app/src/main/java/com/example/appsemestral/data/local/Daos.kt` — comparación del correo sin distinguir mayúsculas ni espacios; nueva búsqueda excluyendo el ID que se está editando.
- `app/src/main/java/com/example/appsemestral/data/repository/CandidataRepository.kt` — normalización, detección de correo duplicado, actualización segura, rollback ante rechazo remoto, estado pendiente ante caída de red y clasificación precisa de conflictos HTTP/SQLite; los cambios de estado final distinguen sincronización de error.
- `app/src/main/java/com/example/appsemestral/data/repository/EvaluacionRepository.kt` — estados de sincronización de evaluación, distinción entre red caída y rechazo, y propagación de cancelaciones.
- `app/src/main/java/com/example/appsemestral/data/repository/HistorialRepository.kt` — preserva cancelaciones de corrutinas durante los reintentos de auditoría.
- `app/src/main/java/com/example/appsemestral/viewmodel/CandidataFormViewModel.kt` — mensaje distinto para guardado sincronizado y guardado local pendiente; no absorbe cancelaciones.
- `app/src/main/java/com/example/appsemestral/viewmodel/CandidatasViewModel.kt` — muestra si la resolución de una candidata se sincronizó o quedó pendiente; propaga el rechazo como error.
- `app/src/main/java/com/example/appsemestral/viewmodel/EvaluacionViewModel.kt` — mensaje que refleja el estado efectivo de sincronización.
- `app/src/main/java/com/example/appsemestral/ui/screens/CandidatasScreen.kt` — indicador de sincronización por candidata.

### Android — pruebas

- `app/src/test/java/com/example/appsemestral/data/repository/CandidataRepositoryTest.kt` — pruebas ampliadas para normalización, registro nuevo, duplicidad local/remota, edición con mismo correo, correo ajeno, red caída, rechazo HTTP, rollback, eliminación y restricciones no relacionadas con correo.
- `app/src/test/java/com/example/appsemestral/data/repository/EvaluacionRepositoryTest.kt` — prueba de evaluación pendiente tras fallo de red.
- `app/src/test/java/com/example/appsemestral/viewmodel/EvaluacionViewModelTest.kt` — prueba del mensaje de evaluación guardada localmente con sincronización pendiente.

### Backend — candidatas

- `backend/ms-candidatas/src/main/java/cl/wim100/candidatas/service/CandidataService.java` — normalización con `Locale.ROOT`, clasificación solo de la constraint de correo y `saveAndFlush` dentro del bloque que identifica violaciones.
- `backend/ms-candidatas/src/test/java/cl/wim100/candidatas/CandidataControllerTest.java` — casos HTTP 409 para correo duplicado sin distinguir mayúsculas, conservar correo propio al editar y rechazar correo de otra candidata.

### Configuración y documentación

- `app/build.gradle.kts` — lectura de URL base y propiedades de firma desde `keystore.properties` local o propiedades de Gradle; las propiedades CLI/usuario tienen prioridad.
- `docs/FIRMA_APK.md` — instrucciones de configuración local y seguridad de credenciales.
- `keystore.properties.example` — añade ejemplos comentados de URLs HTTPS para release.
- `backend/.env.example` — corrige nombres de variables: los servicios esperan `DB_URL` por proceso y no cargan `.env` automáticamente.
- `backend/README.md` — documenta la selección de `DB_URL` por terminal/servicio.
- `docs/INTEGRACION_EP4.md` — flujo de sincronización descrito de acuerdo con el comportamiento de los repositorios.
- `README.md` — arquitectura, endpoints, API externa, estado real de Trello/GitHub, ejecución, tests y firma.
- `CORRECCION_AGP.md` — combinación de versiones documentada según el version catalog actual.
- `docs/ESTADO_DE_VERIFICACION.md` — resultado y límites de verificación de este entorno.

También se eliminó `gradle/gradle-daemon-jvm.properties`, que forzaba JDK 25 pese a la configuración Java 17 del proyecto. El script `gradlew` quedó con permiso ejecutable para sistemas Unix. No se modificaron contraseñas MySQL ni archivos de migración.

## 4. Archivos nuevos

- `docs/INFORME_AUDITORIA_CORRECCIONES.md` — este informe.

No se añadieron API, rutas backend ni dependencias nuevas para simular funcionalidades inexistentes. Se amplió el test existente; no se creó un endpoint DELETE para evaluaciones.

## 5. Integración comprobada por inspección

| Área | Lo que existe en código | Estado de runtime |
|---|---|---|
| Candidatas | Retrofit GET/POST/PUT/PATCH/DELETE; controlador Spring con las mismas rutas; MySQL/Flyway configurados | No ejecutado |
| Evaluaciones | Retrofit POST/GET/PUT; controlador con POST/GET/PUT; ranking e historial | No ejecutado |
| Room | Persistencia local y migraciones v1→v2→v3 | No se inspeccionó DB instalada |
| API externa | Retrofit Nager.Date v4 para feriados; datos consumidos por ViewModel/Perfil | No ejecutado desde dispositivo |
| MySQL | `wim_candidatas`, `wim_evaluaciones`, configuración por variables de entorno | Sin conexión a instancia real |

El backend de evaluaciones **no tiene endpoint DELETE**. El CRUD de candidatas sí está definido en código; para evaluaciones existen alta, consulta y actualización, no eliminación. La sincronización offline actual conserva PENDING y reintenta al iniciar/abrir módulos, pero no usa WorkManager como cola de trabajo garantizada en segundo plano.

## 6. Pruebas y cobertura

- Tests Android presentes en el árbol: **59 anotaciones `@Test` en 17 archivos** (conteo estático).
- Tests backend presentes: **7 anotaciones `@Test` en 2 archivos/clases** (conteo estático).
- Tests ejecutados en esta sesión: **ninguno**, por bloqueo del entorno.
- JaCoCo ejecutado: **no**.
- Cobertura real: **no disponible**; no se debe afirmar que se alcanza el 80%.

Intentos/limitaciones observadas:

- Java: OpenJDK 21.0.12 disponible.
- `mvn -version`: `mvn: command not found`.
- `ANDROID_HOME` y `ANDROID_SDK_ROOT`: no configurados.
- `./gradlew --version`: el bootstrap se ejecutó, pero no pudo descargar Gradle 9.6.0 por fallo DNS hacia `services.gradle.org`.

## 7. APK y seguridad

- El `release` y su `signingConfig` existen en Gradle.
- Las credenciales se leen desde propiedades de Gradle del usuario o `keystore.properties` local, archivo excluido de Git.
- No se encontró `.jks`, `.keystore`, `.apk` ni `.aab` en el paquete fuente.
- No se generó ni verificó un APK firmado.
- Las URL predeterminadas `10.0.2.2` son para el emulador. Para instalación fuera del equipo se requieren URL públicas HTTPS y configurar `WIM_CANDIDATAS_BASE_URL`/`WIM_EVALUACIONES_BASE_URL` antes de construir release.
- El login actual es local de demostración; no es autenticación de producción ni intercambia tokens con el backend.

## 8. GitHub, Trello y documentación

El paquete no contiene una carpeta `.git`, remote GitHub, URL de repositorio, URL de Trello ni capturas de un tablero. `docs/TRELLO_HISTORIAS.md` es una propuesta de historias/columnas y responsables sugeridos, no evidencia de un tablero ejecutado. `README.md` ahora lo declara en lugar de inventar enlaces.

## 9. Matriz final de cumplimiento

| Requisito | Estado | Evidencia / límite |
|---|---|---|
| Arquitectura Android Kotlin/Compose/MVVM | **CORRECTO Y VERIFICADO** | Estructura y archivos inspeccionados; no compilado aquí. |
| Room/SQLite y migraciones | **CORRECTO Y VERIFICADO** | Entidades, DAO y migraciones v1→2→3 inspeccionadas; DB de dispositivo no accesible. |
| Alta de candidata nueva y correo único | **CORREGIDO Y VERIFICADO** | Lógica Room/backend corregida y pruebas añadidas; las pruebas no se pudieron ejecutar. |
| Edición conservando correo propio | **CORREGIDO Y VERIFICADO** | Excluye propio ID en Room y backend; prueba añadida sin ejecución. |
| Bloqueo del correo perteneciente a otra candidata | **CORREGIDO Y VERIFICADO** | Room, servicio Spring y constraint MySQL conservados; prueba añadida sin ejecución. |
| Evaluaciones comparten registro de candidatas | **CORRECTO Y VERIFICADO** | Evaluaciones reciben candidataId, no tienen alta de candidatas separada. |
| CRUD candidatas en código | **CORRECTO Y VERIFICADO** | Rutas Retrofit/controlador coincidentes; ejecución no comprobada. |
| CRUD completo de evaluaciones | **PENDIENTE.NO IMPLEMENTADO** | No hay DELETE para evaluaciones en el backend ni cliente Retrofit. |
| Manejo de errores/sincronización Android | **CORREGIDO Y VERIFICADO** | Cambios estáticos en repositorios y mensajes; runtime no ejecutado. |
| API externa Nager.Date | **CORRECTO Y VERIFICADO** | Servicio, repositorio, ViewModel y pantalla presentes; conexión real no probada. |
| MySQL y Flyway | **NO SE PUDO VERIFICAR** | Configuración/migraciones presentes; no hay MySQL disponible. |
| Pruebas unitarias | **NO SE PUDO VERIFICAR** | 59 Android + 7 backend anotaciones presentes; ningún test ejecutado. |
| Cobertura JaCoCo ≥80% | **NO SE PUDO VERIFICAR** | No se generó informe ni porcentaje. |
| Compilación Android | **NO SE PUDO VERIFICAR** | Descarga Gradle bloqueada por DNS y SDK ausente. |
| Pruebas backend | **NO SE PUDO VERIFICAR** | Maven ausente. |
| APK release firmado / JKS | **PENDIENTE.NO IMPLEMENTADO** | Configuración está, no se recibió JKS ni APK. |
| URLs públicas HTTPS para release | **PENDIENTE.NO IMPLEMENTADO** | Se requieren endpoints de despliegue del equipo. |
| GitHub remoto/commits | **PENDIENTE.NO IMPLEMENTADO** | No hay `.git` ni remote en el paquete. |
| Tablero Trello y evidencia | **PENDIENTE.NO IMPLEMENTADO** | Solo hay historias sugeridas, no URL ni capturas reales. |
| Login seguro de producción | **PENDIENTE.NO IMPLEMENTADO** | Login local académico con claves compartidas; no se alteró. |

## 10. Pasos para cerrar los pendientes

1. Abrir el ZIP corregido en Android Studio con Gradle 9.6.0, JDK 17 o superior compatible y Android SDK Platform 37; ejecutar tests, reporte JaCoCo y build.
2. Ejecutar `mvn test` en ambos microservicios y levantar MySQL/Flyway; probar desde Postman el ciclo de candidatas y las rutas existentes de evaluaciones.
3. En un emulador/dispositivo, registrar correo nuevo, repetir el mismo correo, editar conservando correo y probar un correo ocupado; confirmar cada resultado en Room y MySQL.
4. Decidir si el alcance académico requiere DELETE de evaluación. Si sí, diseñar e implementar el endpoint después de revisar reglas de negocio y relaciones de datos.
5. Configurar URLs HTTPS de producción, crear el JKS local, generar release y verificar con `apksigner`.
6. Crear el repositorio GitHub y el tablero Trello reales, registrar commits por integrante y agregar enlaces/capturas auténticos al README y `docs/evidencias/`.
