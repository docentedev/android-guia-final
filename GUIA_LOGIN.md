# Guía paso a paso: Login → Main Screen (Android, Compose, MVVM, Hilt, Retrofit)

Esta guía es la receta **ya ejecutada en este proyecto (`app`) siguiendo únicamente sus pasos**. Cada paso dice qué archivo crear o editar y qué contenedor pegar; ver la nota final para el resultado verificado.

**Estado real del proyecto al escribir esta guía, antes de aplicarla** (`/Users/claudio.viajando/src/personales/app`):

- Es un proyecto Android con un solo módulo `:app`, `package com.viajando.app`, AGP `9.4.1`, `compileSdk 37` (se usa `37.1` por Compose `1.13.0`), `minSdk 27`.
- **Sí tiene archivos Kotlin**, pero solo los de prueba de la plantilla (`ExampleUnitTest.kt` y `ExampleInstrumentedTest.kt`): **no tiene Compose ni `MainActivity`** y el Gradle no declara el plugin de Kotlin (AGP 9.4.1 ya lo incluye). Hay que crear desde cero todo el código de `main`.
- Sí tiene `themes.xml` (MaterialComponents con `DarkActionBar`) y el `AndroidManifest.xml` sin activity declarada.

**Resultado al terminar:** pantalla de Login → si el API responde 200, guarda el token en DataStore → navega a Main ya autenticado → el Home consume `/users/me` con el token y muestra el perfil → al cerrar y reabrir la app entra directo a Main (sesión persistida).

**Versiones** verificadas en Maven Central / Google Maven el 2026-11-26: Kotlin `2.3.20`, KSP `2.3.14` (compilado con Kotlin 2.3.20), Compose BOM `2026.11.01`, Hilt `2.60.1`, Navigation Compose `2.10.2`, Lifecycle `2.11.1`, DataStore `1.3.0`, Retrofit `3.0.0`, OkHttp `4.12.0` (la versión soportada por Retrofit 3), kotlinx-serialization `1.13.0`, Coroutines `1.11.0`.

**Importante con AGP 9.4.1:** Kotlin viene integrado en el plugin de Android, así que **no se aplica** `org.jetbrains.kotlin.android`. Compose `1.13.0` (del BOM indicado) exige `compileSdk 37.1+`. La receta de abajo ya incluye ambos ajustes: fue validada con `./gradlew :app:assembleDebug` en una copia del proyecto y después ejecutada en el proyecto real (ver la nota final).

---

## Paso 0 — Validar el API antes de tocar código

- [ ] Reemplaza `TU_PASSWORD_REAL` en el siguiente curl por tu contraseña y comprueba que el endpoint responde (no hace falta editar `GUIA.md`):

```bash
curl --url 'https://app.claudioviajando.com/api/auth/login' \
  -H 'Content-Type: application/json' \
  --data-raw '{"username":"claudio.dcv@gmail.com","password":"TU_PASSWORD_REAL"}'
```

- [ ] Confirma que el JSON devuelve `access_token`, `token_type`, `expires_in` y `user.username` (ver `GUIA.md`, sección 5).
- [ ] Verifica que el emulador/dispositivo tenga internet y que Android Studio use JDK 17+.

> Si el API devuelve 401/403, no sigas: cualquier código que escribas después fallará por credenciales, no por la app.

---

## Paso 1 — Agregar plugins y dependencias

### 1.1 Reemplazar `gradle/libs.versions.toml`

- [ ] Abre `gradle/libs.versions.toml` y déjalo así (conservo las entradas que ya existían):

```toml
[versions]
agp = "9.4.1"
kotlin = "2.3.20"
ksp = "2.3.14"
hilt = "2.60.1"
hiltNavigationCompose = "1.4.0"
composeBom = "2026.11.01"
activityCompose = "1.13.0"
lifecycle = "2.11.1"
navigation = "2.10.2"
datastore = "1.3.0"
retrofit = "3.0.0"
okhttp = "4.12.0"
serialization = "1.13.0"
coroutines = "1.11.0"
coreKtx = "1.19.1"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
appcompat = "1.6.1"
material = "1.10.0"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref = "appcompat" }
material = { group = "com.google.android.material", name = "material", version.ref = "material" }

androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }
androidx-hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-android-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "serialization" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-kotlinx-serialization = { group = "com.squareup.retrofit2", name = "converter-kotlinx-serialization", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

> AGP 9.0+ incluye soporte Kotlin: **no** declares ni apliques `org.jetbrains.kotlin.android` (el build falla con *"plugin is no longer required since AGP 9.0"*). El plugin de Compose Compiler **debe** tener la misma versión que Kotlin (`2.3.20`), igual que `kotlin-serialization`. El de KSP `2.3.14` es el último estable y está compilado contra Kotlin `2.3.20`; no mezcles KSP 2.3.x con Kotlin 2.4.x.

### 1.2 Editar `build.gradle.kts` (raíz)

- [ ] Déjalo así:

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}
```

### 1.3 Editar `app/build.gradle.kts`

- [ ] Reemplaza el bloque `plugins`, agrega `buildFeatures`, sube Java a 17 y reemplaza el bloque `dependencies`:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.viajando.app"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.viajando.app"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    // Compose + Material 3
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // MVVM / navigation / estado
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)

    // DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Red + JSON
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    implementation(libs.kotlinx.serialization.json)

    // Sesión persistente (offline-first del login)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
