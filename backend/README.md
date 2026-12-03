# Backend WIM 100 — EP4

Se entregan dos aplicaciones Spring Boot independientes. Requisitos: JDK 17 y Maven 3.9+; MySQL 8.0+.

## 1. Crear bases de datos

Ejecuta `database/create_databases.sql` en MySQL Workbench. Las migraciones Flyway crean las tablas y datos iniciales al iniciar cada servicio.

## 2. Configurar credenciales

En Windows PowerShell, antes de iniciar cada servicio:

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="TU_CLAVE_MYSQL"
```

No guardes la contraseña en `application.yml` ni en Git. Ambos servicios usan la variable `DB_URL`, pero cada uno tiene una base predeterminada diferente. Para cambiarla, define `DB_URL` en la terminal correspondiente antes de ejecutar ese microservicio. El archivo `.env.example` es una referencia; Spring Boot no carga automáticamente ese archivo.

## 3. Iniciar servicios (dos terminales)

Terminal 1:

```powershell
cd backend/ms-candidatas
mvn spring-boot:run
```

Terminal 2:

```powershell
cd backend/ms-evaluaciones
mvn spring-boot:run
```

- ms-candidatas: `http://localhost:8081`
- ms-evaluaciones: `http://localhost:8082`

## 4. Pruebas

```powershell
mvn test
```

Ejecutar el comando dentro de cada carpeta de microservicio. Los tests utilizan H2; la ejecución normal utiliza MySQL.

## 5. Verificación rápida

```powershell
Invoke-RestMethod http://localhost:8081/api/candidatas
Invoke-RestMethod http://localhost:8082/api/historial
Invoke-RestMethod http://localhost:8082/api/resultados/ranking
```

## 6. Importante

`ms-evaluaciones` almacena `candidataId` como referencia lógica remota. No se configura una FK entre servicios, porque cada microservicio administra su propio esquema de datos.
