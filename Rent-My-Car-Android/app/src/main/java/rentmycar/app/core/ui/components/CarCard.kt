package rentmycar.app.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Car card component
 * Placeholder - will be implemented with feature code
 * 
 * TODO: Add car image, details, price, and click handler
 * TODO: Design card layout according to requirements
 */
@Composable
fun CarCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Car Card Component",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "TODO: Implement with car data model",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