```

- [ ] Haz **Sync Now**. Si Gradle pide descargar JDK 17, acepta.

> Dos detalles de este bloque que causan fallos si se omiten: AGP 9.0+ ya trae Kotlin integrado (dejar `kotlin.android` rompe la configuración) y Compose `1.13.0` exige `compileSdk 37.1+`; por eso se usa `minorApiLevel = 1`. Debes tener instalado el platform `android-37.1` (o subir a `37.2`).

### 1.4 ¿Qué hace cada librería nueva y cómo aporta a la solución?

Las entradas `androidx-core-ktx`, `appcompat`, `material`, `junit`, `androidx-junit` y `espresso-core` ya venían en la plantilla: se conservan, pero no forman parte de la solución nueva.

**Plugins**

| Plugin | Qué hace | Aporte en esta solución |
|---|---|---|
| `kotlin-compose` | Compilador del Compose Compiler, acoplado a la versión de Kotlin (`2.3.20`). | Transforma las funciones `@Composable` en código; sin él no compila ni el Login ni el Home. |
| `kotlin-serialization` | Genera los serializadores para las clases `@Serializable`. | Permite convertir el JSON del login y de `/users/me` en DTOs tipados. |
| `ksp` | Procesador de anotaciones de Kotlin (sustituye a `kapt`). | Ejecuta el compilador de Hilt (`hilt-android-compiler`) durante el build. |
| `hilt` | Plugin de Gradle que genera el componente de inyección y conecta Application/Activity. | Hace posibles `@HiltAndroidApp`, `@AndroidEntryPoint` y los ViewModels inyectados. |

**Librerías**

| Librería | Qué hace | Aporte en esta solución |
|---|---|---|
| `androidx-compose-bom` | BOM: no añade código, fija un set de versiones compatibles de Compose. | Evita mezclar versiones (UI `1.13.0`, Material3 `1.5.0`); de ahí viene el requisito de `compileSdk 37.1+`. |
| `androidx-compose-ui` | Runtime base de Compose: `Modifier`, layouts y `ComposeView`. | Base de `Column`, `Text`, `Scaffold` y del contenido que renderiza `MainActivity`. |
| `androidx-compose-ui-tooling-preview` / `androidx-compose-ui-tooling` | `@Preview` y herramientas de inspección en Android Studio (`tooling` solo en `debugImplementation`). | Permite previsualizar Login/Home sin desplegar la app. |
| `androidx-compose-material3` | Componentes y sistema de temas Material 3. | `Button`, `OutlinedTextField`, `OutlinedSecureTextField`, `CircularProgressIndicator`, `MaterialTheme`: la UI del Login, el Home y sus estados de carga/error. |
| `androidx-activity-compose` | Puente entre `ComponentActivity` y Compose (`setContent {}`). | `MainActivity` renderiza Compose directamente, sin layout XML. |
| `androidx-lifecycle-runtime-compose` | `collectAsStateWithLifecycle()`. | El `uiState` del login y del perfil se recolecta solo mientras la UI está activa: evita trabajo innecesario y fugas. |
| `androidx-lifecycle-viewmodel-compose` | Primitivas para usar `ViewModel` desde composables. | Base sobre la que Hilt entrega `LoginViewModel`, `MainViewModel` y `SessionViewModel` a la pantalla. |
| `androidx-navigation-compose` | `NavHost`, `composable()`, `rememberNavController()`, `popUpTo()`. | Navegación Login → Home, `startDestination` según sesión y back stack limpio para que "atrás" no vuelva al login. |
| `androidx-hilt-navigation-compose` | `hiltViewModel()` para obtener ViewModels inyectados en composables (en `1.4.0` el import está en `androidx.hilt.lifecycle.viewmodel.compose`, artefacto que llega transitivamente). | Conecta Hilt con Compose y el ciclo de vida de las rutas. |
| `androidx-datastore-preferences` | Almacén clave-valor asíncrono expuesto como `Flow<Preferences>`. | Persiste `access_token` y `username`: sesión tras reiniciar, decisión de pantalla inicial y token para el interceptor. |
| `hilt-android` | Anotaciones y runtime de inyección de dependencias (`@Inject`, `@Module`, `@Singleton`). | Inyecta `AuthApi`, `UserApi`, repositorios y `SessionManager` sin factories manuales. |
| `hilt-android-compiler` | Genera el grafo/componente de Hilt en tiempo de compilación (se ejecuta con KSP). | Hace que `@HiltAndroidApp` y `@AndroidEntryPoint` realmente funcionen. |
| `kotlinx-coroutines-android` | Corrutinas y primitivas reactivas: `viewModelScope`, `launch`, `StateFlow`, `map`, `stateIn`. | Llamadas `suspend` a Retrofit, eventos de navegación y exposición del estado de la UI. |
| `kotlinx-serialization-json` | Motor JSON con `@Serializable`, `@SerialName`, `ignoreUnknownKeys`, `coerceInputValues`. | Mapea `access_token`, el wrapper `item`, `telefono: null` y los campos `snake_case` del API. |
| `retrofit` | Cliente HTTP tipado: `@POST`, `@GET`, funciones `suspend`. | Implementa `POST auth/login` y `GET users/me`. |
| `retrofit-kotlinx-serialization` | Convertidor entre Retrofit y kotlinx.serialization. | Permite usar los DTOs `@Serializable` directamente como cuerpo de respuesta. |
| `okhttp` | Motor HTTP subyacente de Retrofit; soporte de interceptores. | Registra `AuthInterceptor`, que añade `Authorization: Bearer <token>` a las rutas protegidas. |
| `logging-interceptor` | Imprime requests/responses; se habilita al descomentar el bloque de `HttpLoggingInterceptor` en `NetworkModule`. | Verifica en Logcat que la cabecera Bearer se envía y diagnostica 401/403. |

---

## Paso 2 — Configurar Application, Manifest y tema

### 2.1 Crear `app/src/main/java/com/viajando/app/AppApplication.kt`

```kotlin
package com.viajando.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de la aplicación.
 *
 * @HiltAndroidApp le dice a Hilt que genere el contenedor de dependencias raíz y lo
 * mantenga vivo mientras la app está activa. Gracias a esto se pueden inyectar
 * dependencias en MainActivity (@AndroidEntryPoint) y en los ViewModels (@HiltViewModel).
 */
@HiltAndroidApp
class AppApplication : Application()
```

### 2.2 Reemplazar `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:name=".AppApplication"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.App">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.App">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

### 2.3 Cambiar el tema a `NoActionBar`

- [ ] En `app/src/main/res/values/themes.xml` y en `app/src/main/res/values-night/themes.xml`, cambia el `parent` de:

```xml
parent="Theme.MaterialComponents.DayNight.DarkActionBar"
```

a:

```xml
parent="Theme.MaterialComponents.DayNight.NoActionBar"
```

> Compose dibuja su propia barra; con `DarkActionBar` puedes ver dos barras superpuestas.

---

## Paso 3 — Crear la estructura de paquetes

- [ ] En Android Studio, crea esta estructura dentro de `app/src/main/java/com/viajando/app/` (Project view → `New > Package`, o crea los archivos con la ruta completa):

