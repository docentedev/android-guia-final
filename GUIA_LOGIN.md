# Guía paso a paso: Login → Main Screen (Android, Compose, MVVM, Hilt, Retrofit)

Esta guía es **para que tú la ejecutes**: yo solo la escribo. No modifiqué ningún archivo del proyecto. Cada paso dice qué archivo crear o editar y qué contenedor pegar.

**Estado real del proyecto al escribir esta guía** (`/Users/claudio.viajando/src/personales/app`):

- Es un proyecto Android con un solo módulo `:app`, `package com.viajando.app`, AGP `9.4.1`, `compileSdk 37` (se usa `37.1` por Compose `1.13.0`), `minSdk 27`.
- **No tiene Kotlin, ni Compose, ni `MainActivity`**: hay que crearlos desde cero.
- Sí tiene `themes.xml` (MaterialComponents con `DarkActionBar`) y el `AndroidManifest.xml` sin activity declarada.

**Resultado al terminar:** pantalla de Login → si el API responde 200, guarda el token en DataStore → navega a Main ya autenticado → al cerrar y reabrir la app entra directo a Main (sesión persistida).

**Versiones** verificadas en Maven Central / Google Maven el 2026-11-26: Kotlin `2.3.20`, KSP `2.3.14` (compilado con Kotlin 2.3.20), Compose BOM `2026.11.01`, Hilt `2.60.1`, Navigation Compose `2.10.2`, Lifecycle `2.11.1`, DataStore `1.3.0`, Retrofit `3.0.0`, OkHttp `4.12.0` (la versión soportada por Retrofit 3), kotlinx-serialization `1.13.0`, Coroutines `1.11.0`.

**Importante con AGP 9.4.1:** Kotlin viene integrado en el plugin de Android, así que **no se aplica** `org.jetbrains.kotlin.android`. Compose `1.13.0` (del BOM indicado) exige `compileSdk 37.1+`. La receta de abajo ya incluye ambos ajustes y fue validada con `./gradlew :app:assembleDebug` en una copia del proyecto: termina en `BUILD SUCCESSFUL` sin warnings.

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

---

## Paso 2 — Configurar Application, Manifest y tema

### 2.1 Crear `app/src/main/java/com/viajando/app/AppApplication.kt`

```kotlin
package com.viajando.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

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
│   │   └── RepositoryModule.kt    (paso 6)
│   ├── network/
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
│       ├── MainViewModel.kt       (paso 8)
│       └── MainScreen.kt          (paso 8)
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

@Serializable
data class LoginResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String,
    @SerialName("expires_in") val expiresIn: Long,
    val user: UserDto
)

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

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        // Para debug: .addInterceptor(HttpLoggingInterceptor().apply {
        //     level = HttpLoggingInterceptor.Level.BODY
        // })
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
        return Retrofit.Builder()
            .baseUrl("https://app.claudioviajando.com/api/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
}
```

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
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

data class Session(
    val token: String,
    val username: String
)

