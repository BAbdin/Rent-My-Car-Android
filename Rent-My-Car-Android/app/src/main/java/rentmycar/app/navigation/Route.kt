package rentmycar.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {

    @Serializable
    data object Login : Route

    @Serializable
    data object Register : Route

    @Serializable
    data object Autos : Route
    
    @Serializable
    data object AutoToevoegen : Route
    
    @Serializable
    data class AutoBewerken(val carId: Int) : Route

    @Serializable
    data object Profiel : Route

    @Serializable
    data object ProfielEdit : Route
}

fun Route.showBottomBar(): Boolean = when (this) {
    Route.Login, Route.Register, Route.ProfielEdit, Route.AutoToevoegen, is Route.AutoBewerken -> false
    Route.Autos, Route.Profiel -> true
}

fun Route.showTopBar(): Boolean = when (this) {
    Route.Login, Route.Register, Route.ProfielEdit, Route.AutoToevoegen, is Route.AutoBewerken -> false
    Route.Autos, Route.Profiel -> true
}

fun Route.topBarTitle(): String = when (this) {
    Route.Login -> ""
    Route.Register -> ""
    Route.ProfielEdit -> "Profiel bewerken"
    Route.Autos -> "Auto's"
    Route.Profiel -> "Profiel"
    Route.AutoToevoegen -> "Auto toevoegen"
    is Route.AutoBewerken -> "Auto bewerken"
}
