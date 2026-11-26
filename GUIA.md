Para construir una aplicación Android moderna, **offline-first**, robusta y escalable siguiendo la arquitectura **MVVM**, **Clean Architecture** (o modularización por capas/características) y **Jetpack Compose**, aquí tienes la guía completa con la selección de librerías, la estructura de proyecto modularizada, las reglas de nombrado y cómo organizar el módulo de **Login**.

---

### 1. Selección de Librerías (Tech Stack)

Para cumplir con todos tus requisitos, este es el stack estándar de la industria respaldado por Google:

* **Inyección de Dependencias:** **Hilt (Dagger Hilt)**. Es el estándar para Android moderno.
* **Base de Datos Local (Offline):** **Room**. Excelente integración con Corrutinas y Flow.
* **Red (API REST):** **Retrofit2** + **OkHttp3**. Con `Kotlinx Serialization` o `Gson` para el parseo de JSON.
* **Gestión de Estado (MVVM):** **Jetpack ViewModel** + **Kotlin Coroutines** + **Kotlin Flows** (`StateFlow` para el `uiState`).
* **UI & Componentes Reutilizables:** **Jetpack Compose** + **Material Design 3**.
* **Navegación:** **Jetpack Navigation Compose**. Permite navegar entre pantallas de forma tipada (Type-Safe Navigation con Kotlin Serialization).

---

### 2. Estructura del Proyecto (Modularización por Features)

Para lograr una arquitectura escalable donde los módulos sean independientes, utilizaremos **Multi-módulos**. Dividiremos los módulos en dos tipos principales: **Core/Data** (compartidos) y **Features** (independientes por funcionalidad, empezando por `login`).

```text
MiProyecto/
│
├── app/                      # Módulo principal (Application, NavHost global)
│
├── core/                     # Módulos compartidos transversales
│   ├── network/              # Configuración de Retrofit, OkHttp, interceptores
│   ├── database/             # Instancia de Room Database compartida (si aplica) o por feature
│   └── ui/                   # Componentes visuales genéricos (Design System estilo React)
│
└── features/                 # Módulos de funcionalidad (Features)
    └── login/                # Módulo independiente de Login
        ├── data/             # Repositorios, DataSource Local (Room) y Remoto (Retrofit)
        ├── domain/           # Modelos de dominio, UseCases (si usas Clean Architecture)
        └── presentation/     # Pantallas (Screens), ViewModels y su uiState con Jetpack Compose

```

---

### 3. Reglas de Nombrado (Naming Conventions)

Para mantener la consistencia en todo el código, aplica estas reglas:

* **Paquetes:** En minúsculas y sin guiones bajos (ej: `com.tuempresa.login.presentation`).
* **Activities / NavHost:** Sufijo `Activity` (ej: `MainActivity`).
* **Jetpack Compose Screens:** Sufijo `Screen` (ej: `LoginScreen`). Los componentes reutilizables pequeños llevan sustantivos directos (ej: `AppButton`, `AppTextField`).
* **ViewModels:** Nombre de la feature + `ViewModel` (ej: `LoginViewModel`).
* **UI State:** Nombre de la feature + `UiState` (ej: `LoginUiState`). Debe ser una clase inmutable o sealed interface.
* **Room (Bases de datos):**
    * Entidades: Sufijo `Entity` (ej: `UserEntity`).
    * DAOs: Sufijo `Dao` (ej: `UserDao`).
    * Base de datos: Sufijo `Database` (ej: `AppDatabase`).
* **Retrofit (Red):**
    * Modelos de red (DTOs): Sufijo `Response` o `Dto` (ej: `UserLoginResponse`).
    * Interfaces API: Sufijo `Api` o `ApiService` (ej: `AuthApi`).
* **Repositorios:** Sufijo `Repository` para la interfaz y `RepositoryImpl` para la implementación.

---

### 4. Ejemplo Práctico: El Módulo `login`

Dentro de tu módulo `features/login`, la estructura interna y los componentes clave se organizan de la siguiente manera:

#### A. Presentation (`LoginUiState` + `LoginViewModel` + `LoginScreen`)

El `uiState` se maneja mediante un `StateFlow` reactivo que consume Compose de forma limpia.

```kotlin
// LoginUiState.kt
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false
)

// LoginViewModel.kt
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository // Inyectado con Hilt
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, errorMessage = null) }
    }

    fun onPasswordChanged(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun login() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Lógica Offline-First (ej: verificar local o consumir API)
                loginRepository.login(uiState.value.email, uiState.value.password)
                _uiState.update { it.copy(isLoading = false, isLoginSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
            }
        }
    }
}

// LoginScreen.kt (Vista con Jetpack Compose)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Si el login es exitoso, navegamos a la siguiente pantalla
    LaunchedEffect(state.isLoginSuccess) {
        if (state.isLoginSuccess) {
            onNavigateToHome()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onEmailChanged(it) },
            label = { Text("Correo electrónico") }
        )
        // ... Campos adicionales y Botón
        Button(
            onClick = { viewModel.login() },
            enabled = !state.isLoading
        ) {
            Text(if (state.isLoading) "Cargando..." else "Iniciar Sesión")
        }
        
        state.errorMessage?.let { error ->
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }
    }
}

```

#### B. Navegación Simple con Navigation Compose

En el módulo principal (`app`) o en el coordinador de navegación del feature, defines las rutas de forma sencilla:

```kotlin
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login_screen") {
        composable("login_screen") {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate("home_screen") {
                        // Limpiamos el backstack para que el usuario no pueda volver al login con "atrás"
                        popUpTo("login_screen") { inclusive = true }
                    }
                }
            )
        }
        composable("home_screen") {
            // HomeScreen()
        }
    }
}

---

### 5. Referencia de la API de Login

#### Curl

```curl
curl --url 'https://app.claudioviajando.com/api/auth/login' \
  -H 'Content-Type: application/json' \
  --data-raw '{"username":"claudio.dcv@gmail.com","password":"***********"}'
```

#### Response

```json
{
    "access_token": "jwtTokenString",
    "token_type": "Bearer",
    "expires_in": 43200,
    "user": {
        "id": "1",
        "username": "claudiodcv",
        "email": "claudio.dcv@gmail.com",
        "nombre": "Claudio",
        "apellido": "Viajando",
        "fecha_nacimiento": "1988-01-01T00:00:00.000Z",
        "telefono": null,
        "roles": [
            "superadmin"
        ]
    }
}
```

#### JWT Token String

```json
{
  "username": "claudiodcv",
  "roles": [
    "superadmin"
  ],
  "tv": 0,
  "iss": "https://app.claudioviajando.com",
  "sub": "1",
  "iat": 1795725686,
  "exp": 1795768886
}
```