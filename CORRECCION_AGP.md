# Compatibilidad de Android Studio / Gradle

El proyecto utiliza Android Gradle Plugin **9.4.1** y Gradle **9.6.0**. La matriz oficial de Android Developers indica que AGP 9.4 requiere Gradle 9.6.0 y JDK 17; además, AGP 9.4 admite compileSdk 37.

En Android Studio, abre la carpeta raíz del proyecto y selecciona **Gradle JDK 17** en `Settings > Build, Execution, Deployment > Build Tools > Gradle`. Se eliminó `gradle/gradle-daemon-jvm.properties` porque forzaba una descarga de JDK 25, lo que contradecía la configuración/documentación del proyecto para JDK 17.

AGP 9 incorpora Kotlin integrado; por eso el proyecto no aplica `org.jetbrains.kotlin.android`. El plugin `org.jetbrains.kotlin.plugin.compose` queda declarado con Kotlin 2.2.10, que es el mínimo que AGP 9.4 admite y al que AGP 9.4 alinea el KGP. KSP está declarado en la versión 2.3.6. Esta compatibilidad se comprobó documentalmente, pero no se validó ejecutando Gradle en este entorno.

Esta configuración queda alineada por inspección con los requisitos publicados del plugin. No sustituye una sincronización y compilación real en el computador que tiene Android Studio y Android SDK instalados.

Referencias oficiales:
- https://developer.android.com/build/releases/agp-9-4-0-release-notes
- https://developer.android.com/build/releases/about-agp
- https://developer.android.com/build/migrate-to-built-in-kotlin
- https://github.com/google/ksp/blob/main/README.md
