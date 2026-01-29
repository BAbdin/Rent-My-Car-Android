package rentmycar.app

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import rentmycar.app.core.di.appModules

/**
 * Application class for Rent My Car
 * Initializes Koin dependency injection
 */
class RentMyCarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.ERROR else Level.NONE)
            androidContext(this@RentMyCarApplication)
            modules(appModules)
        }
    }
}
