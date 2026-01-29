package rentmycar.app.core.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import rentmycar.app.presentation.profile.ProfileEditViewModel
import rentmycar.app.presentation.profile.ProfileViewModel

/**
 * Profile module for Koin DI
 * Provides profile-related ViewModels
 */
val profileModule = module {
    
    /**
     * Profile ViewModel
     * Depends on LogoutUseCase and UserManager from other modules
     */
    viewModel { ProfileViewModel(get(), get()) }
    
    /**
     * Profile Edit ViewModel
     * Depends on UpdateProfileUseCase and UserManager from other modules
     */
    viewModel { ProfileEditViewModel(get(), get()) }
}