```text
com.viajando.app/
├── AppApplication.kt          (ya creado)
├── MainActivity.kt                (paso 9)
├── core/
│   ├── di/
│   │   └── RepositoryModule.kt    (pasos 6 y 10)
│   ├── network/
│   │   ├── AuthInterceptor.kt     (paso 4)
│   │   └── NetworkModule.kt       (paso 4)
│   └── session/
│       └── SessionManager.kt      (paso 5)
├── features/
│   ├── login/
│   │   ├── data/remote/
│   │   │   ├── AuthApi.kt         (paso 4)
│   │   │   ├── LoginRequest.kt    (paso 4)
│   │   │   └── LoginResponse.kt   (paso 4)
│   │   ├── data/repository/
│   │   │   └── AuthRepositoryImpl.kt (paso 6)
│   │   ├── domain/
│   │   │   ├── AuthRepository.kt  (paso 6)
│   │   │   └── User.kt            (paso 6)
│   │   └── presentation/
│   │       ├── LoginUiState.kt    (paso 7)
│   │       ├── LoginViewModel.kt  (paso 7)
│   │       └── LoginScreen.kt     (paso 7)
│   └── main/
│       ├── data/remote/
│       │   ├── UserApi.kt         (paso 10)
│       │   └── UserMeResponse.kt  (paso 10)
│       ├── data/repository/
│       │   └── UserRepositoryImpl.kt (paso 10)
│       ├── domain/
│       │   ├── UserProfile.kt     (paso 10)
│       │   └── UserRepository.kt  (paso 10)
│       ├── MainUiState.kt         (paso 10)
│       ├── MainViewModel.kt       (pasos 8 y 10)
│       └── MainScreen.kt          (pasos 8 y 10)
└── navigation/
    ├── SessionViewModel.kt        (paso 9)
    └── AppNavigation.kt           (paso 9)
```

---

## Paso 4 — Capa de red (Retrofit + Kotlin Serialization)

### 4.1 `features/login/data/remote/LoginRequest.kt`

```kotlin
package com.viajando.app.features.login.data.remote

import kotlinx.serialization.Serializable

/**
 * Cuerpo que se envía al API en el POST /auth/login.
 *
 * Los nombres de las propiedades coinciden con los que espera el backend;
 * de no ser así habría que usar @SerialName como en LoginResponse.
 */
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)
```

### 4.2 `features/login/data/remote/LoginResponse.kt`

```kotlin
package com.viajando.app.features.login.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Respuesta del login, tal como viene del API (DTO = Data Transfer Object).
 *
 * @SerialName traduce los campos snake_case del backend a nombres Kotlin.
 * Este DTO no sale de la capa data: AuthRepositoryImpl lo convierte al modelo
 * de dominio User antes de devolverlo al ViewModel.
 */
@Serializable
data class LoginResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String,
    @SerialName("expires_in") val expiresIn: Long,
    val user: UserDto
)

/** Datos del usuario que llegan anidados dentro de la respuesta del login. */
@Serializable
data class UserDto(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    @SerialName("fecha_nacimiento") val fechaNacimiento: String? = null,
    val telefono: String? = null,
    val roles: List<String> = emptyList()
)
```

> `ignoreUnknownKeys = true` (paso 4.4) evita que un campo nuevo del backend rompa el parseo. `telefono: null` se mapea sin problema al ser nullable.

### 4.3 `features/login/data/remote/AuthApi.kt`

```kotlin
package com.viajando.app.features.login.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Contrato HTTP del login. Retrofit genera la implementación.
 *
 * @POST("auth/login") se combina con el baseUrl de NetworkModule:
 * https://app.claudioviajando.com/api/auth/login
 * suspend permite llamarlo sin bloquear el hilo principal.
 */
interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}
```

> El `baseUrl` termina en `/api/`, por lo que `auth/login` resuelve a `https://app.claudioviajando.com/api/auth/login`.

### 4.4 `core/network/NetworkModule.kt`

```kotlin
package com.viajando.app.core.network

import com.viajando.app.features.login.data.remote.AuthApi
import com.viajando.app.features.main.data.remote.UserApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

/**
 * Configuración de red compartida por todas las features.
 *
 * Aquí se construyen (una sola vez, como @Singleton) el OkHttpClient, Retrofit
 * y las interfaces API. Las features solo inyectan AuthApi/UserApi.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** Cliente HTTP con el interceptor de autenticación ya registrado. */
    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        // Para debug: .addInterceptor(HttpLoggingInterceptor().apply {
        //     level = HttpLoggingInterceptor.Level.BODY
        // })
        .build()

    /** Retrofit apunta a la API y usa kotlinx.serialization para convertir JSON. */
    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        val json = Json {
            // El backend puede añadir campos: no queremos que reviente el parseo.
            ignoreUnknownKeys = true
            // Un null en un campo no nullable se convierte al valor por defecto del DTO.
            coerceInputValues = true
        }
        return Retrofit.Builder()
            // La barra final es obligatoria: "auth/login" → /api/auth/login.
            .baseUrl("https://app.claudioviajando.com/api/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    /** Retrofit crea la implementación de la interfaz en tiempo de ejecución. */
    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    /** La misma instancia de Retrofit sirve para el endpoint autenticado del Home. */
    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)
}
```

### 4.5 `core/network/AuthInterceptor.kt`

```kotlin
package com.viajando.app.core.network

import com.viajando.app.core.session.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * Agrega el token a TODAS las peticiones de forma centralizada.
 *
 * Se registra en el OkHttpClient de NetworkModule, así ni AuthApi ni UserApi
 * tienen que escribir la cabecera Authorization. Lee el token de la copia en
 * memoria de SessionManager: hacer runBlocking sobre DataStore aquí bloquearía
 * el hilo de red. Si no hay token (login, app recién instalada), la petición
 * se envía sin cambios.
 */
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.currentToken()
        val request = if (token.isNullOrBlank()) {
            // Sin sesión: se deja pasar la petición tal cual (ej. POST auth/login).
            chain.request()
        } else {
            // Con sesión: se clona la petición y se añade el esquema Bearer.
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        // proceed() es obligatorio: continúa con el siguiente interceptor/red.
        return chain.proceed(request)
    }
}
```

