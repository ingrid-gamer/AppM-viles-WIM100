# WIM 100 — paquete de trabajo EP4 / defensa EP5

Aplicación Android en Kotlin y Jetpack Compose para gestionar candidatas y sus evaluaciones. Este paquete conserva la interfaz rosada del ZIP `WIM100_EP4_rosado_MEJORADO` y agrega la estructura completa del proyecto Android, los dos microservicios Spring Boot, la configuración de Gradle y la documentación de apoyo.

**Integrantes:** Ingrid Araya y Oliver Salinas  
**Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles

## Abrirlo en Android Studio

1. Extrae todo el ZIP en una carpeta, por ejemplo `C:\WIM100_EP5_ANDROID_STUDIO`.
2. Abre Android Studio y elige **Open**.
3. Selecciona la carpeta `WIM100_EP5_ANDROID_STUDIO` (la que contiene `settings.gradle.kts`). No abras solo `app` ni `backend`.
4. Usa **Gradle JDK 17** en `Settings > Build, Execution, Deployment > Build Tools > Gradle`.
5. Instala `Android SDK Platform 37` desde `Tools > SDK Manager` si Android Studio lo solicita.
6. Espera la sincronización de Gradle. El primer uso descarga Gradle 9.6.0 y dependencias desde sus repositorios; requiere conexión a Internet.
7. Selecciona un emulador y pulsa **Run**.

El lanzador `gradlew`/`gradlew.bat` usa un *bootstrap* pequeño y auditable, cuyo código fuente está en `tools/GradleBootstrapWrapper.java`. Descarga la distribución exacta indicada en `gradle/wrapper/gradle-wrapper.properties`, verifica su SHA-256 y después delega en Gradle. No es el JAR binario oficial del Wrapper de Gradle; por eso, si el equipo dispone de un wrapper oficial generado con `gradle wrapper`, puede sustituir este bootstrap y conservar la versión 9.6.0 fijada en las propiedades.

## Qué contiene

- `app/`: aplicación Android, pantallas Compose, ViewModels, Room, Retrofit y pruebas.
- `backend/ms-candidatas/`: microservicio REST de candidatas, puerto 8081.
- `backend/ms-evaluaciones/`: microservicio REST de evaluaciones, ranking e historial, puerto 8082.
- `backend/database/create_databases.sql`: creación de esquemas MySQL.
- `docs/`: integración, pruebas, firma APK y guía de defensa EP5.
- `entrega/`: carpeta destinada al APK y al JKS creados por el equipo.

## Arquitectura e integración

La app Android utiliza Jetpack Compose y MVVM. Los ViewModels coordinan los formularios y estados de pantalla; los repositorios conectan Room/SQLite con Retrofit. El backend está separado en dos proyectos Maven/Spring Boot: `ms-candidatas` (8081, MySQL `wim_candidatas`) y `ms-evaluaciones` (8082, MySQL `wim_evaluaciones`). La información externa de feriados se consulta con otro cliente Retrofit y no se mezcla con las tablas de candidatas o evaluaciones.

### Endpoints implementados en el código fuente

**Microservicio de candidatas (`http://localhost:8081`)**

| Operación | Método | Ruta |
|---|---|---|
| Listar | GET | `/api/candidatas` |
| Obtener por ID | GET | `/api/candidatas/{id}` |
| Registrar | POST | `/api/candidatas` |
| Actualizar | PUT | `/api/candidatas/{id}` |
| Cambiar estado | PATCH | `/api/candidatas/{id}/estado` |
| Eliminar | DELETE | `/api/candidatas/{id}` |

**Microservicio de evaluaciones (`http://localhost:8082`)**

| Operación | Método | Ruta |
|---|---|---|
| Registrar evaluación | POST | `/api/evaluaciones` |
| Obtener por ID | GET | `/api/evaluaciones/{id}` |
| Listar por candidata | GET | `/api/evaluaciones?candidataId={id}` |
| Actualizar evaluación | PUT | `/api/evaluaciones/{id}` |
| Consultar ranking | GET | `/api/resultados/ranking` |
| Consultar historial | GET | `/api/historial` |
| Registrar historial | POST | `/api/historial` |

No existe endpoint DELETE para evaluaciones en el controlador actual; la eliminación no se anuncia como una operación implementada. El historial conserva trazabilidad de acciones.

