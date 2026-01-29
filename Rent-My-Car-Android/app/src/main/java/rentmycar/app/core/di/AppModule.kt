package rentmycar.app.core.di

/**
 * Main Koin DI modules for Rent My Car application
 *
 * Module structure:
 * - networkModule: HTTP client, APIs, error handling
 * - storageModule: Room database, DataStore, token management
 * - authModule: Authentication repositories, use cases, ViewModels
 * - profileModule: User profile and settings
 *
 * Add new feature modules here as you develop them:
 * - carModule: Car listings, search, details
 * - reservationModule: Booking and reservation management
 * - tripModule: Trip logging and history
 */
val appModules = listOf(
    networkModule,
    storageModule,
    authModule,
    profileModule,
    carModule
)
