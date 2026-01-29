package rentmycar.app.core.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import rentmycar.app.core.auth.AuthStateViewModel
import rentmycar.app.data.mapper.UserMapper
import rentmycar.app.data.repository.AuthRepositoryImpl
import rentmycar.app.domain.repository.AuthRepository
import rentmycar.app.domain.usecase.LoginUseCase
import rentmycar.app.domain.usecase.LogoutUseCase
import rentmycar.app.domain.usecase.RegisterUseCase
import rentmycar.app.domain.usecase.UpdateProfileUseCase
import rentmycar.app.presentation.login.LoginViewModel
import rentmycar.app.presentation.register.RegisterViewModel

/**
 * Authentication module for Koin DI
 * Provides auth-related repositories, use cases, and ViewModels
 */
val authModule = module {
    
    // ===== Data Layer =====
    
    /**
     * User mapper
     */
    singleOf(::UserMapper)
    
    /**
     * Auth repository
     */
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get(), get(), get()) }
    
    // ===== Domain Layer =====
    
    /**
     * Auth use cases
     */
    singleOf(::LoginUseCase)
    singleOf(::RegisterUseCase)
    singleOf(::LogoutUseCase)
    singleOf(::UpdateProfileUseCase)
    
    // ===== Presentation Layer =====
    
    /**
     * Auth ViewModels
     */
    viewModel { LoginViewModel(get(), get()) }
    viewModel { RegisterViewModel(get(), get()) }
    
    /**
     * Global auth state - singleton to control root navigation
     * Must be a singleton so it persists across recompositions
     */
    single { AuthStateViewModel(get()) }
}
