package rentmycar.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import androidx.navigation3.runtime.serialization.NavKeySerializer

/**
 * Remember NavBackStack WITH state saving (survives config changes and process death)
 * Use for regular navigation where you want to preserve the back stack
 */
@Composable
fun <T : NavKey> rememberNavBackStackSaveable(vararg elements: T): NavBackStack<T> {
    return rememberSerializable(
        serializer = NavBackStackSerializer(elementSerializer = NavKeySerializer())
    ) {
        NavBackStack(*elements)
    }
}

/**
 * Remember NavBackStack WITHOUT state saving
 * Use for auth-sensitive navigation where the initial route should be 
 * determined at runtime based on auth state, not restored from saved state
 */
@Composable
fun <T : NavKey> rememberNavBackStack(vararg elements: T): NavBackStack<T> {
    return remember {
        NavBackStack(*elements)
    }
}
