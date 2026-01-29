package rentmycar.app.core.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import rentmycar.app.core.utils.Constants
import rentmycar.app.data.api.CarApi
import rentmycar.app.data.api.PhotoApi
import rentmycar.app.data.mapper.CarMapper
import rentmycar.app.data.mapper.PhotoMapper
import rentmycar.app.data.repository.CarRepositoryImpl
import rentmycar.app.data.repository.PhotoRepositoryImpl
import rentmycar.app.domain.repository.CarRepository
import rentmycar.app.domain.repository.PhotoRepository
import rentmycar.app.domain.usecase.CreateCarUseCase
import rentmycar.app.domain.usecase.DeleteCarUseCase
import rentmycar.app.domain.usecase.DeleteCarPhotoUseCase
import rentmycar.app.domain.usecase.GetAllCarsUseCase
import rentmycar.app.domain.usecase.GetCarByIdUseCase
import rentmycar.app.domain.usecase.GetCarPhotosUseCase
import rentmycar.app.domain.usecase.UpdateCarUseCase
import rentmycar.app.domain.usecase.UploadCarPhotosUseCase
import rentmycar.app.presentation.cars.CarFormViewModel
import rentmycar.app.presentation.cars.CarsViewModel

val carModule = module {
    
    // ===== Data Layer =====
    
    single { CarApi(get(), Constants.BASE_URL) }
    single { PhotoApi(get(), Constants.BASE_URL) }
    
    singleOf(::CarMapper)
    singleOf(::PhotoMapper)
    
    single<CarRepository> { CarRepositoryImpl(get(), get(), get()) }
    single<PhotoRepository> { PhotoRepositoryImpl(get(), get(), get()) }
    
    // ===== Domain Layer =====
    
    singleOf(::GetAllCarsUseCase)
    singleOf(::GetCarByIdUseCase)
    singleOf(::CreateCarUseCase)
    singleOf(::UpdateCarUseCase)
    singleOf(::DeleteCarUseCase)
    singleOf(::UploadCarPhotosUseCase)
    singleOf(::GetCarPhotosUseCase)
    singleOf(::DeleteCarPhotoUseCase)
    
    // ===== Presentation Layer =====
    
    viewModel { CarsViewModel(get(), get(), get(), get()) }
    viewModel { CarFormViewModel(get(), get(), get(), get(), get(), get(), get()) }
}
