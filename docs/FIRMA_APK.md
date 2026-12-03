# Firma de APK y JKS — WIM 100

## 1. Crear la llave académica

Abre PowerShell en la raíz del proyecto:

```powershell
New-Item -ItemType Directory -Force .\entrega
keytool -genkeypair -v -keystore .\entrega\wim100-academico.jks -alias wim100 -keyalg RSA -keysize 2048 -validity 10000
```

`keytool` solicitará la contraseña y los datos del certificado. Usa una contraseña que el equipo pueda recordar y una llave exclusiva para esta evaluación. No reutilices una llave personal o de producción.

## 2. Configurar Gradle

Puedes usar el archivo local `keystore.properties` en la raíz del proyecto (copia `keystore.properties.example`) o `%USERPROFILE%\.gradle\gradle.properties` (archivo de Gradle del usuario). El proyecto lee ambos; las propiedades del usuario tienen prioridad. `keystore.properties` está excluido de Git. Usa rutas absolutas en el archivo global o una ruta relativa a `app/` en el archivo local:

```properties
WIM_KEYSTORE_FILE=C:/WIM100_EP5_ANDROID_STUDIO/entrega/wim100-academico.jks
WIM_KEY_ALIAS=wim100
WIM_KEYSTORE_PASSWORD=TU_CLAVE
WIM_KEY_PASSWORD=TU_CLAVE
WIM_CANDIDATAS_BASE_URL=https://TU_HOST_CANDIDATAS/
WIM_EVALUACIONES_BASE_URL=https://TU_HOST_EVALUACIONES/
```

No subas contraseñas a GitHub. El APK release debe apuntar a servicios publicados con HTTPS. Las direcciones `10.0.2.2` solo sirven para el emulador en debug.

## 3. Generar el APK firmado

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleRelease
New-Item -ItemType Directory -Force .\entrega
Copy-Item .\app\build\outputs\apk\release\app-release.apk .\entrega\WIM100-release.apk -Force
```

El APK de salida se genera en `app\build\outputs\apk\release\app-release.apk`.

## 4. Verificar firma e instalar

Con Android SDK Build Tools disponibles:

```powershell
apksigner verify --verbose --print-certs .\entrega\WIM100-release.apk
keytool -list -v -keystore .\entrega\wim100-academico.jks -alias wim100
```

Instala el APK en un dispositivo físico y prueba el flujo completo, incluyendo las conexiones a los dos servicios HTTPS. Guarda capturas reales en `docs/evidencias/`.

## Seguridad y pauta

La pauta de EP4 pide entregar APK firmado y llave JKS. Subir el JKS a un repositorio público permite que terceros tengan acceso a la clave privada. Si el docente exige ese archivo en GitHub, utiliza una llave académica desechable que no se reutilice en otros proyectos y no publiques las contraseñas. El equipo debe confirmar si el canal de AVA admite el archivo de llave en vez de un repositorio público.
