# Estado de verificación — WIM100 / DSY1105 EP4

Fecha de revisión del paquete: 2 de diciembre de 2026.

## Alcance inspeccionado

Se inspeccionó el código fuente Android, el version catalog y configuración Gradle, los manifiestos, la base Room y sus dos migraciones, los tres clientes Retrofit (candidatas, evaluaciones y Nager.Date), los ViewModels/repositorios, los tests Kotlin, los dos proyectos Maven/Spring Boot, DTO/controladores/servicios, propiedades de conexión, migraciones Flyway y documentación. No se tuvo acceso a una instancia MySQL real ni al archivo Room de un dispositivo.

## Hallazgos y cambios aplicados

- El flujo del formulario de candidatas realizaba la comprobación de correo contra Room antes de invocar Retrofit. Se conservó esa barrera, normalizando el correo con `trim` y minúsculas y comparándolo con `lower(trim(correo))`.
- Se añadió una búsqueda para edición que excluye el ID propio; así se conserva el correo propio y se impide tomar el de otra candidata.
- Los HTTP 409 solo se interpretan como duplicado de correo cuando el JSON del backend describe específicamente un correo existente/duplicado. Los demás conflictos se muestran como errores de integridad.
- El backend ahora distingue la restricción `uk_candidatas_correo` de otras restricciones y fuerza `saveAndFlush` para clasificar el conflicto de base de datos dentro del manejador correspondiente.
- El alta local pendiente se conserva si existe una caída de red; si el backend rechaza el alta, se revierte el registro Room recién creado. Si rechaza una edición, se restaura la fila anterior.
- La pantalla de candidatas indica el estado de sincronización. El flujo de evaluaciones también comunica si quedó sincronizado, pendiente o rechazado.
- Se añadieron pruebas para duplicidad local/remota, edición con el propio correo, correo de otra candidata, error HTTP, error de red, rollback, eliminación y rechazo 409 no relacionado con correo.
- Se ajustó la lectura local de secretos de firma y se eliminó una configuración que forzaba JDK 25, en conflicto con la configuración Java 17 del proyecto.

## Resultado de intentos de ejecución en este entorno

| Comprobación | Resultado |
|---|---|
| Java | Disponible: OpenJDK 21.0.12. |
| Maven | No disponible (`mvn: command not found`). |
| Android SDK | `ANDROID_HOME` y `ANDROID_SDK_ROOT` no están configurados. |
| Gradle wrapper | Invocado; no pudo descargar Gradle 9.6.0 porque `services.gradle.org` no se pudo resolver por DNS. |
| Tests Android | No ejecutados; dependen de Gradle/dependencias y Android tooling. |
| Tests Spring Boot | No ejecutados; Maven no está instalado. |
| JaCoCo | No se generó informe en este entorno; no hay porcentaje de cobertura medido. |
| MySQL / Flyway en runtime | No comprobados; no se dispone de servidor ni credenciales/estado de la base del equipo. |
| APK release firmado | No generado; no se recibió JKS ni credenciales de firma. |
| Instalación en emulador/teléfono | No comprobada; no se dispone de dispositivo/emulador. |

## Estado de funcionalidades

- **Aplicación Android:** las pantallas, MVVM, Room, navegación y clientes Retrofit existen en el código fuente. Compilación y ejecución en dispositivo no verificadas.
- **Candidatas:** el controlador expone GET colección, GET por ID, POST, PUT, PATCH de estado y DELETE. Los contratos del cliente Android coinciden por inspección. Runtime no verificado.
- **Evaluaciones:** el controlador expone POST, GET por ID, GET por `candidataId` y PUT; además ranking e historial GET/POST. No existe endpoint DELETE de evaluaciones en el código actual. No declarar CRUD completo para este recurso.
- **API externa:** existe cliente Retrofit Nager.Date v4 y el ViewModel/pantalla Perfil manejan carga/error y visualización. No se pudo comprobar una respuesta real de red desde el dispositivo.
- **Room:** hay migraciones v1→v2 y v2→v3; se conservan, sin migración destructiva. No se inspeccionó una base Room instalada.
- **MySQL:** los archivos de configuración apuntan a `wim_candidatas` y `wim_evaluaciones`; Flyway tiene una migración de candidatas y dos de evaluaciones. No se consultaron filas, índices reales ni contraseñas de la instancia del equipo.
- **Login/roles:** el autenticador es local y académico; usa contraseñas compartidas por perfil y no valida identidades contra un backend. No es una solución de autenticación de producción.
- **Sincronización offline:** la app conserva los registros locales pendientes y ofrece reintento en apertura/inicio. No utiliza WorkManager, por lo que el reintento no es una cola garantizada en segundo plano ante cierre abrupto o periodos prolongados sin abrir la app.
- **Release:** el build type `release` y `signingConfig` están definidos; las propiedades se pueden suministrar mediante `keystore.properties` local o propiedades de Gradle. El APK requiere JKS, claves y URLs HTTPS de despliegue.
- **GitHub/Trello:** el paquete no contiene `.git`, URL de repositorio remoto ni URL/capturas de tablero Trello. La documentación incluye una propuesta de historias, no evidencia de un tablero real.

## Próximos comandos en el equipo

Desde la raíz del proyecto, con Android Studio/SDK 37, JDK compatible y conexión a Internet:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:wimJacocoReport
.\gradlew.bat :app:jacocoCoverageVerification
```

En cada microservicio, con JDK 17, Maven y MySQL iniciado:

```powershell
mvn test
mvn spring-boot:run
```

No se debe marcar el 80% de JaCoCo hasta que `jacocoCoverageVerification` pase y el reporte HTML muestre la cobertura medida.
