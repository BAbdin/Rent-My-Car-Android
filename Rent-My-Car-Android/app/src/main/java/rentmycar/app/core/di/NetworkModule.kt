// This is a placeholder for the original state of the NetworkModule.kt file without HttpClientResetHelper
package rentmycar.app.core.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import rentmycar.app.BuildConfig
import rentmycar.app.core.network.ErrorHandler
import rentmycar.app.core.storage.TokenManager
import rentmycar.app.core.utils.Constants
import rentmycar.app.data.api.AuthApi

/**
 * Network module for Koin DI
 * Provides HTTP client, APIs, and network utilities
 */
val networkModule = module {

    /**
     * JSON serializer configuration
     */
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            isLenient = true
            prettyPrint = BuildConfig.DEBUG
        }
    }

    /**
     * Ktor HttpClient with authentication and logging
     */
    single {
        HttpClient(Android) {
            // Base URL and timeout configuration
            defaultRequest {
                url(Constants.BASE_URL)
                contentType(ContentType.Application.Json)
            }

            install(HttpTimeout) {
                requestTimeoutMillis = Constants.API_TIMEOUT * 1000
                connectTimeoutMillis = Constants.API_TIMEOUT * 1000
                socketTimeoutMillis = Constants.API_TIMEOUT * 1000
            }

            // Content negotiation for JSON serialization
            install(ContentNegotiation) {
                json(get())
            }

            // Disable automatic status validation - we handle errors manually
            expectSuccess = false

            // Logging for debugging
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

            // Authentication with Bearer token (no refresh token support)
            install(Auth) {
                bearer {
                    loadTokens {
                        val tokenManager: TokenManager = get()
                        val accessToken = tokenManager.getAccessToken()

                        if (accessToken != null) {
                            BearerTokens(
                                accessToken = accessToken,
                                refreshToken = "" // Not used - backend doesn't support refresh tokens
                            )
                        } else {
                            null
                        }
                    }
                }
            }

            // Retry on connection failure
            install(HttpRequestRetry) {
                retryOnServerErrors(maxRetries = 2)
                exponentialDelay()
            }
        }
    }

    /**
     * Auth API service
     * TODO: Add more API services here (CarApi, ReservationApi, etc.)
     */
    single { AuthApi(get()) }

    /**
     * Error handler for network requests
     */
    single { ErrorHandler(get()) }
}
