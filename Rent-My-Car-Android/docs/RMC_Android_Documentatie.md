# RMC Android Applicatie
## Ontwerpdocument, Testen en Realisatie
### Jetpack Compose Frontend Applicatie

---

## Inhoudsopgave

1. [Introductie](#1-introductie)
2. [Architectuur Overzicht](#2-architectuur-overzicht)
3. [Technische Stack](#3-technische-stack)
4. [Design Patterns in Kotlin](#4-design-patterns-in-kotlin)
   - 4.1 [Repository Pattern](#41-repository-pattern)
   - 4.2 [ViewModel Pattern](#42-viewmodel-pattern)
   - 4.3 [Observer Pattern](#43-observer-pattern)
   - 4.4 [Builder Pattern - Ktor Client](#44-builder-pattern---ktor-client)
5. [Feature Implementaties](#5-feature-implementaties)
   - 5.1 [Authentication (Login & Register)](#51-authentication-login--register)
   - 5.2 [User Profile Management](#52-user-profile-management)
   - 5.3 [Car CRUD Operations](#53-car-crud-operations)
6. [Compose UI Componenten](#6-compose-ui-componenten)
7. [State Management](#7-state-management)
8. [Navigatie Structuur](#8-navigatie-structuur)
9. [API Integratie](#9-api-integratie)
10. [Dependency Injection met Koin](#10-dependency-injection-met-koin)
11. [Toekomstige Uitbreidingen](#11-toekomstige-uitbreidingen)

---

## 1. Introductie

De RMC (Rent My Car) Android applicatie is een moderne, native Android applicatie gebouwd met Jetpack Compose. Deze applicatie biedt gebruikers de mogelijkheid om auto's te beheren (toevoegen, bewerken, verwijderen), in te loggen, te registreren en hun profiel te beheren. De applicatie communiceert met een RESTful API backend en implementeert moderne Android development best practices.

### Projectdoelen

- Een intuïtieve en responsieve gebruikersinterface bouwen met Jetpack Compose
- Implementeren van CRUD operaties voor Cars en Users
- Authenticatie en autorisatie met JWT tokens
- Clean Architecture met duidelijke scheiding van lagen
- Dependency Injection met Koin
- Toepassen van moderne design patterns en best practices

---

## 2. Architectuur Overzicht

De RMC applicatie volgt een **Clean Architecture** gebaseerd op de MVVM (Model-View-ViewModel) pattern, gecombineerd met Jetpack Compose voor de UI layer. Deze architectuur zorgt voor een duidelijke scheiding van verantwoordelijkheden en maakt de code testbaar en onderhoudbaar.

### Project Structuur

```
rentmycar/app/
├── core/                    # Shared utilities en configuraties
│   ├── auth/               # Authentication state management
│   ├── di/                 # Koin dependency injection modules
│   ├── network/            # Network utilities (ErrorHandler, NetworkResult)
│   ├── storage/            # Local storage (TokenManager, UserManager, DataStore)
│   ├── ui/                 # Shared UI components en theme
│   └── utils/              # Utility functions en constants
├── data/                    # Data layer
│   ├── api/                # API interfaces (Ktor)
│   ├── dto/                # Data Transfer Objects
│   ├── mapper/             # DTO to Domain mappers
│   └── repository/         # Repository implementations
├── domain/                  # Domain layer
│   ├── model/              # Domain models
│   ├── repository/         # Repository interfaces
│   └── usecase/            # Use cases
├── navigation/              # Navigation setup
└── presentation/            # UI layer
    ├── cars/               # Car screens en ViewModels
    ├── common/             # Base ViewModel
    ├── login/              # Login screen en ViewModel
    ├── main/               # Main screen met bottom navigation
    ├── profile/            # Profile screens en ViewModels
    └── register/           # Register screen en ViewModel
```

### Architectuur Lagen

| Laag | Beschrijving |
|------|-------------|
| **UI Layer (Composables)** | Jetpack Compose screens en components die de gebruikersinterface vormen. Deze laag is volledig declaratief en reageert op state changes. |
| **ViewModel Layer** | ViewModels beheren de UI state en business logic. Ze overleven configuration changes en bieden een clean API voor de UI layer. |
| **UseCase Layer** | Use cases bevatten de business logic en coördineren tussen ViewModels en Repositories. |
| **Repository Layer** | Repositories abstraheren data sources (API, local storage) en bieden een single source of truth voor data. |
| **Data Layer** | API clients (Ktor), local storage (DataStore), en data models. Deze laag handelt alle data operaties af. |

### Data Flow

De data flow in de applicatie volgt een unidirectionele pattern:

```
1. User interactie in Composable (UI Event)
       ↓
2. Event wordt doorgegeven aan ViewModel
       ↓
3. ViewModel roept UseCase aan
       ↓
4. UseCase roept Repository functie aan
       ↓
5. Repository communiceert met API/local storage
       ↓
6. Data wordt geretourneerd naar ViewModel
       ↓
7. ViewModel update de UI State
       ↓
8. Composable recomposeert met nieuwe state
```

---

## 3. Technische Stack

### Core Technologies

| Technologie | Versie | Beschrijving |
|-------------|--------|--------------|
| **Kotlin** | Latest | Primaire programmeertaal |
| **Jetpack Compose** | BOM 2024+ | Moderne UI toolkit |
| **Android SDK** | 26-36 | Min SDK 26, Target SDK 36 |
| **Gradle** | 8.x | Build system met Kotlin DSL |

### Key Dependencies

#### Networking
- **Ktor Client Android**: HTTP client voor API calls
- **Ktor Content Negotiation**: JSON serialization
- **Ktor Auth**: Bearer token authenticatie
- **Kotlinx Serialization**: JSON parsing

#### Dependency Injection
- **Koin Android**: Lightweight DI framework
- **Koin Compose**: Compose integration

#### Asynchronous Programming
- **Kotlin Coroutines**: Asynchrone operaties en threading
- **Coroutines Android**: Android-specific coroutine support

#### UI & Navigation
- **Compose UI BOM**: Core Compose libraries
- **Material 3**: Material Design components
- **Navigation 3**: Type-safe navigation (nieuwste library)
- **Coil**: Image loading library

#### Storage
- **DataStore Preferences**: Modern key-value storage
- **Security Crypto**: Encrypted SharedPreferences voor tokens
- **Room**: Local database (prepared)

#### Lifecycle & ViewModel
- **Lifecycle Runtime**: Lifecycle-aware components
- **ViewModel Compose**: ViewModel integration voor Compose

---

## 4. Design Patterns in Kotlin

In de RMC applicatie zijn verschillende design patterns toegepast om de code maintainable, testbaar en schaalbaar te maken.

### 4.1 Repository Pattern

Het Repository Pattern abstraheert de data access layer en biedt een clean API voor data operaties. Dit pattern wordt gebruikt in de `CarRepositoryImpl` en `AuthRepositoryImpl`.

#### Interface Definitie

```kotlin
// domain/repository/CarRepository.kt
interface CarRepository {
    suspend fun getAllCars(): NetworkResult<List<Car>>
    suspend fun getCarById(id: Int): NetworkResult<Car>
    suspend fun createCar(...): NetworkResult<Int>
    suspend fun updateCar(...): NetworkResult<Unit>
    suspend fun deleteCar(id: Int): NetworkResult<Unit>
}
```

#### Implementatie

```kotlin
// data/repository/CarRepositoryImpl.kt
class CarRepositoryImpl(
    private val carApi: CarApi,
    private val carMapper: CarMapper,
    private val errorHandler: ErrorHandler
) : CarRepository {
    
    override suspend fun getAllCars(): NetworkResult<List<Car>> {
        return errorHandler.handleRequest {
            val response = carApi.getAllCars()
            carMapper.toDomainList(response)
        }
    }
    
    override suspend fun getCarById(id: Int): NetworkResult<Car> {
        return errorHandler.handleRequest {
            val response = carApi.getCarById(id)
            carMapper.toDomain(response)
        }
    }
    
    override suspend fun createCar(
        licensePlate: String,
        brand: String,
        type: String,
        model: String,
        transmission: String,
        latitude: Double,
        longitude: Double,
        pricePerHour: Double,
        ownerId: Int
    ): NetworkResult<Int> {
        return errorHandler.handleRequest {
            val request = CreateCarRequest(
                licensePlate = licensePlate,
                brand = brand,
                type = type,
                model = model,
                transmission = transmission,
                latitude = latitude,
                longitude = longitude,
                pricePerHour = pricePerHour,
                ownerId = ownerId
            )
            val response = carApi.createCar(request)
            response.id
        }
    }
    
    override suspend fun deleteCar(id: Int): NetworkResult<Unit> {
        return errorHandler.handleRequest {
            carApi.deleteCar(id)
        }
    }
}
```

#### Voordelen

- **Scheiding van concerns**: Business logic gescheiden van data access
- **Testbaarheid**: Repositories kunnen gemakkelijk gemocked worden
- **Single source of truth** voor data
- **Flexibiliteit**: Data source kan eenvoudig worden gewisseld
- **Error handling** op één centrale plek via `ErrorHandler`

---

### 4.2 ViewModel Pattern

Het ViewModel Pattern houdt UI-gerelateerde data vast die configuration changes (zoals screen rotations) overleeft. Alle ViewModels extenden van een `BaseViewModel` voor consistente error handling.

#### Base ViewModel

```kotlin
// presentation/common/BaseViewModel.kt
abstract class BaseViewModel<S : BaseUiState> : ViewModel() {
    
    protected abstract val _uiState: MutableStateFlow<S>
    val uiState: StateFlow<S> get() = _uiState.asStateFlow()
    
    abstract fun clearError()
}

interface BaseUiState {
    val isLoading: Boolean
    val error: String?
}
```

#### Implementatie - CarsViewModel

```kotlin
// presentation/cars/CarsViewModel.kt
class CarsViewModel(
    private val getAllCarsUseCase: GetAllCarsUseCase,
    private val deleteCarUseCase: DeleteCarUseCase,
    private val userManager: UserManager
) : BaseViewModel<CarsUiState>() {

    override val _uiState = MutableStateFlow(CarsUiState())
    
    private var currentUserId: Int? = null

    init {
        loadCurrentUser()
        loadCars()
    }
    
    private fun loadCurrentUser() {
        viewModelScope.launch {
            currentUserId = userManager.getUser()?.id
            _uiState.value = _uiState.value.copy(currentUserId = currentUserId)
        }
    }

    fun loadCars() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            when (val result = getAllCarsUseCase()) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        cars = result.data,
                        isLoading = false
                    )
                }
                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is NetworkResult.Loading -> {}
            }
        }
    }
    
    fun deleteCar(carId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDeleting = true, error = null)
            
            when (val result = deleteCarUseCase(carId)) {
                is NetworkResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        deleteSuccess = true
                    )
                    loadCars() // Refresh lijst
                }
                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        error = result.message
                    )
                }
                is NetworkResult.Loading -> {}
            }
        }
    }

    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class CarsUiState(
    val cars: List<Car> = emptyList(),
    val currentUserId: Int? = null,
    override val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val deleteSuccess: Boolean = false,
    override val error: String? = null
) : BaseUiState
```

#### Voordelen

- **Overleeft configuration changes** (screen rotation)
- **Lifecycle-aware**: automatische cleanup via `viewModelScope`
- **UI state is gecentraliseerd** en immutable
- **Clear separation** tussen UI en business logic
- **Consistent error handling** via BaseViewModel

---

### 4.3 Observer Pattern

Het Observer Pattern wordt gebruikt via Kotlin `StateFlow` in Jetpack Compose. StateFlow observeert state changes en triggert automatisch UI recomposition.

#### Implementatie in LoginViewModel

```kotlin
// presentation/login/LoginViewModel.kt
class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val userManager: UserManager
) : BaseViewModel<LoginUiState>() {

    override val _uiState = MutableStateFlow(LoginUiState())

    fun login(username: String, password: String) {
        viewModelScope.launch {
            // Start loading en clear oude error
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            when (val result = loginUseCase(username, password)) {
                is NetworkResult.Success -> {
                    userManager.saveUser(result.data)
                    _uiState.value = LoginUiState(
                        isLoading = false,
                        user = result.data,
                        error = null,
                        isLoggedIn = true
                    )
                }
                is NetworkResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
                is NetworkResult.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                }
            }
        }
    }

    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class LoginUiState(
    override val isLoading: Boolean = false,
    override val error: String? = null,
    val user: User? = null,
    val isLoggedIn: Boolean = false
) : BaseUiState
```

#### Compose UI observeert automatisch state changes

```kotlin
// presentation/login/LoginScreen.kt
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    // Observe state - UI recomposeert automatisch bij changes
    val uiState by viewModel.uiState.collectAsState()

    // Navigate bij succesvolle login
    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn && uiState.user != null) {
            onLoginSuccess()
        }
    }
    
    // Show error dialog
    if (uiState.error != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Login error") },
            text = { Text(uiState.error ?: "") },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }
    
    // UI content...
}
```

#### Voordelen

- **Automatische UI updates** bij state changes
- **Reactive programming**: declaratieve UI
- **Thread-safe**: StateFlow is thread-safe by design
- **Memory efficient**: alleen active observers krijgen updates

---

### 4.4 Builder Pattern - Ktor Client

Het Builder Pattern wordt gebruikt in de Ktor library voor het configureren van de HTTP client. Dit pattern maakt het mogelijk om complexe objecten stap voor stap te construeren.

#### Implementatie in NetworkModule

```kotlin
// core/di/NetworkModule.kt
val networkModule = module {
    
    // JSON serializer configuratie
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            isLenient = true
            prettyPrint = BuildConfig.DEBUG
        }
    }
    
    // Ktor HttpClient met Builder Pattern
    single {
        HttpClient(Android) {
            // Base URL configuratie
            defaultRequest {
                url(Constants.BASE_URL)
                contentType(ContentType.Application.Json)
            }

            // Timeout configuratie
            install(HttpTimeout) {
                requestTimeoutMillis = Constants.API_TIMEOUT * 1000
                connectTimeoutMillis = Constants.API_TIMEOUT * 1000
                socketTimeoutMillis = Constants.API_TIMEOUT * 1000
            }

            // Content negotiation voor JSON
            install(ContentNegotiation) {
                json(get())
            }

            // Logging voor debugging
            install(Logging) {
                logger = object : Logger {
                    override fun log(message: String) {
                        if (BuildConfig.DEBUG) {
                            println("Ktor: $message")
                        }
                    }
                }
                level = if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.NONE
            }

            // Bearer token authenticatie
            install(Auth) {
                bearer {
                    loadTokens {
                        val tokenManager: TokenManager = get()
                        val accessToken = tokenManager.getAccessToken()

                        if (accessToken != null) {
                            BearerTokens(
                                accessToken = accessToken,
                                refreshToken = ""
                            )
                        } else {
                            null
                        }
                    }
                }
            }
        }
    }
}
```

#### Voordelen van Builder Pattern

- **Fluent interface**: leesbare en chainbare configuratie
- **Optionele parameters**: alleen wat nodig is configureren
- **Flexibiliteit**: makkelijk om configuratie aan te passen
- **Plugin systeem**: Ktor plugins kunnen modulair worden toegevoegd

---

## 5. Feature Implementaties

### 5.1 Authentication (Login & Register)

De authenticatie module handelt gebruikerslogin en registratie af met JWT token-based authenticatie.

#### Features

- ✅ User Login met JWT authenticatie
- ✅ User Registration met validatie
- ✅ Token management (secure opslag met EncryptedSharedPreferences)
- ✅ Auto-login bij app herstart (token check)
- ✅ Logout functionaliteit

#### Belangrijkste Componenten

| Component | Beschrijving |
|-----------|-------------|
| `LoginScreen.kt` | Login UI met username/password velden |
| `LoginViewModel.kt` | Login logic en state management |
| `RegisterScreen.kt` | Registratie UI |
| `RegisterViewModel.kt` | Registratie logic |
| `AuthRepositoryImpl.kt` | API calls voor auth |
| `TokenManager.kt` | Secure token opslag |
| `UserManager.kt` | User data opslag |

#### Login Flow

```
1. User vult username en password in
2. LoginViewModel.login() wordt aangeroepen
3. LoginUseCase roept AuthRepository.login() aan
4. AuthRepository stuurt request naar API
5. Bij succes: token wordt opgeslagen in TokenManager
6. User data wordt opgeslagen in UserManager
7. UI navigeert naar Cars screen
```

---

### 5.2 User Profile Management

De profile module biedt functionaliteit voor het bekijken en bewerken van gebruikersgegevens.

#### Features

- ✅ Profile weergave (username, email, bonus points, role)
- ✅ Profile bewerken (username, email)
- ✅ Logout met bevestigingsdialog

#### Belangrijkste Componenten

| Component | Beschrijving |
|-----------|-------------|
| `ProfileScreen.kt` | Profile weergave UI |
| `ProfileViewModel.kt` | Profile data laden en logout |
| `ProfileEditScreen.kt` | Profile edit formulier |
| `ProfileEditViewModel.kt` | Profile update logic |
| `UpdateProfileUseCase.kt` | Business logic voor update |

#### Profile Edit Flow

```
1. User opent ProfileEditScreen
2. Huidige user data wordt geladen uit UserManager
3. User past username/email aan
4. ProfileEditViewModel.updateProfile() wordt aangeroepen
5. UpdateProfileUseCase stuurt update naar API
6. Bij succes: UserManager wordt geüpdatet
7. Navigatie terug naar ProfileScreen
```

---

### 5.3 Car CRUD Operations

De cars module biedt volledige CRUD functionaliteit voor auto's.

#### Features

- ✅ Car listing overview
- ✅ Car toevoegen met formulier
- ✅ Car bewerken
- ✅ Car verwijderen met bevestigingsdialog
- ✅ Owner check (alleen eigen auto's bewerken/verwijderen)

#### Belangrijkste Componenten

| Component | Beschrijving |
|-----------|-------------|
| `CarsScreen.kt` | Auto overzicht met LazyColumn |
| `CarsViewModel.kt` | Cars laden en verwijderen |
| `CarFormScreen.kt` | Formulier voor add/edit |
| `CarFormViewModel.kt` | Form validation en save logic |
| `CarRepositoryImpl.kt` | API calls voor cars |

#### Car Model

```kotlin
// domain/model/Car.kt
data class Car(
    val id: Int,
    val licensePlate: String,
    val brand: String,
    val type: String,
    val model: String,
    val transmission: CarTransmission,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: Double,
    val ownerId: Int
) {
    val displayName: String
        get() = "$brand $model"
    
    val formattedPrice: String
        get() = "€%.2f/uur".format(pricePerHour)
}

enum class CarTransmission {
    AUTOMATIC,
    MANUAL;
    
    val displayName: String
        get() = when (this) {
            AUTOMATIC -> "Automaat"
            MANUAL -> "Handgeschakeld"
        }
}
```

#### Car Form Validatie

```kotlin
// presentation/cars/CarFormViewModel.kt
private fun validateForm(): Boolean {
    val state = _uiState.value
    val errors = mutableMapOf<CarFormField, String>()
    
    if (state.licensePlate.isBlank()) {
        errors[CarFormField.LICENSE_PLATE] = "Kenteken is verplicht"
    }
    if (state.brand.isBlank()) {
        errors[CarFormField.BRAND] = "Merk is verplicht"
    }
    // ... meer validatie
    
    _uiState.value = _uiState.value.copy(fieldErrors = errors)
    return errors.isEmpty()
}
```

---

## 6. Compose UI Componenten

De RMC app maakt gebruik van herbruikbare Compose componenten voor consistente UI.

### Herbruikbare Componenten

#### LoadingIndicator

```kotlin
// core/ui/components/LoadingIndicator.kt
@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp)
        )
    }
}
```

#### ErrorMessage

```kotlin
// core/ui/components/ErrorMessage.kt
@Composable
fun ErrorMessage(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = "Error",
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.error
            )
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.error
            )
            
            if (onRetry != null) {
                Button(onClick = onRetry) {
                    Text("Retry")
                }
            }
        }
    }
}
```

### Theme Configuratie

```kotlin
// core/ui/theme/Color.kt
val Primary = Color(0xFF2563EB)
val PrimaryDark = Color(0xFF1D4ED8)
val PrimaryLight = Color(0xFFDBEAFE)
val Secondary = Color(0xFF10B981)
val Background = Color(0xFFF8FAFC)
val Surface = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1E293B)
val TextSecondary = Color(0xFF64748B)
val Accent = Color(0xFFF59E0B)

// core/ui/theme/Theme.kt
@Composable
fun RentMyCarAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
```

---

## 7. State Management

State management is cruciaal in de RMC app. We gebruiken `StateFlow` voor reactive state management.

### State Management Strategie

Elke screen heeft een bijbehorende ViewModel die de state beheert. State wordt opgeslagen in een data class en is **immutable**.

```kotlin
// State definitie met BaseUiState interface
data class CarsUiState(
    val cars: List<Car> = emptyList(),
    val currentUserId: Int? = null,
    override val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val deleteSuccess: Boolean = false,
    override val error: String? = null
) : BaseUiState

// State updates via copy()
_uiState.value = _uiState.value.copy(
    cars = result.data,
    isLoading = false
)
```

### State Observeren in Compose

```kotlin
@Composable
fun CarsScreen(viewModel: CarsViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    
    when {
        uiState.isLoading -> LoadingIndicator()
        uiState.error != null -> ErrorMessage(uiState.error!!)
        uiState.cars.isEmpty() -> EmptyState()
        else -> CarsList(cars = uiState.cars)
    }
}
```

---

## 8. Navigatie Structuur

De RMC app gebruikt **Jetpack Navigation 3** voor type-safe navigatie tussen screens.

### Route Definitie

```kotlin
// navigation/Route.kt
@Serializable
sealed interface Route : NavKey {

    @Serializable
    data object Login : Route

    @Serializable
    data object Register : Route

    @Serializable
    data object Autos : Route
    
    @Serializable
    data object AutoToevoegen : Route
    
    @Serializable
    data class AutoBewerken(val carId: Int) : Route

    @Serializable
    data object Profiel : Route

    @Serializable
    data object ProfielEdit : Route
}

// Helper functies voor UI
fun Route.showBottomBar(): Boolean = when (this) {
    Route.Login, Route.Register, Route.ProfielEdit, 
    Route.AutoToevoegen, is Route.AutoBewerken -> false
    Route.Autos, Route.Profiel -> true
}
```

### Navigation Root

```kotlin
// navigation/NavigationRoot.kt
@Composable
fun NavigationRoot() {
    val authStateViewModel: AuthStateViewModel = koinInject()
    val isAuthenticated by authStateViewModel.isAuthenticated.collectAsState()

    key(isAuthenticated) {
        val initialRoute = if (isAuthenticated) Route.Autos else Route.Login
        val backStack = rememberNavBackStackSaveable(initialRoute)

        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {

                entry<Route.Login> {
                    val vm: LoginViewModel = koinViewModel()
                    LoginScreen(
                        viewModel = vm,
                        onLoginSuccess = {
                            authStateViewModel.setAuthenticated(true)
                            backStack.clear()
                            backStack.add(Route.Autos)
                        },
                        onNavigateToRegister = { backStack.add(Route.Register) }
                    )
                }

                entry<Route.Autos> {
                    MainScreen(currentRoute = Route.Autos, ...) { modifier ->
                        val vm: CarsViewModel = koinViewModel()
                        CarsScreen(
                            modifier = modifier,
                            viewModel = vm,
                            onNavigateToAddCar = { backStack.add(Route.AutoToevoegen) },
                            onNavigateToEditCar = { carId -> 
                                backStack.add(Route.AutoBewerken(carId)) 
                            }
                        )
                    }
                }
                
                // ... andere routes
            }
        )
    }
}
```

### Navigatie Diagram

```
                    ┌─────────────┐
                    │   Login     │
                    └──────┬──────┘
                           │
              ┌────────────┴────────────┐
              │                         │
              ▼                         ▼
      ┌───────────────┐         ┌───────────────┐
      │   Register    │         │    Autos      │◄──────┐
      └───────────────┘         └───────┬───────┘       │
                                        │               │
                    ┌───────────────────┼───────────────┤
                    │                   │               │
                    ▼                   ▼               │
            ┌───────────────┐   ┌───────────────┐       │
            │ AutoToevoegen │   │  AutoBewerken │       │
            └───────────────┘   └───────────────┘       │
                                                        │
                                ┌───────────────┐       │
                                │    Profiel    │───────┘
                                └───────┬───────┘
                                        │
                                        ▼
                                ┌───────────────┐
                                │  ProfielEdit  │
                                └───────────────┘
```

---

## 9. API Integratie

De RMC app communiceert met een RESTful API backend via **Ktor Client**.

### API Service Classes

```kotlin
// data/api/CarApi.kt
class CarApi(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun getAllCars(): List<CarDto> {
        return client.get("$baseUrl/cars").body()
    }
    
    suspend fun getCarById(id: Int): CarDto {
        return client.get("$baseUrl/cars/$id").body()
    }
    
    suspend fun createCar(request: CreateCarRequest): CreateCarResponse {
        return client.post("$baseUrl/cars") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }
    
    suspend fun updateCar(id: Int, request: UpdateCarRequest) {
        client.put("$baseUrl/cars/$id") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }
    
    suspend fun deleteCar(id: Int) {
        client.delete("$baseUrl/cars/$id")
    }
}

// data/api/AuthApi.kt
class AuthApi(private val client: HttpClient) {
    
    suspend fun login(request: LoginRequest): AuthResponse {
        val response: HttpResponse = client.post("login") {
            setBody(request)
        }
        return response.body()
    }

    suspend fun register(request: CreateUserRequest) {
        client.post("register") {
            setBody(request)
        }
    }

    suspend fun updateUser(userId: Int, request: UpdateUserRequest) {
        client.put("users/$userId") {
            setBody(request)
        }
    }

    suspend fun getUser(userId: Int): UserDto {
        return client.get("users/$userId").body()
    }
}
```

### Error Handling

```kotlin
// core/network/NetworkResult.kt
sealed class NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val code: Int? = null) : NetworkResult<Nothing>()
    data object Loading : NetworkResult<Nothing>()
}

// core/network/ErrorHandler.kt
class ErrorHandler(private val json: Json) {
    
    suspend fun <T> handleRequest(request: suspend () -> T): NetworkResult<T> {
        return try {
            val result = request()
            NetworkResult.Success(result)
        } catch (e: ResponseException) {
            val errorMessage = parseErrorMessage(e.response)
            NetworkResult.Error(errorMessage ?: "Request failed", e.response.status.value)
        } catch (e: SerializationException) {
            NetworkResult.Error("Invalid response format")
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Network error occurred")
        }
    }
}
```

### API Endpoints Overzicht

| Method | Endpoint | Beschrijving |
|--------|----------|--------------|
| POST | `/login` | User login |
| POST | `/register` | User registratie |
| GET | `/users/{id}` | User ophalen |
| PUT | `/users/{id}` | User updaten |
| GET | `/cars` | Alle auto's ophalen |
| GET | `/cars/{id}` | Specifieke auto ophalen |
| POST | `/cars` | Auto aanmaken |
| PUT | `/cars/{id}` | Auto updaten |
| DELETE | `/cars/{id}` | Auto verwijderen |

---

## 10. Dependency Injection met Koin

De RMC app gebruikt **Koin** als lightweight dependency injection framework.

### Module Structuur

```kotlin
// core/di/AppModule.kt
val appModules = listOf(
    networkModule,
    storageModule,
    authModule,
    profileModule,
    carModule
)

// core/di/NetworkModule.kt
val networkModule = module {
    single { Json { ignoreUnknownKeys = true } }
    single { HttpClient(Android) { /* config */ } }
    single { ErrorHandler(get()) }
}

// core/di/StorageModule.kt
val storageModule = module {
    single { TokenManager(androidContext()) }
    single { UserManager(get()) }
    single { DataStoreManager(androidContext()) }
}

// core/di/AuthModule.kt
val authModule = module {
    single { AuthApi(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get(), get()) }
    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { LogoutUseCase(get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get(), get()) }
}

// core/di/CarModule.kt
val carModule = module {
    single { CarApi(get(), Constants.BASE_URL) }
    single { CarMapper() }
    single<CarRepository> { CarRepositoryImpl(get(), get(), get()) }
    factory { GetAllCarsUseCase(get()) }
    factory { GetCarByIdUseCase(get()) }
    factory { CreateCarUseCase(get()) }
    factory { UpdateCarUseCase(get()) }
    factory { DeleteCarUseCase(get()) }
    viewModel { CarsViewModel(get(), get(), get()) }
    viewModel { CarFormViewModel(get(), get(), get(), get()) }
}
```

### Koin Gebruik in Compose

```kotlin
// ViewModel injecteren
@Composable
fun LoginScreen() {
    val viewModel: LoginViewModel = koinViewModel()
    // ...
}

// Dependency injecteren
@Composable
fun NavigationRoot() {
    val authStateViewModel: AuthStateViewModel = koinInject()
    // ...
}
```

---

## 11. Toekomstige Uitbreidingen

De volgende features kunnen in de toekomst worden toegevoegd:

| Feature | Beschrijving | Prioriteit |
|---------|-------------|------------|
| **Reservations** | Reserveringssysteem voor auto's | Hoog |
| **Bookings** | Boekingen beheren en bevestigen | Hoog |
| **Google Maps** | Locatie weergave op kaart | Medium |
| **Image Upload** | Foto's toevoegen aan auto's | Medium |
| **Push Notifications** | Notificaties voor updates | Laag |
| **Offline Mode** | Room database voor offline gebruik | Laag |
| **Dark Theme** | Volledige dark mode ondersteuning | Laag |

---

## Appendix A: Gradle Dependencies

```kotlin
// app/build.gradle.kts
dependencies {
    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Navigation 3
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    // Koin
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Ktor Client
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.auth)

    // Kotlinx
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.datetime)
    implementation(libs.kotlinx.coroutines.android)

    // Storage
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.room.runtime)

    // Image Loading
    implementation(libs.coil.compose)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

---

## Appendix B: Data Transfer Objects

```kotlin
// data/dto/AuthDtos.kt
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class CreateUserRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserDto
)

@Serializable
data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    val bonusPoints: Int,
    val role: String
)

// data/dto/CarDtos.kt
@Serializable
data class CarDto(
    val id: Int,
    val licensePlate: String,
    val brand: String,
    val type: String,
    val model: String,
    val transmission: String,
    val location: LatLongDto,
    val pricePerHour: Double,
    val ownerId: Int
)

@Serializable
data class CreateCarRequest(
    val licensePlate: String,
    val brand: String,
    val type: String,
    val model: String,
    val transmission: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: Double,
    val ownerId: Int
)
```

---

*Document gegenereerd op basis van de RMC Android applicatie codebase.*