> El interceptor lee la copia en memoria de `SessionManager`, no DataStore directamente: así no hay `runBlocking` en el hilo de red. Hilt lo inyecta en `provideOkHttpClient(...)` porque tiene `@Inject constructor`.

---

## Paso 5 — Sesión persistente con DataStore

### 5.1 `core/session/SessionManager.kt`

```kotlin
package com.viajando.app.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

// Delegado top-level: una única instancia de DataStore para toda la app,
// compartida aunque se rote la pantalla o se reinicie el proceso.
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

/** Sesión mínima persistida: token de acceso y nombre de usuario. */
data class Session(
    val token: String,
    val username: String
)

/**
 * Dueño de la sesión persistente.
 *
 * DataStore guarda los datos en disco; `cachedToken` es una copia en memoria
 * para que AuthInterceptor pueda leer el token SIN runBlocking en el hilo de red.
 */
@Singleton
class SessionManager @Inject constructor(
    // @param:ApplicationContext evita el aviso de destino de anotación en Kotlin 2.3.
    @param:ApplicationContext private val context: Context
) {
    private val dataStore = context.sessionDataStore
    private val tokenKey = stringPreferencesKey("access_token")
    private val usernameKey = stringPreferencesKey("username")

    // Copia en memoria para que el interceptor de OkHttp no tenga que hacer runBlocking.
    @Volatile
    private var cachedToken: String? = null

    /** @Volatile + lectura directa: cualquier hilo ve el valor más reciente. */
    fun currentToken(): String? = cachedToken

    // El Flow emite cada cambio del DataStore; onEach mantiene la copia en memoria
    // sincronizada también al arrancar, cuando AppNavigation lee session.first().
    val session: Flow<Session> = dataStore.data
        .map { prefs ->
            Session(
                token = prefs[tokenKey].orEmpty(),
                username = prefs[usernameKey].orEmpty()
            )
        }
        .onEach { cachedToken = it.token.takeIf { token -> token.isNotBlank() } }

    /** Persiste el token y el username tras un login correcto. */
    suspend fun save(token: String, username: String) {
        cachedToken = token // disponible de inmediato para la primera petición autenticada
        dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[usernameKey] = username
        }
    }

    /** Borra la sesión al cerrar sesión; el interceptor deja de enviar el Bearer. */
    suspend fun clear() {
        cachedToken = null
        dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(usernameKey)
        }
    }
}
```

> El `private val Context.sessionDataStore` **debe ser top-level** (fuera de la clase), tal como está escrito. Esto es lo que permite que la sesión sobreviva a rotación de pantalla y a cierre de la app. El uso de `@param:ApplicationContext` evita el aviso de Kotlin 2.3 sobre el destino de la anotación. `cachedToken` se actualiza en `save()`/`clear()` y también cuando `AppNavigation` recolecta `session.first()` al arrancar, así el token está listo antes de que aparezca el Home.

---

## Paso 6 — Dominio y repositorio

### 6.1 `features/login/domain/User.kt`

```kotlin
package com.viajando.app.features.login.domain

/**
 * Modelo de dominio del usuario que hace login.
 *
 * No tiene anotaciones de serialización: es el resultado de mapear UserDto.
 * Así un cambio en el JSON del backend no se propaga a la UI.
 */
data class User(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    val roles: List<String>
)
```

### 6.2 `features/login/domain/AuthRepository.kt`

```kotlin
package com.viajando.app.features.login.domain

/**
 * Contrato de negocio para iniciar sesión.
 *
 * Está en `domain` a propósito: no importa Retrofit, Hilt ni Compose.
 * El ViewModel depende de esta interfaz, no de su implementación, lo que
 * permite sustituirla por un fake en los tests.
 */
interface AuthRepository {
    suspend fun login(username: String, password: String): Result<User>
}
```

### 6.3 `features/login/data/repository/AuthRepositoryImpl.kt`

```kotlin
package com.viajando.app.features.login.data.repository

import com.viajando.app.core.session.SessionManager
import com.viajando.app.features.login.data.remote.AuthApi
import com.viajando.app.features.login.data.remote.LoginRequest
import com.viajando.app.features.login.domain.AuthRepository
import com.viajando.app.features.login.domain.User
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación del repositorio de login.
 *
 * Es el único lugar que conoce a la vez el API remoto y la sesión local:
 * llama a Retrofit, persiste el token y devuelve un modelo de dominio.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    // runCatching convierte cualquier excepción (red, 401, parseo) en Result,
    // para que el ViewModel no tenga que perseguir try/catch.
    override suspend fun login(username: String, password: String): Result<User> = runCatching {
        val response = authApi.login(LoginRequest(username, password))

        // Guardamos la sesión ANTES de devolver el resultado: así la navegación
        // a Main nunca ocurre sin token persistido.
        sessionManager.save(response.accessToken, response.user.username)

        // El DTO se queda aquí; hacia arriba solo viaja el modelo limpio User.
        User(
            id = response.user.id,
            username = response.user.username,
            email = response.user.email,
            nombre = response.user.nombre,
            apellido = response.user.apellido,
            roles = response.user.roles
        )
    }
}
```

### 6.4 `core/di/RepositoryModule.kt`

```kotlin
package com.viajando.app.core.di

import com.viajando.app.features.login.data.repository.AuthRepositoryImpl
import com.viajando.app.features.login.domain.AuthRepository
import com.viajando.app.features.main.data.repository.UserRepositoryImpl
import com.viajando.app.features.main.domain.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt que conecta los contratos de `domain` con sus implementaciones de `data`.
 *
 * @Binds indica: "cuando se pida la interfaz, entrega esta implementación".
 * @InstallIn(SingletonComponent::class) hace que los bindings vivan toda la app;
 * @Singleton evita crear una nueva instancia del repositorio en cada inyección.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /** Login: la UI y el ViewModel dependen solo de AuthRepository, nunca de Retrofit. */
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    /** Home: lo mismo para la obtención del perfil desde /users/me. */
    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
```

> El binding de `UserRepository` se usa en el paso 10; puedes dejarlo desde el principio o agregarlo cuando crees esos archivos.

---

## Paso 7 — Feature Login (UiState + ViewModel + Screen)

### 7.1 `features/login/presentation/LoginUiState.kt`

