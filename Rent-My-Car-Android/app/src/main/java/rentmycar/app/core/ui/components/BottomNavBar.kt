package rentmycar.app.core.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import rentmycar.app.R
import rentmycar.app.core.ui.theme.Primary
import rentmycar.app.core.ui.theme.TextSecondary
import rentmycar.app.navigation.Route

@Composable
fun BottomNavBar(
    currentRoute: Route,
    onNavigate: (Route) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = Primary
    ) {
        BottomNavItem.entries.forEach { item ->
            val isSelected = when (item) {
                BottomNavItem.AUTOS -> currentRoute is Route.Autos
                BottomNavItem.PROFIEL -> currentRoute is Route.Profiel
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = stringResource(item.labelRes)
                    )
                },
                label = { Text(stringResource(item.labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Primary,
                    selectedTextColor = Primary,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = Primary.copy(alpha = 0.1f)
                )
            )
        }
    }
}

enum class BottomNavItem(
    val route: Route,
    val labelRes: Int,
    val icon: ImageVector
) {
    AUTOS(Route.Autos, R.string.nav_cars, Icons.Default.DirectionsCar),
    PROFIEL(Route.Profiel, R.string.nav_profile, Icons.Default.Person)
}
