package rentmycar.app.presentation.cars

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import rentmycar.app.core.ui.components.ErrorMessage
import rentmycar.app.core.ui.components.LoadingIndicator
import rentmycar.app.core.ui.theme.Primary
import rentmycar.app.core.ui.theme.PrimaryLight
import rentmycar.app.core.ui.theme.TextSecondary
import rentmycar.app.core.utils.Constants
import rentmycar.app.domain.model.Car

// This function shows the car screen in the app
@Composable
fun CarsScreen(
    // Modifier for styling
    modifier: Modifier = Modifier,
    // The view model with car data
    viewModel: CarsViewModel,
    // Function to go to the add car screen
    onNavigateToAddCar: () -> Unit,
    // Function to go to the edit car screen (with car ID)
    onNavigateToEditCar: (Int) -> Unit
) {
    // Get the current screen state from the view model
    val uiState by viewModel.uiState.collectAsState()
    // Remember which car we want to delete (if any)
    var carToDelete by remember { mutableStateOf<Car?>(null) }

    // Get the manager of the screen (lifecycle owner)
    val lifecycleOwner = LocalLifecycleOwner.current  //gives you the screen’s manager
    // Do something when screen shows or hides
    DisposableEffect(lifecycleOwner) {

        // Make a helper that watches what happens to the screen
        val observer = LifecycleEventObserver { _, event ->
            // When you come back to the screen
            if (event == Lifecycle.Event.ON_RESUME) {
                // Get the newest car list
                viewModel.refresh()
            }
        }
        // Start watching for screen changes  (like car open)
        lifecycleOwner.lifecycle.addObserver(observer)
        // When you leave the screen, stop watching for changes
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Delete confirmation dialog
    carToDelete?.let { car ->
        // Show an alert dialog to confirm deleting the car
        AlertDialog(
            onDismissRequest = { carToDelete = null },
            title = { Text("Auto verwijderen") },
            text = { Text("Weet je zeker dat je ${car.displayName} wilt verwijderen?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Delete the car and close the dialog
                        viewModel.deleteCar(car.id)
                        carToDelete = null
                    }
                ) {
                    Text("Verwijderen", color = MaterialTheme.colorScheme.error)
                }
            }, // The button to cancel
            dismissButton = {
                TextButton(onClick = { carToDelete = null }) {
                    Text("Annuleren", color = Color.Gray)
                }
            }
        )
    }

    // Error dialog
    if (uiState.error != null) {
        // Show an alert dialog for the error
        AlertDialog(
            // What happens when you click outside the dialog
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Fout") },
            text = { Text(uiState.error ?: "") },
            // The button to close the dialog
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK", color = Primary)
                }
            }
        )
    }
// Main screen content
    Box(modifier = modifier.fillMaxSize()) {
        when {// Show loading indicator if loading
            uiState.isLoading -> {
                LoadingIndicator(modifier = Modifier.fillMaxSize())
            }        // Show error message if there is an error and no cars
            uiState.error != null && uiState.cars.isEmpty() -> {
                ErrorMessage(
                    message = uiState.error ?: "Er is iets misgegaan",
                    modifier = Modifier.fillMaxSize(),
                    onRetry = { viewModel.loadCars() }
                )
            }// Show empty state if there are no cars
            uiState.cars.isEmpty() -> {
                EmptyState(
                    modifier = Modifier.fillMaxSize(),
                    onAddClick = onNavigateToAddCar
                )
            } // Show the list of cars
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { // Show each car in the list
                    items(uiState.cars, key = { it.id }) { car ->
                        // Show edit/delete buttons if user is owner
                        val canManage = car.ownerId == uiState.currentUserId
                        // Get photo for this car (if available)
                        val carPhoto = uiState.carPhotos[car.id]
                        CarListItem(
                            car = car,
                            photoUrl = carPhoto?.url,
                            isOwner = canManage,
                            onClick = { },
                            onEditClick = { onNavigateToEditCar(car.id) },
                            onDeleteClick = { carToDelete = car }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(72.dp))
                    }
                }
            }
        }

        // FAB for adding new car
        FloatingActionButton(
            onClick = onNavigateToAddCar,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = Primary,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Auto toevoegen"
            )
        }

        // Show loading overlay when deleting
        if (uiState.isDeleting) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        }
    }
}

// This function shows one car in the list.
// You can click the car, edit it, or delete it.
@Composable
private fun CarListItem(
    car: Car,
    photoUrl: String?,
    isOwner: Boolean,
    // What happens when you click the car
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {// Put everything in a row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Car Photo or fallback icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                if (photoUrl != null) {
                    // Build full URL from relative path
                    val fullPhotoUrl = Constants.BASE_URL + photoUrl.removePrefix("/")
                    
                    SubcomposeAsyncImage(
                        model = fullPhotoUrl,
                        contentDescription = "Foto van ${car.displayName}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = Primary
                            )
                        },
                        error = {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = Primary
                            )
                        },
                        success = {
                            SubcomposeAsyncImageContent()
                        }
                    )
                } else {
                    // No photo available, show car icon
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = Primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Car Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = car.displayName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Text(
                    text = car.licensePlate,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = car.transmission.displayName,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = car.formattedPrice,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Primary
                    )
                }
            }

            // Actions (only for owner)
            if (isOwner) {
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Bewerken",
                            tint = Primary
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Verwijderen",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
// Show empty state when there are no cars
@Composable
private fun EmptyState(
    // Modifier for styling the layout
    modifier: Modifier = Modifier,
    // What happens when the add button is clicked
    onAddClick: () -> Unit
) {    // Put everything in a column, centered
    Column(
        modifier = modifier
            .background(Color.White)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon: shows a car logo
        Icon(
            imageVector = Icons.Default.DirectionsCar,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = TextSecondary.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Geen auto's gevonden",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Voeg je eerste auto toe om te beginnen",
            fontSize = 14.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(24.dp))
        // Show add car button
        Button(
            onClick = onAddClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {            // Show plus icon in button
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Auto toevoegen")
        }
    }
}
