# RentMyCar Android Documentation

## Architecture

**Clean Architecture**: Presentation → Domain ← Data + Core (shared)

| Layer           | Responsibility                                         |
| --------------- | ------------------------------------------------------ |
| `presentation/` | ViewModels + Compose Screens                           |
| `domain/`       | Models, Repository interfaces, Use Cases               |
| `data/`         | API clients, DTOs, Mappers, Repository implementations |
| `core/`         | DI, Network, Storage, UI components, Auth state        |

---

## Core Patterns

### BaseViewModel

All ViewModels **must** extend `BaseViewModel<S>`:

```kotlin
class MyViewModel(...) : BaseViewModel<MyUiState>() {
    override val _uiState = MutableStateFlow(MyUiState())

    override fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class MyUiState(
    override val isLoading: Boolean = false,
    override val error: String? = null,
    // feature-specific fields
) : BaseUiState
```

### ErrorHandler

Always wrap API calls:

```kotlin
override suspend fun getData(): NetworkResult<Data> {
    return errorHandler.handleRequest {
        api.getData().map { mapper.toDomain(it) }
    }
}
```

### NetworkResult

Handle in ViewModel:

```kotlin
when (val result = useCase()) {
    is NetworkResult.Success -> _uiState.value = _uiState.value.copy(data = result.data, isLoading = false)
    is NetworkResult.Error -> _uiState.value = _uiState.value.copy(error = result.message, isLoading = false)
    is NetworkResult.Loading -> { }
}
```

### Global UI Components

Use these for consistency:

```kotlin
if (uiState.isLoading) {
    LoadingIndicator()
    return
}

if (uiState.error != null) {
    ErrorMessage(message = uiState.error!!, onRetry = { viewModel.retry() })
    return
}

if (uiState.items.isEmpty()) {
    EmptyState(message = "Geen items gevonden")
    return
}
```

---

## Navigation 3

### Routes

```kotlin
@Serializable
sealed interface Route : NavKey {
    @Serializable data object Login : Route
    @Serializable data object Home : Route
    @Serializable data class CarDetails(val carId: String) : Route  // with parameter
}
```

### Back Stack (survives rotation)

```kotlin
val backStack = rememberNavBackStackSaveable<Route>(Route.Login)

backStack.add(Route.Home)              // Push
backStack.removeLastOrNull()           // Pop
backStack.clear(); backStack.add(X)    // Replace root
```

### Auth-Aware Navigation

```kotlin
val isAuthenticated by authStateViewModel.isAuthenticated.collectAsState()

key(isAuthenticated) {
    val backStack = rememberNavBackStackSaveable(
        if (isAuthenticated) Route.Home else Route.Login
    )
    NavDisplay(backStack = backStack, ...)
}
```

The `key()` wrapper resets navigation when auth state changes.

---

## Koin Dependency Injection

### Module Structure

```
core/di/
├── AppModule.kt       # includes(networkModule, storageModule, authModule, ...)
├── NetworkModule.kt   # HttpClient, APIs, ErrorHandler
├── StorageModule.kt   # DataStore, TokenManager, UserManager
├── AuthModule.kt      # Auth repos, use cases, ViewModels
└── [Feature]Module.kt # Feature-specific dependencies
```

### Registration Pattern

```kotlin
val carModule = module {
    // Data layer
    single { CarApi(get()) }
    single { CarMapper() }
    single<CarRepository> { CarRepositoryImpl(get(), get(), get()) }

    // Domain layer
    factory { GetCarsUseCase(get()) }

    // Presentation layer
    viewModel { CarsViewModel(get()) }
}
```

### Usage

```kotlin
// In Composable
val viewModel: CarsViewModel = koinViewModel()

// Singleton
val authState: AuthStateViewModel = koinInject()
```

---

## Adding New Features

### Checklist

1. [ ] **Domain Model** → `domain/model/`
2. [ ] **DTO** → `data/dto/`
3. [ ] **Mapper** → `data/mapper/`
4. [ ] **API Client** → `data/api/`
5. [ ] **Repository Interface** → `domain/repository/`
6. [ ] **Repository Implementation** → `data/repository/`
7. [ ] **Use Case(s)** → `domain/usecase/`
8. [ ] **ViewModel** (extends BaseViewModel) → `presentation/[feature]/`
9. [ ] **Screen** → `presentation/[feature]/`
10. [ ] **Route** → `navigation/Route.kt`
11. [ ] **Koin Module** → `core/di/[Feature]Module.kt`
12. [ ] **NavDisplay Entry** → `navigation/NavigationRoot.kt`

---

## API Configuration

| Environment     | Base URL                    |
| --------------- | --------------------------- |
| Emulator        | `http://10.0.2.2:8081/`     |
| Physical Device | Update IP in `Constants.kt` |

Auth: JWT Bearer token auto-injected by Ktor Auth plugin.