@Singleton
class SessionManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val dataStore = context.sessionDataStore
    private val tokenKey = stringPreferencesKey("access_token")
    private val usernameKey = stringPreferencesKey("username")

    val session: Flow<Session> = dataStore.data.map { prefs ->
        Session(
            token = prefs[tokenKey].orEmpty(),
            username = prefs[usernameKey].orEmpty()
        )
    }

    suspend fun save(token: String, username: String) {
        dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[usernameKey] = username
        }
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(usernameKey)
        }
    }
}
```

> El `private val Context.sessionDataStore` **debe ser top-level** (fuera de la clase), tal como está escrito. Esto es lo que permite que la sesión sobreviva a rotación de pantalla y a cierre de la app. El uso de `@param:ApplicationContext` evita el aviso de Kotlin 2.3 sobre el destino de la anotación.

---

## Paso 6 — Dominio y repositorio

### 6.1 `features/login/domain/User.kt`

```kotlin
package com.viajando.app.features.login.domain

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

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<User> = runCatching {
        val response = authApi.login(LoginRequest(username, password))

        // Guardamos la sesión ANTES de devolver el resultado: así la navegación
        // a Main nunca ocurre sin token persistido.
        sessionManager.save(response.accessToken, response.user.username)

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
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
```

---

## Paso 7 — Feature Login (UiState + ViewModel + Screen)

### 7.1 `features/login/presentation/LoginUiState.kt`

```kotlin
package com.viajando.app.features.login.presentation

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

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _loginSuccess = MutableSharedFlow<Unit>(replay = 1)
    val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun login() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = authRepository.login(
                username = _uiState.value.username.trim(),
                password = _uiState.value.password
            )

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

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val passwordFieldState = rememberTextFieldState()

    LaunchedEffect(Unit) {
        snapshotFlow { passwordFieldState.text.toString() }
            .collect { viewModel.onPasswordChanged(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.loginSuccess.collect { onLoginSuccess() }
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
                text = "Iniciar sesión",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChanged,
                label = { Text("Usuario o correo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            OutlinedSecureTextField(
                state = passwordFieldState,
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = viewModel::login,
                enabled = !state.isLoading &&
                    state.username.isNotBlank() &&
                    state.password.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isLoading) "Ingresando..." else "Iniciar sesión")
            }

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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    val username: StateFlow<String> = sessionManager.session
        .map { it.username }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _loggedOut = MutableSharedFlow<Unit>()
    val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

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

@Composable
fun MainScreen(
    onLogout: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val username by viewModel.username.collectAsStateWithLifecycle()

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

            Button(
                onClick = { /* aquí tu primera pantalla autenticada */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continuar")
            }

            Spacer(Modifier.height(8.dp))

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

@HiltViewModel
class SessionViewModel @Inject constructor(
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

@Composable
fun AppNavigation(
    viewModel: SessionViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    var startDestination by remember { mutableStateOf<String?>(null) }

    // Decidimos la pantalla inicial leyendo el token guardado.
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

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}
```

---

## Paso 10 — Compilar y probar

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
4. Mata la app desde el administrador de tareas y vuelve a abrirla: debe entrar **directo a Main**.
5. Pulsa **Cerrar sesión**: vuelve a Login. Mata y reabre: debe pedir login otra vez.

- [ ] Si algo falla, mir logs:

```bash
adb logcat | grep -E "AndroidRuntime|OkHttp|App"
```

---

## Paso 11 — Checklist de verificación

- [ ] `curl` al login devuelve 200 con `access_token`.
- [ ] `Sync Now` sin errores de plugins ni de versiones.
- [ ] `./gradlew :app:assembleDebug` termina en `BUILD SUCCESSFUL`.
- [ ] Login muestra error legible si las credenciales están mal (no se cuelga).
- [ ] El botón se deshabilita mientras `isLoading = true`.
- [ ] Main se ve sin action bar duplicada.
- [ ] La sesión persiste al reiniciar la app y se borra con logout.
- [ ] Back desde Main no vuelve al Login (se usa `popUpTo(inclusive = true)`).

---

## Paso 12 — Errores comunes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `Unresolved reference: ksp` | Falta el plugin KSP o el `ksp(...)` | Verifica `alias(libs.plugins.ksp)` en ambos Gradle y `ksp(libs.hilt.android.compiler)` en `app`. |
| `The 'org.jetbrains.kotlin.android' plugin is no longer required since AGP 9.0` | Plugin de Kotlin aplicado con AGP 9+ | Quita `alias(libs.plugins.kotlin.android)` del Gradle raíz y de `app` (Kotlin ya viene integrado en AGP). |
| `[Compose] Compiler version mismatch` | Compose Compiler distinto de Kotlin | `kotlin-compose` y `kotlin-serialization` deben ser `2.3.20` (AGP 9 trae el compilador Kotlin integrado). |
| `requires libraries and applications ... compile against version 37.1 or later` | Compose `1.13.0` con `compileSdk 37.0` | Usa `version = release(37) { minorApiLevel = 1 }` (o `37.2`) e instala ese platform. |
| `Unresolved reference 'sessionManager'` | Falta `private val` en el constructor de `MainViewModel` | Declara `private val sessionManager: SessionManager`. |
| `Unresolved reference: asConverterFactory` | Falta el converter de Retrofit | Asegura `implementation(libs.retrofit.kotlinx.serialization)`. |
| `Serializer has not been found for class` | Falta plugin de serialization | Aplica `alias(libs.plugins.kotlin.serialization)` en `app`. |
| `401 Unauthorized` | Contraseña equivocada o usuario bloqueado | Repite el `curl` del paso 0; revisa `e.message` en Logcat. |
| Hilt: `cannot find generated component` / `HiltActivity` no inyecta | Falta `@HiltAndroidApp` o `@AndroidEntryPoint` | Revisa Application y MainActivity; luego limpia (`./gradlew clean`). |
| Al reiniciar vuelve a Login | El token no se guardó | Confirma que `sessionManager.save(...)` se llama antes de emitir `loginSuccess`. |
| `Incompatible JVM target` | Java 11 configurado | Sube `compileOptions` a `VERSION_17` (paso 1.3). |
| Dos barras superpuestas | Tema con `DarkActionBar` | Cambia el `parent` a `NoActionBar` en ambos `themes.xml`. |

---

## Paso 13 — Siguientes pasos (después de que esto funcione)

- [ ] **Interceptor de autenticación**: en `NetworkModule`, agregar un `Authorization: Bearer <token>` a las rutas protegidas (inyecta `SessionManager` en el `OkHttpClient`; evita `runBlocking` leyendo el token desde un proveedor en memoria sincronizado con DataStore).
- [ ] **Room offline-first real**: guardar el `User` en Room y mostrar el perfil cacheado cuando no haya red, siguiendo `GUIA.md` sección 2.
- [ ] **Navegación type-safe**: migrar de rutas `"login"` / `"home"` a `@Serializable` + `composable<LoginRoute>()`, como sugiere `GUIA.md` sección 1.
- [ ] **Multi-módulo**: cuando el login esté estable, extraer `core/` y `features/` a módulos Gradle independientes según `GUIA.md` sección 2.
- [ ] **Seguridad**: no guardes contraseñas; la contraseña de `GUIA.md` está enmascarada a propósito. El token se guarda en DataStore Preferences, que **no está cifrado**: si manejaras datos sensibles, usa Keystore / una solución cifrada en lugar de asumir que DataStore es seguro por sí mismo.

---

### Nota final

Este documento es la receta, **validada compilando una copia temporal del proyecto**: con los ajustes aquí indicados, `./gradlew :app:assembleDebug` termina en `BUILD SUCCESSFUL` sin warnings. No se modificó ningún archivo de código de tu proyecto: los únicos cambios en tus carpetas son `GUIA.md` y este `GUIA_LOGIN.md`.
