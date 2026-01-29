package rentmycar.app.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import rentmycar.app.core.storage.DataStoreManager
import rentmycar.app.core.storage.TokenManager
import rentmycar.app.core.storage.UserManager
import rentmycar.app.data.local.AppDatabase

/**
 * DataStore extension property for Context
 */
private val Context.dataStore by preferencesDataStore(name = "rent_my_car_preferences")

/**
 * Storage module for Koin DI
 * Provides Room database, DataStore, and storage utilities
 */
val storageModule = module {
    
    /**
     * DataStore for preferences
     */
    single<DataStore<Preferences>> {
        androidContext().dataStore
    }
    
    /**
     * Room database instance
     */
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }
    
    /**
     * DataStore manager wrapper
     */
    single { DataStoreManager(get()) }
    
    /**
     * Token manager for secure token storage
     */
    single { TokenManager(androidContext()) }
    
    /**
     * User manager for user data storage
     */
    single { UserManager(androidContext()) }
    
    // TODO: Add DAOs here as you create them
    // Example:
    // single { get<AppDatabase>().userDao() }
    // single { get<AppDatabase>().carDao() }
    // single { get<AppDatabase>().reservationDao() }
}