```kotlin
package com.viajando.app.features.login.presentation

/**
 * Foto inmutable del estado de la pantalla de Login.
 *
 * El ViewModel nunca muta esta instancia: crea una copia con copy() en cada
 * evento. La UI solo lee estos valores y se redibuja cuando cambian.
 * `errorMessage == null` significa que no hay error que mostrar.
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
```

### 7.2 `features/login/presentation/LoginViewModel.kt`

```kotlin
package com.viajando.app.features.login.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viajando.app.features.login.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Orquesta la pantalla de Login: recibe eventos de la UI, llama al repositorio
 * y publica estado + eventos de navegación.
 *
 * @HiltViewModel permite que Hilt inyecte AuthRepository automáticamente.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // _uiState es privado: solo el ViewModel puede escribir. La UI recibe un StateFlow
    // de solo lectura, por lo que no puede alterar el estado directamente.
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // La navegación es un EVENTO, no un estado: con replay = 1 la pantalla que se
    // suscribe justo después del éxito no pierde la señal (rotación incluida).
    private val _loginSuccess = MutableSharedFlow<Unit>(replay = 1)
    val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

    /** Cada escritura limpia el error anterior para que no quede un mensaje viejo. */
    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    /** Ejecuta el login una sola vez mientras no haya otra petición en curso. */
    fun login() {
        if (_uiState.value.isLoading) return
        // viewModelScope se cancela solo al destruir el ViewModel: no fugas de corrutinas.
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.login(
                username = _uiState.value.username.trim(),
                password = _uiState.value.password
            )

            // fold separa el camino correcto del fallo sin lanzar excepciones.
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false) }
                    _loginSuccess.emit(Unit)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo iniciar sesión"
                        )
                    }
                }
            )
        }
    }
}
```

> `replay = 1` evita perder el evento de éxito si la pantalla todavía no está recolectando; poner `isLoading = false` antes de navegar deja el `uiState` consistente.

### 7.3 `features/login/presentation/LoginScreen.kt`

```kotlin
package com.viajando.app.features.login.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Pantalla de Login: solo dibuja y reenvía eventos al ViewModel.
 *
 * hiltViewModel() entrega el LoginViewModel ya inyectado; la pantalla no crea
 * dependencias ni contiene lógica de red.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    // collectAsStateWithLifecycle pausa la recolección cuando la UI no está activa.
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // TextFieldState es el estado moderno de Compose para campos de texto.
    // OutlinedSecureTextField lo exige (en lugar de PasswordVisualTransformation).
    val passwordFieldState = rememberTextFieldState()

    // snapshotFlow traduce los cambios del campo de password a eventos del ViewModel.
    LaunchedEffect(Unit) {
        snapshotFlow { passwordFieldState.text.toString() }
            .collect { viewModel.onPasswordChanged(it) }
    }

    // La navegación se escucha aquí: el ViewModel emite una señal y la UI la ejecuta.
    LaunchedEffect(Unit) {
        viewModel.loginSuccess.collect { onLoginSuccess() }
    }

    Scaffold { padding -> // Scaffold respeta barras del sistema y el padding del tema.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(16.dp))

            // Usuario: campo normal enlazado directamente al UiState.
            OutlinedTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChanged,
                label = { Text("Usuario o correo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Contraseña: campo seguro, su texto se sincroniza arriba con snapshotFlow.
            OutlinedSecureTextField(
                state = passwordFieldState,
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = viewModel::login,
                // Se deshabilita mientras se está ingresando o falta algún dato.
                enabled = !state.isLoading &&
                    state.username.isNotBlank() &&
                    state.password.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoading) "Ingresando..." else "Iniciar sesión")
            }

            // El error se muestra solo cuando el ViewModel lo pone en el estado.
            state.errorMessage?.let { message ->
                Spacer(Modifier.height(8.dp))
                Text(text = message, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
```

> Material 3 de Compose `1.13.0` depreca `PasswordVisualTransformation`; por eso se usa `OutlinedSecureTextField` con un `TextFieldState`, sincronizado con el `uiState` mediante `snapshotFlow`.

---

## Paso 8 — Feature Main (ya logueado)

### 8.1 `features/main/MainViewModel.kt`

```kotlin
package com.viajando.app.features.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viajando.app.core.session.SessionManager
import com.viajando.app.features.main.domain.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel del Home: expone el nombre de la sesión, carga el perfil desde
 * /users/me y gestiona el cierre de sesión.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    // El username viene de DataStore; stateIn lo convierte en StateFlow y
    // deja de escuchar a los 5 s de no tener suscriptores (ahorro de recursos).
    val username: StateFlow<String> = sessionManager.session
        .map { it.username }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Evento de navegación: la pantalla lo recibe y vuelve al Login.
    private val _loggedOut = MutableSharedFlow<Unit>()
    val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

    /** Pide el perfil al repositorio; el interceptor añade el token automáticamente. */
    fun loadProfile() {
        // Evita peticiones duplicadas si el usuario pulsa Reintentar muy rápido.
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            userRepository.getMe().fold(
                onSuccess = { profile ->
                    _uiState.update { it.copy(isLoading = false, profile = profile) }
                },
                onFailure = { error ->
                    // Se muestra un mensaje legible; nunca el stacktrace de Retrofit.
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar el perfil"
                        )
                    }
                }
            )
        }
    }

    /** Borra la sesión persistida y avisa a la UI para que navegue al Login. */
    fun logout() {
        viewModelScope.launch {
            sessionManager.clear()
            _loggedOut.emit(Unit)
        }
    }
}
```

> El `private val` en el constructor es obligatorio: sin él, `sessionManager` es solo un parámetro y `logout()` no compila (`Unresolved reference 'sessionManager'`).

### 8.2 `features/main/MainScreen.kt`

