package rentmycar.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import rentmycar.app.core.auth.AuthStateViewModel
import rentmycar.app.presentation.cars.CarFormScreen
import rentmycar.app.presentation.cars.CarFormViewModel
import rentmycar.app.presentation.cars.CarsScreen
import rentmycar.app.presentation.cars.CarsViewModel
import rentmycar.app.presentation.login.LoginScreen
import rentmycar.app.presentation.login.LoginViewModel
import rentmycar.app.presentation.main.MainScreen
import rentmycar.app.presentation.profile.ProfileEditScreen
import rentmycar.app.presentation.profile.ProfileEditViewModel
import rentmycar.app.presentation.profile.ProfileScreen
import rentmycar.app.presentation.profile.ProfileViewModel
import rentmycar.app.presentation.register.RegisterScreen
import rentmycar.app.presentation.register.RegisterViewModel

// This is the main navigation of the app
// It decides which screen you see
@Composable
fun NavigationRoot() {

    // Get the login state (logged in or not)
    val authStateViewModel: AuthStateViewModel = koinInject()

    // Read if the user is logged in
    val isAuthenticated by authStateViewModel.isAuthenticated.collectAsState()

    // This runs again when login state changes
    key(isAuthenticated) {

        // If logged in → Autos
        // If not logged in → Login
        val initialRoute = if (isAuthenticated) Route.Autos else Route.Login

        // This saves the screen history (back stack)
        val backStack = rememberNavBackStackSaveable(initialRoute)

        // This shows the screens
        NavDisplay(
            backStack = backStack,

            // What happens when user presses back
            onBack = { backStack.removeLastOrNull() },

            // All screens are defined here
            entryProvider = entryProvider {

                // -------------------------
                // LOGIN SCREEN
                // -------------------------
                entry<Route.Login> {

                    // Get LoginViewModel
                    val vm: LoginViewModel = koinViewModel()

                    // Show Login screen
                    LoginScreen(
                        viewModel = vm,

                        // If login is successful
                        onLoginSuccess = {
                            authStateViewModel.setAuthenticated(true)
                            backStack.clear()
                            backStack.add(Route.Autos)
                        },

                        // Go to Register screen
                        onNavigateToRegister = {
                            backStack.add(Route.Register)
                        }
                    )
                }

                // -------------------------
                // REGISTER SCREEN
                // -------------------------
                entry<Route.Register> {

                    // Get RegisterViewModel
                    val vm: RegisterViewModel = koinViewModel()

                    // Show Register screen
                    RegisterScreen(
                        viewModel = vm,

                        // If register is successful
                        onRegisterSuccess = {
                            authStateViewModel.setAuthenticated(true)
                            backStack.clear()
                            backStack.add(Route.Autos)
                        },

                        // Go back to Login
                        onNavigateToLogin = {
                            backStack.removeLastOrNull()
                        }
                    )
                }

                // -------------------------
                // AUTOS SCREEN (HOME)
                // -------------------------
                entry<Route.Autos> {

                    // Main screen with bottom bar
                    MainScreen(
                        currentRoute = Route.Autos,

                        // When user clicks bottom bar
                        onNavigate = { route ->
                            backStack.clear()
                            backStack.add(route)
                        }
                    ) { modifier ->

                        // Get CarsViewModel
                        val vm: CarsViewModel = koinViewModel()

                        // Show car list
                        CarsScreen(
                            modifier = modifier,
                            viewModel = vm,

                            // Go to Add Car screen
                            onNavigateToAddCar = {
                                backStack.add(Route.AutoToevoegen)
                            },

                            // Go to Edit Car screen
                            onNavigateToEditCar = { carId ->
                                backStack.add(Route.AutoBewerken(carId))
                            }
                        )
                    }
                }

                // -------------------------
                // ADD CAR SCREEN
                // -------------------------
                entry<Route.AutoToevoegen> {

                    // Get CarFormViewModel
                    val vm: CarFormViewModel = koinViewModel()

                    // Show car form (add)
                    CarFormScreen(
                        viewModel = vm,
                        carId = null,

                        // Go back
                        onNavigateBack = {
                            backStack.removeLastOrNull()
                        },

                        // After save, go back
                        onSaveSuccess = {
                            backStack.removeLastOrNull()
                        }
                    )
                }

                // -------------------------
                // EDIT CAR SCREEN
                // -------------------------
                entry<Route.AutoBewerken> { route ->

                    // Get CarFormViewModel
                    val vm: CarFormViewModel = koinViewModel()

                    // Show car form (edit)
                    CarFormScreen(
                        viewModel = vm,
                        carId = route.carId,

                        // Go back
                        onNavigateBack = {
                            backStack.removeLastOrNull()
                        },

                        // After save, go back
                        onSaveSuccess = {
                            backStack.removeLastOrNull()
                        }
                    )
                }

                // -------------------------
                // PROFILE SCREEN
                // -------------------------
                entry<Route.Profiel> {

                    // Main screen with bottom bar
                    MainScreen(
                        currentRoute = Route.Profiel,

                        // When user clicks bottom bar
                        onNavigate = { route ->
                            backStack.clear()
                            backStack.add(route)
                        }
                    ) { modifier ->

                        // Get ProfileViewModel
                        val vm: ProfileViewModel = koinViewModel()

                        // Show profile screen
                        ProfileScreen(
                            modifier = modifier,
                            viewModel = vm,

                            // Go to Edit Profile screen
                            onNavigateToEdit = {
                                backStack.add(Route.ProfielEdit)
                            },

                            // Logout
                            onLogoutSuccess = {
                                authStateViewModel.setAuthenticated(false)
                            }
                        )
                    }
                }

                // -------------------------
                // PROFILE EDIT SCREEN
                // -------------------------
                entry<Route.ProfielEdit> {

                    // Get ProfileEditViewModel
                    val vm: ProfileEditViewModel = koinViewModel()

                    // Show profile edit screen
                    ProfileEditScreen(
                        viewModel = vm,

                        // Go back
                        onNavigateBack = {
                            backStack.removeLastOrNull()
                        },

                        // After update, go back
                        onUpdateSuccess = {
                            backStack.removeLastOrNull()
                        }
                    )
                }

            }

        )
    }
}
