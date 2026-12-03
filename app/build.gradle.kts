import org.gradle.api.tasks.testing.Test
import org.gradle.testing.jacoco.tasks.JacocoReport
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    jacoco
}

// Lee propiedades desde ~/.gradle/gradle.properties (o -P) y desde keystore.properties local.
// Las propiedades del usuario/CLI tienen prioridad. El archivo local está excluido de Git.
val signingPropertiesFile = rootProject.file("keystore.properties")
val signingProperties = Properties().apply {
    if (signingPropertiesFile.isFile) {
        signingPropertiesFile.inputStream().use { input -> load(input) }
    }
}
fun localOrGradleProperty(name: String): String? =
    providers.gradleProperty(name).orNull ?: signingProperties.getProperty(name)

val candidatasBaseUrl = localOrGradleProperty("WIM_CANDIDATAS_BASE_URL") ?: "http://10.0.2.2:8081/"
val evaluacionesBaseUrl = localOrGradleProperty("WIM_EVALUACIONES_BASE_URL") ?: "http://10.0.2.2:8082/"
fun signingProperty(name: String): String? = localOrGradleProperty(name)

android {
    namespace = "com.example.appsemestral"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.example.appsemestral"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "2.0-EP4"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "MS_CANDIDATAS_BASE_URL", "\"$candidatasBaseUrl\"")
        buildConfigField("String", "MS_EVALUACIONES_BASE_URL", "\"$evaluacionesBaseUrl\"")
    }

    signingConfigs {
        create("release") {
            val keystorePath = signingProperty("WIM_KEYSTORE_FILE")
            val storePasswordValue = signingProperty("WIM_KEYSTORE_PASSWORD")
            val keyAliasValue = signingProperty("WIM_KEY_ALIAS")
            val keyPasswordValue = signingProperty("WIM_KEY_PASSWORD")
            if (!keystorePath.isNullOrBlank()) storeFile = file(keystorePath)
            if (!storePasswordValue.isNullOrBlank()) storePassword = storePasswordValue
            if (!keyAliasValue.isNullOrBlank()) keyAlias = keyAliasValue
            if (!keyPasswordValue.isNullOrBlank()) keyPassword = keyPasswordValue
        }
    }

    buildTypes {
        debug {
            // AGP registra datos de cobertura para las pruebas unitarias de esta variante.
            enableUnitTestCoverage = true
            buildConfigField("boolean", "NETWORK_LOGGING", "true")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            buildConfigField("boolean", "NETWORK_LOGGING", "false")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.jvmArgs("--enable-native-access=ALL-UNNAMED")
        }
    }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

jacoco { toolVersion = libs.versions.jacoco.get() }

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.icons.extended)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.biometric)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockwebserver)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.fragment.ktx)
}

// Ejecutar: .\gradlew.bat :app:testDebugUnitTest :app:wimJacocoReport :app:jacocoCoverageVerification
// Reporte HTML: app/build/reports/jacoco/wimJacocoReport/html/index.html
tasks.register<JacocoReport>("wimJacocoReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
    val excludes = listOf(
        "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
        "**/*_Factory.*", "**/*_MembersInjector.*", "**/*_Hilt*.*", "**/ComposableSingletons*.*"
    )
    val javaClasses = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) { exclude(excludes) }
    val javaSources = files("src/main/java")
    classDirectories.setFrom(files(javaClasses))
    sourceDirectories.setFrom(javaSources)
    executionData.setFrom(fileTree(layout.buildDirectory) { include("jacoco/testDebugUnitTest.exec", "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec") })
}


tasks.register<org.gradle.testing.jacoco.tasks.JacocoCoverageVerification>("jacocoCoverageVerification") {
    dependsOn("testDebugUnitTest")
    val classes = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
        include("**/domain/**", "**/data/repository/**", "**/viewmodel/**")
        exclude("**/*Test*.*", "**/BuildConfig.*")
    }
    classDirectories.setFrom(files(classes))
    executionData.setFrom(fileTree(layout.buildDirectory) { include("jacoco/testDebugUnitTest.exec", "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec") })
    violationRules {
        rule {
            element = "BUNDLE"
            limit { counter = "INSTRUCTION"; value = "COVEREDRATIO"; minimum = "0.80".toBigDecimal() }
        }
    }
}