```kotlin
package com.viajando.app.features.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Home: muestra el saludo, el perfil traído de /users/me y el botón de logout.
 * La pantalla no llama a Retrofit: solo observa los StateFlow del ViewModel.
 */
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val username by viewModel.username.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Se copian a variables locales para que Kotlin pueda hacer smart cast en el when.
    val error = uiState.errorMessage
    val profile = uiState.profile

    // Al entrar al Home se dispara una única carga del perfil.
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    // El logout es un evento del ViewModel; aquí se traduce a navegación.
    LaunchedEffect(Unit) {
        viewModel.loggedOut.collect { onLogout() }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sesión iniciada",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(text = "Bienvenido, $username")

            Spacer(Modifier.height(24.dp))

            // Tres estados mutuamente excluyentes: cargando, error o contenido.
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = viewModel::loadProfile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reintentar")
                    }
                }

                profile != null -> {
                    Text(text = "Nombre: ${profile.nombre} ${profile.apellido}")
                    Text(text = "Usuario: @${profile.username}")
                    Text(text = "Email: ${profile.email}")
                    // El API devuelve telefono: null; en la UI se muestra un guion.
                    Text(text = "Teléfono: ${profile.telefono ?: "—"}")
                    Text(text = "Roles: ${profile.roles.joinToString()}")
                }
            }

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = viewModel::logout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}
```

---

## Paso 9 — Navegación y arranque

### 9.1 `navigation/SessionViewModel.kt`

```kotlin
package com.viajando.app.navigation

import androidx.lifecycle.ViewModel
import com.viajando.app.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Puente entre Hilt y AppNavigation.
 *
 * No guarda estado propio: expone SessionManager para que el grafo lea la
 * sesión persistida y elija el destino inicial. Así la lógica de sesión sigue
 * viviendo en una sola clase (SessionManager).
 */
@HiltViewModel
class SessionViewModel @Inject constructor(
    // public porque AppNavigation necesita leer sessionManager.session.first().
    val sessionManager: SessionManager
) : ViewModel()
```

### 9.2 `navigation/AppNavigation.kt`

```kotlin
package com.viajando.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.viajando.app.features.login.presentation.LoginScreen
import com.viajando.app.features.main.MainScreen
import kotlinx.coroutines.flow.first

/**
 * Grafo de navegación de la app.
 *
 * Decide la pantalla inicial según la sesión guardada y conecta las pantallas
 * con las acciones de login/logout. Es el único lugar que conoce ambas features.
 */
@Composable
fun AppNavigation(
    viewModel: SessionViewModel = hiltViewModel()
) {
    val navController = rememberNavController()

    // null = todavía no sabemos si hay sesión; mientras tanto se muestra un spinner.
    var startDestination by remember { mutableStateOf<String?>(null) }

    // Decidimos la pantalla inicial leyendo el token guardado.
    // first() toma el valor actual del DataStore; además sincroniza el cachedToken
    // del SessionManager antes de que se muestre el Home.
    LaunchedEffect(Unit) {
        val session = viewModel.sessionManager.session.first()
        startDestination = if (session.token.isNotBlank()) "home" else "login"
    }

    val destination = startDestination
    if (destination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        // No montamos el NavHost hasta conocer el destino: evita parpadear Login.
        return
    }

    NavHost(navController = navController, startDestination = destination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        // El usuario no puede volver al login con "atrás"
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            MainScreen(
                onLogout = {
                    // Igual al salir: se limpia la pila para que "atrás" no vuelva al Home.
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
```

### 9.3 `MainActivity.kt`

```kotlin
package com.viajando.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.viajando.app.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint

/**
 * Única Activity de la app: no usa layout XML, todo se dibuja con Compose.
 *
 * @AndroidEntryPoint permite que Hilt inyecte dependencias aquí y en los
 * composables que cuelgan de esta Activity (por ejemplo, los ViewModels).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent reemplaza el setContentView() clásico: monta el árbol Compose.
        setContent {
            // MaterialTheme aplica el sistema de tema/color/tipografía de Material 3.
            // El tema XML usa NoActionBar para que Compose dibuje la única barra.
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // AppNavigation elige Login u Home según la sesión persistida.
                    AppNavigation()
                }
            }
        }
    }
}
```

---

## Paso 10 — Perfil del usuario en el Home (`/users/me`)

El interceptor del paso 4.5 ya envía `Authorization: Bearer <token>`. Ahora consumimos el endpoint autenticado y mostramos los datos en `MainScreen`.

**Response de referencia:**

```json
{
    "item": {
        "id": "1",
        "username": "claudiodcv",
        "email": "claudio.dcv@gmail.com",
        "nombre": "Claudio",
        "apellido": "Viajando",
        "fecha_nacimiento": "1988-01-01T00:00:00.000Z",
        "telefono": null,
        "active": true,
        "deleted_at": null,
        "created_at": "2026-10-06T22:16:57.705Z",
        "updated_at": "2026-10-11T18:21:24.619Z",
        "roles": [
            "superadmin"
        ]
    }
}
```

### 10.1 `features/main/data/remote/UserMeResponse.kt`

```kotlin
package com.viajando.app.features.main.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Envoltorio de la respuesta real del API: { "item": { ... } }.
 * Por eso el DTO raíz tiene una única propiedad llamada item.
 */
@Serializable
data class UserMeResponse(
    val item: UserMeDto
)

/**
 * DTO del usuario devuelto por /users/me.
 *
 * @SerialName mapea los campos snake_case del backend. `telefono` y las fechas
 * son nullables porque el API puede devolver null. Los valores por defecto y
 * ignoreUnknownKeys (NetworkModule) absorben cambios futuros del contrato.
 * Este DTO se convierte a UserProfile dentro de UserRepositoryImpl.
 */
@Serializable
data class UserMeDto(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    @SerialName("fecha_nacimiento") val fechaNacimiento: String? = null,
    val telefono: String? = null,
    val active: Boolean = true,
    @SerialName("deleted_at") val deletedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    val roles: List<String> = emptyList()
)
```

> La respuesta viene envuelta en `item`, por eso el DTO raíz tiene esa única propiedad. `ignoreUnknownKeys = true` (paso 4.4) absorbe campos nuevos del backend.

### 10.2 `features/main/data/remote/UserApi.kt`

```kotlin
package com.viajando.app.features.main.data.remote

import retrofit2.http.GET

/**
 * Contrato HTTP del perfil autenticado.
 *
 * Con baseUrl = https://app.claudioviajando.com/api/, "users/me" resuelve a
 * https://app.claudioviajando.com/api/users/me
 *
 * OJO: aquí NO se pone la cabecera Authorization. La añade AuthInterceptor
 * para todas las peticiones cuando hay sesión guardada.
 */
interface UserApi {
    @GET("users/me")
    suspend fun getMe(): UserMeResponse
}
```

