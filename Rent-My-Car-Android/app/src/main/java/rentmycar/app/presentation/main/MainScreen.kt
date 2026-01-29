package rentmycar.app.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import rentmycar.app.core.ui.components.BottomNavBar
import rentmycar.app.core.ui.components.TopNavBar
import rentmycar.app.navigation.Route
import rentmycar.app.navigation.topBarTitle

/**
 * Main screen wrapper that includes top bar and bottom navigation
 * Used for all screens that should show the bottom navigation bar
 */
@Composable
fun MainScreen(
    currentRoute: Route,
    onNavigate: (Route) -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopNavBar(title = currentRoute.topBarTitle())
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = currentRoute,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            content(Modifier)
        }
    }
}
