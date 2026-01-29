# Rent My Car - Android App

Android client for the Rent My Car peer-to-peer car rental platform.

## Tech Stack

- **Kotlin 2.2.21** | **Jetpack Compose** | **Material 3**
- **Clean Architecture** | **Koin 4.1.1** | **Navigation 3**
- **Ktor Client 3.3.2** | **Room** | **DataStore**

## Architecture

Clean Architecture: `Presentation → Domain ← Data`

- **core/**: DI modules, network, storage, UI components
- **domain/**: Business logic (models, repositories, use cases)
- **data/**: APIs, DTOs, mappers, repository implementations
- **presentation/**: ViewModels + Composable screens

## Getting Started

### Setup

1. Clone → Open in Android Studio → Sync Gradle
2. Start backend: `cd ../Rent-My-Car && ./gradlew run` (port 8081)
3. Run on emulator or device

**Config**: Emulator uses `http://10.0.2.2:8081`. Physical device: update `Constants.kt`

## Documentation

See **[docs/README.md](docs/README.md)** for architecture patterns and adding new features.

## Quick Commands

```bash
./gradlew assembleDebug  # Build
./gradlew test           # Test
```