> Con `baseUrl = https://app.claudioviajando.com/api/`, `users/me` resuelve a `https://app.claudioviajando.com/api/users/me`. **No** pongas la cabecera `Authorization` aquí: la agrega el interceptor. El provider `provideUserApi(...)` ya está en el `NetworkModule` del paso 4.4.

### 10.3 `features/main/domain/UserProfile.kt`

```kotlin
package com.viajando.app.features.main.domain

/**
 * Modelo de dominio del perfil que se muestra en el Home.
 *
 * `telefono` se mantiene nullable porque así viene del API; convertirlo en
 * "—" es una decisión de presentación, por eso se hace en MainScreen.
 * No lleva @SerialName ni depende de Retrofit.
 */
data class UserProfile(
    val id: String,
    val username: String,
    val email: String,
    val nombre: String,
    val apellido: String,
    val telefono: String?,
    val roles: List<String>
)
```

### 10.4 `features/main/domain/UserRepository.kt`

```kotlin
package com.viajando.app.features.main.domain

/**
 * Contrato para obtener el perfil del usuario autenticado.
 *
 * Al estar en `domain`, el ViewModel no sabe si los datos vienen de Retrofit,
 * de una caché o de un fake en los tests.
 */
interface UserRepository {
    suspend fun getMe(): Result<UserProfile>
}
```

### 10.5 `features/main/data/repository/UserRepositoryImpl.kt`

```kotlin
package com.viajando.app.features.main.data.repository

import com.viajando.app.features.main.data.remote.UserApi
import com.viajando.app.features.main.domain.UserProfile
import com.viajando.app.features.main.domain.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación del repositorio del perfil.
 *
 * Separa las dos responsabilidades: hablar con el API (data) y entregar un
 * modelo limpio al dominio. No contiene nada de Compose ni de navegación.
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
) : UserRepository {

    // runCatching transforma errores de red/HTTP/parseo en un Result que el
    // ViewModel puede manejar con fold().
    override suspend fun getMe(): Result<UserProfile> = runCatching {
        // Desenvolvemos el wrapper "item" del JSON y mapeamos solo lo que la UI usa.
        val dto = userApi.getMe().item
        UserProfile(
            id = dto.id,
            username = dto.username,
            email = dto.email,
            nombre = dto.nombre,
            apellido = dto.apellido,
            telefono = dto.telefono,
            roles = dto.roles
        )
    }
}
```

> El binding `@Binds` para `UserRepository` ya está en `RepositoryModule` (paso 6.4).

### 10.6 `features/main/MainUiState.kt`

```kotlin
package com.viajando.app.features.main

import com.viajando.app.features.main.domain.UserProfile

/**
 * Estado de la pantalla Home.
 *
 * `profile` es null hasta que llega /users/me, `isLoading` controla el spinner
 * y `errorMessage` muestra el fallo con botón de reintento. Son inmutables:
 * el ViewModel crea copias con copy() en cada cambio.
 */
data class MainUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
```

### 10.7 Reemplazar `features/main/MainViewModel.kt`

```kotlin
package com.viajando.app.features.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viajando.app.core.session.SessionManager
import com.viajando.app.features.main.domain.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel del Home: expone el nombre de la sesión, carga el perfil desde
 * /users/me y gestiona el cierre de sesión.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository
) : ViewModel() {

    // El username viene de DataStore; stateIn lo convierte en StateFlow y
    // deja de escuchar a los 5 s de no tener suscriptores (ahorro de recursos).
    val username: StateFlow<String> = sessionManager.session
        .map { it.username }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Evento de navegación: la pantalla lo recibe y vuelve al Login.
    private val _loggedOut = MutableSharedFlow<Unit>()
    val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

    /** Pide el perfil al repositorio; el interceptor añade el token automáticamente. */
    fun loadProfile() {
        // Evita peticiones duplicadas si el usuario pulsa Reintentar muy rápido.
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            userRepository.getMe().fold(
                onSuccess = { profile ->
                    _uiState.update { it.copy(isLoading = false, profile = profile) }
                },
                onFailure = { error ->
                    // Se muestra un mensaje legible; nunca el stacktrace de Retrofit.
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar el perfil"
                        )
                    }
                }
            )
        }
    }

    /** Borra la sesión persistida y avisa a la UI para que navegue al Login. */
    fun logout() {
        viewModelScope.launch {
            sessionManager.clear()
            _loggedOut.emit(Unit)
        }
    }
}
```

> `loadProfile()` se llama desde el Home al entrar. Si el token expiró, Retrofit lanza un `HttpException` (401) y `fold` muestra el error con botón de reintento.

### 10.8 Reemplazar `features/main/MainScreen.kt`

```kotlin
package com.viajando.app.features.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Home: muestra el saludo, el perfil traído de /users/me y el botón de logout.
 * La pantalla no llama a Retrofit: solo observa los StateFlow del ViewModel.
 */
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val username by viewModel.username.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Se copian a variables locales para que Kotlin pueda hacer smart cast en el when.
    val error = uiState.errorMessage
    val profile = uiState.profile

    // Al entrar al Home se dispara una única carga del perfil.
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    // El logout es un evento del ViewModel; aquí se traduce a navegación.
    LaunchedEffect(Unit) {
        viewModel.loggedOut.collect { onLogout() }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Sesión iniciada",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(text = "Bienvenido, $username")

            Spacer(Modifier.height(24.dp))

            // Tres estados mutuamente excluyentes: cargando, error o contenido.
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = viewModel::loadProfile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reintentar")
                    }
                }

                profile != null -> {
                    Text(text = "Nombre: ${profile.nombre} ${profile.apellido}")
                    Text(text = "Usuario: @${profile.username}")
                    Text(text = "Email: ${profile.email}")
                    // El API devuelve telefono: null; en la UI se muestra un guion.
                    Text(text = "Teléfono: ${profile.telefono ?: "—"}")
                    Text(text = "Roles: ${profile.roles.joinToString()}")
                }
            }

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = viewModel::logout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}
```

> Se usa `val error`/`val profile` locales para que Kotlin pueda hacer *smart cast* dentro del `when`. Para verificar la cabecera en Logcat, descomenta el `HttpLoggingInterceptor` del `NetworkModule`.

---

## Paso 11 — Compilar y probar

- [ ] Compila:

```bash
./gradlew :app:assembleDebug
```

- [ ] Instala y abre en emulador/dispositivo:

```bash
./gradlew :app:installDebug
```

- [ ] Prueba el flujo:

1. Al abrir debe aparecer **Login** (no hay token guardado).
2. Ingresa `claudio.dcv@gmail.com` y tu contraseña real.
3. Si el API responde bien: navega a **Main** con el mensaje `Bienvenido, claudiodcv`.
4. En el Home debe cargarse el perfil desde `/users/me`: nombre, usuario, email, teléfono y roles.
5. Mata la app desde el administrador de tareas y vuelve a abrirla: debe entrar **directo a Main** y el perfil se carga igual (el token se recupera de DataStore).
6. Pulsa **Cerrar sesión**: vuelve a Login. Mata y reabre: debe pedir login otra vez.

- [ ] Si algo falla, mir logs:

```bash
adb logcat | grep -E "AndroidRuntime|OkHttp|App"
```

---

## Paso 12 — Checklist de verificación

- [ ] `curl` al login devuelve 200 con `access_token`.
- [ ] `Sync Now` sin errores de plugins ni de versiones.
- [ ] `./gradlew :app:assembleDebug` termina en `BUILD SUCCESSFUL`.
- [ ] Login muestra error legible si las credenciales están mal (no se cuelga).
- [ ] El botón se deshabilita mientras `isLoading = true`.
- [ ] Main se ve sin action bar duplicada.
- [ ] El Home muestra los datos de `/users/me` (incluye `Teléfono: —` cuando viene `null`).
- [ ] El interceptor añade `Authorization: Bearer <token>` (verificable con `HttpLoggingInterceptor` en Logcat).
- [ ] La sesión persiste al reiniciar la app y se borra con logout.
- [ ] Back desde Main no vuelve al Login (se usa `popUpTo(inclusive = true)`).

---

## Paso 13 — Errores comunes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Unresolved reference: ksp` | Falta el plugin KSP o el `ksp(...)` | Verifica `alias(libs.plugins.ksp)` en ambos Gradle y `ksp(libs.hilt.android.compiler)` en `app`. |
| `The 'org.jetbrains.kotlin.android' plugin is no longer required since AGP 9.0` | Plugin de Kotlin aplicado con AGP 9+ | Quita `alias(libs.plugins.kotlin.android)` del Gradle raíz y de `app` (Kotlin ya viene integrado en AGP). |
| `[Compose] Compiler version mismatch` | Compose Compiler distinto de Kotlin | `kotlin-compose` y `kotlin-serialization` deben ser `2.3.20` (AGP 9 trae el compilador Kotlin integrado). |
| `requires libraries and applications ... compile against version 37.1 or later` | Compose `1.13.0` con `compileSdk 37.0` | Usa `version = release(37) { minorApiLevel = 1 }` (o `37.2`) e instala ese platform. |
| `Unresolved reference 'sessionManager'` | Falta `private val` en el constructor de `MainViewModel` | Declara `private val sessionManager: SessionManager`. |
| `Unresolved reference: asConverterFactory` | Falta el converter de Retrofit | Asegura `implementation(libs.retrofit.kotlinx.serialization)`. |
| `Serializer has not been found for class` | Falta plugin de serialization | Aplica `alias(libs.plugins.kotlin.serialization)` en `app`. |
| `401 Unauthorized` en el login | Contraseña equivocada o usuario bloqueado | Repite el `curl` del paso 0; revisa `e.message` en Logcat. |
| `401 Unauthorized` en `/users/me` | Falta la cabecera `Authorization` o el token expiró | Confirma que `AuthInterceptor` esté en el `OkHttpClient` y que `sessionManager.currentToken()` no sea null; activa el `HttpLoggingInterceptor`. |
| Hilt: `cannot find generated component` / `HiltActivity` no inyecta | Falta `@HiltAndroidApp` o `@AndroidEntryPoint` | Revisa Application y MainActivity; luego limpia (`./gradlew clean`). |
| Al reiniciar vuelve a Login | El token no se guardó | Confirma que `sessionManager.save(...)` se llama antes de emitir `loginSuccess`. |
| `Incompatible JVM target` | Java 11 configurado | Sube `compileOptions` a `VERSION_17` (paso 1.3). |
| Dos barras superpuestas | Tema con `DarkActionBar` | Cambia el `parent` a `NoActionBar` en ambos `themes.xml`. |

---

## Paso 14 — Siguientes pasos (después de que esto funcione)

- [ ] **Renovación de token / manejo de 401**: el interceptor ya envía `Bearer <token>`; agregar un interceptor que detecte 401, limpie la sesión y vuelva a Login (o implemente refresh si el backend lo soporta).
- [ ] **Room offline-first real**: guardar el `User` en Room y mostrar el perfil cacheado cuando no haya red, siguiendo `GUIA.md` sección 2.
- [ ] **Navegación type-safe**: migrar de rutas `"login"` / `"home"` a `@Serializable` + `composable<LoginRoute>()`, como sugiere `GUIA.md` sección 1.
- [ ] **Multi-módulo**: cuando el login esté estable, extraer `core/` y `features/` a módulos Gradle independientes según `GUIA.md` sección 2.
- [ ] **Seguridad**: no guardes contraseñas; la contraseña de `GUIA.md` está enmascarada a propósito. El token se guarda en DataStore Preferences, que **no está cifrado**: si manejaras datos sensibles, usa Keystore / una solución cifrada en lugar de asumir que DataStore es seguro por sí mismo.

---

### Nota final

Este documento es la receta, **validada compilando una copia temporal del proyecto y ya ejecutada en este proyecto (`app`) siguiendo únicamente sus pasos**: `./gradlew :app:assembleDebug` y `./gradlew :app:installDebug` terminaron en `BUILD SUCCESSFUL` sin warnings, la app se abrió en `emulator-5554` y el Home mostró el perfil de `/users/me` (`Sesión iniciada`, `Bienvenido, claudiodcv`, `Nombre: Claudio Viajando`, `Usuario: @claudiodcv`, `Email: claudio.dcv@gmail.com`, `Teléfono: —`, `Roles: superadmin`). Los archivos de código de esta carpeta son los generados por la guía; el proyecto `claudio` no fue modificado.