**API externa:** Nager.Date v4, `GET https://nagerholidays.com/api/v4/Holidays/CL/{year}`. El código Android la consume en `NagerDateApi` y muestra los feriados en Perfil. La ruta y el esquema JSON corresponden a la documentación pública v4: [documentación oficial](https://github.com/nager/Nager.Date/blob/main/doc/examples/rest-api.md).

**Sincronización local/remota:** las candidatas y evaluaciones se guardan en Room. Cuando el microservicio acepta la operación, Room conserva el `serverId` y marca `SYNCED`; cuando no hay conexión, el dato local permanece como pendiente; un rechazo HTTP se marca o se revierte según la operación para no presentar un alta remota fallida como exitosa. La ejecución real debe validarse en el dispositivo y contra MySQL.

## Ejecutar la solución local

### 1. Base de datos

Abre MySQL Workbench y ejecuta el archivo `backend/database/create_databases.sql`. Crea los esquemas `wim_candidatas` y `wim_evaluaciones`. Las tablas y los criterios iniciales se crean con Flyway al iniciar cada microservicio.

### 2. Microservicios Spring Boot

Instala JDK 17 y Maven 3.9 o superior. Abre dos terminales de PowerShell desde la raíz del proyecto.

**Terminal 1 — candidatas**

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="TU_CLAVE_MYSQL"
cd backend\ms-candidatas
mvn spring-boot:run
```

**Terminal 2 — evaluaciones**

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="TU_CLAVE_MYSQL"
cd backend\ms-evaluaciones
mvn spring-boot:run
```

Comprobación rápida, en otra terminal:

```powershell
Invoke-RestMethod http://localhost:8081/api/candidatas
Invoke-RestMethod http://localhost:8082/api/historial
Invoke-RestMethod http://localhost:8082/api/resultados/ranking
```

### 3. Aplicación Android

Con ambos servicios activos, ejecuta la app desde Android Studio. En emulador, las URL predeterminadas son `http://10.0.2.2:8081/` y `http://10.0.2.2:8082/`; `10.0.2.2` apunta al localhost del computador anfitrión.

Para teléfono físico en **debug**, configura las propiedades `WIM_CANDIDATAS_BASE_URL` y `WIM_EVALUACIONES_BASE_URL` con la IP LAN del computador y los puertos 8081/8082. Permite esos puertos en el firewall de Windows. Para un APK **release**, usa URLs públicas HTTPS; no uses `10.0.2.2`.

### 4. Usuarios de demostración

En el login, escribe cualquier nombre de usuario no vacío y selecciona el perfil correspondiente:

| Perfil | Contraseña |
|---|---|
| Evaluadora | `Wim100Ev` |
| Dirección | `Wim100Dir` |

Son credenciales compartidas de demostración académica, no un sistema de autenticación apto para producción. La explicación está en `docs/VALIDACION_LOGIN.md`.

## Pruebas y cobertura

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:wimJacocoReport
.\gradlew.bat :app:jacocoCoverageVerification
```

El último comando exige un mínimo de 80% de cobertura de instrucciones sobre las clases seleccionadas en `app/build.gradle.kts`. El reporte HTML queda en `app/build/reports/jacoco/wimJacocoReport/html/index.html`. **No afirmes que el 80% está logrado hasta que la tarea termine en `BUILD SUCCESSFUL` y el reporte confirme el porcentaje.**

Pruebas de cada microservicio (ejecutar dentro de su carpeta):

```powershell
mvn test
```

## Firma del APK

Sigue `docs/FIRMA_APK.md`. La llave `.jks` y el APK firmado no se generan automáticamente al extraer el ZIP: dependen de una contraseña elegida por el equipo, URLs HTTPS reales y el SDK instalado. No se incluye una llave falsa ni un APK sin firmar presentado como firmado.

## GitHub y Trello — evidencia del equipo

Este paquete no contiene un directorio `.git`, URL de repositorio GitHub ni URL/capturas de un tablero Trello. `docs/TRELLO_HISTORIAS.md` contiene historias y una distribución sugerida, pero no demuestra que el tablero exista ni que haya tareas completadas. Antes de entregar, agrega aquí la URL real del repositorio y la URL real del tablero; no sustituyas esos datos por enlaces de ejemplo.

## Defensa EP5

Lee `docs/GUIA_DEFENSA_EP5.md` y `docs/PRACTICA_DEFENSA.md`. La defensa dura 15 minutos, es individual y contempla demostrar funcionamiento, arquitectura, microservicios, API externa, persistencia, pruebas, APK, GitHub/Trello y una modificación en vivo.

## Pendientes que necesariamente debe completar el equipo

- Crear/seleccionar la base MySQL local y ejecutar el SQL.
- Ejecutar ambos microservicios y probar el CRUD completo en su propio computador.
- Ejecutar tests y verificar el 80% real de cobertura JaCoCo.
- Elegir/generar el JKS, construir y probar el APK release.
- Completar README con capturas de ejecución, APK y JKS cuando estén generados.
- Presentar el historial real de commits de cada integrante y la URL real del tablero Trello. Un ZIP no puede crear actividad histórica real ni sustituir el tablero del equipo.

El estado de verificación preciso está en `docs/ESTADO_DE_VERIFICACION.md`; el análisis del problema de correo y la lista exacta de correcciones están en `docs/INFORME_AUDITORIA_CORRECCIONES.md`.
