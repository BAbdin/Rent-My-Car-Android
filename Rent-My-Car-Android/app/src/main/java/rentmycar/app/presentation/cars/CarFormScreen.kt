package rentmycar.app.presentation.cars

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import rentmycar.app.core.ui.components.LoadingIndicator
import rentmycar.app.core.utils.Constants
import rentmycar.app.core.ui.theme.Background
import rentmycar.app.core.ui.theme.Primary
import rentmycar.app.core.ui.theme.TextSecondary
import rentmycar.app.domain.model.CarPhoto
import rentmycar.app.domain.model.CarTransmission
import java.io.File

// Screen for adding or editing a car
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarFormScreen(
    // ViewModel for this screen
    viewModel: CarFormViewModel,
    carId: Int? = null,
    // Back button
    onNavigateBack: () -> Unit,
    // After save
    onSaveSuccess: () -> Unit
) {
    // Current screen state
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // State for showing image source picker dialog
    var showImageSourceDialog by remember { mutableStateOf(false) }
    
    // Temporary file URI for camera capture
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    var tempImageFile by remember { mutableStateOf<File?>(null) }
    
    // Helper function to create a temporary file and get its URI
    fun createTempImageUri(): Pair<Uri, File> {
        val tempFile = File.createTempFile(
            "car_photo_${System.currentTimeMillis()}",
            ".jpg",
            context.cacheDir
        )
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return Pair(uri, tempFile)
    }
    
    // Gallery picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            // Copy to a temp file for uploading
            context.contentResolver.openInputStream(selectedUri)?.use { inputStream ->
                val tempFile = File.createTempFile(
                    "car_photo_${System.currentTimeMillis()}",
                    ".jpg",
                    context.cacheDir
                )
                tempFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
                viewModel.addPhoto(Uri.fromFile(tempFile), tempFile)
            }
        }
    }
    
    // Camera launcher (uses system camera app)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && tempImageUri != null && tempImageFile != null) {
            viewModel.addPhoto(tempImageUri!!, tempImageFile!!)
        }
    }
    
    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted, launch camera
            val (uri, file) = createTempImageUri()
            tempImageUri = uri
            tempImageFile = file
            cameraLauncher.launch(uri)
        }
    }
    
    // Function to handle camera selection
    fun launchCamera() {
        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permission already granted, launch camera
                val (uri, file) = createTempImageUri()
                tempImageUri = uri
                tempImageFile = file
                cameraLauncher.launch(uri)
            }
            else -> {
                // Request permission
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // Load car or make new form
    LaunchedEffect(carId) {
        if (carId != null) {
            // Get car
            viewModel.loadCar(carId)
        } else {
            // Make form empty
            viewModel.resetState()
        }
    }

    // If save is successful
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            // Turn off save flag
            viewModel.resetSaveSuccess()
            // Do after save
            onSaveSuccess()
        }
    }
    
    // Image source picker dialog (simple approach like your project)
    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Kies afbeeldingsbron") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showImageSourceDialog = false
                            launchCamera()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Foto maken")
                    }
                    TextButton(
                        onClick = {
                            showImageSourceDialog = false
                            imagePickerLauncher.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Kies uit galerij")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showImageSourceDialog = false }) {
                    Text("Annuleren")
                }
            }
        )
    }

    // Error dialog
    if (uiState.error != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Fout") },
            text = { Text(uiState.error ?: "") },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK", color = Primary)
                }
            }
        )
    }
    // Main layout of the screen
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    //so if true go to the edit page of false to the add car ??
                    Text(
                        text = if (uiState.isEditMode) "Auto bewerken" else "Auto toevoegen",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                // Show back button
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Terug"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    // Background color of screen
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },

        // Main screen content
        containerColor = Color.White
    ) { paddingValues ->
        // Show loading spinner if loading
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }
        // Screen content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // License Plate
            FormTextField(
                value = uiState.licensePlate,
                onValueChange = { viewModel.updateField(CarFormField.LICENSE_PLATE, it) },
                label = "Kenteken",
                error = uiState.fieldErrors[CarFormField.LICENSE_PLATE],
                enabled = !uiState.isSaving
            )

            // Brand
            FormTextField(
                value = uiState.brand,
                onValueChange = { viewModel.updateField(CarFormField.BRAND, it) },
                label = "Merk",
                error = uiState.fieldErrors[CarFormField.BRAND],
                enabled = !uiState.isSaving
            )

            // Type
            FormTextField(
                value = uiState.type,
                onValueChange = { viewModel.updateField(CarFormField.TYPE, it) },
                label = "Type",
                error = uiState.fieldErrors[CarFormField.TYPE],
                enabled = !uiState.isSaving
            )

            // Model
            FormTextField(
                value = uiState.model,
                onValueChange = { viewModel.updateField(CarFormField.MODEL, it) },
                label = "Model",
                error = uiState.fieldErrors[CarFormField.MODEL],
                enabled = !uiState.isSaving
            )

            // Transmission
            TransmissionSelector(
                selected = uiState.transmission,
                onSelect = { viewModel.updateTransmission(it) },
                enabled = !uiState.isSaving
            )

            // Location Section
            Text(
                text = "Locatie",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormTextField(
                    value = uiState.latitude,
                    onValueChange = { viewModel.updateField(CarFormField.LATITUDE, it) },
                    label = "Breedtegraad",
                    error = uiState.fieldErrors[CarFormField.LATITUDE],
                    enabled = !uiState.isSaving,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                FormTextField(
                    value = uiState.longitude,
                    onValueChange = { viewModel.updateField(CarFormField.LONGITUDE, it) },
                    label = "Lengtegraad",
                    error = uiState.fieldErrors[CarFormField.LONGITUDE],
                    enabled = !uiState.isSaving,
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

            // Price
            FormTextField(
                value = uiState.pricePerHour,
                onValueChange = { viewModel.updateField(CarFormField.PRICE_PER_HOUR, it) },
                label = "Prijs per uur (€)",
                error = uiState.fieldErrors[CarFormField.PRICE_PER_HOUR],
                enabled = !uiState.isSaving,
                keyboardType = KeyboardType.Decimal
            )

            // Photo Section (for both new and edit mode)
            PhotoSection(
                pendingPhotos = uiState.pendingPhotos,
                existingPhotos = uiState.existingPhotos,
                onAddPhotoClick = {
                    showImageSourceDialog = true
                },
                onRemovePendingPhoto = { viewModel.removePhoto(it) },
                onRemoveExistingPhoto = { viewModel.deleteExistingPhoto(it) },
                enabled = !uiState.isSaving && !uiState.isUploadingPhotos,
                isUploading = uiState.isUploadingPhotos
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save Button
            Button(
                onClick = { viewModel.saveCar() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !uiState.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (uiState.isEditMode) "Opslaan" else "Toevoegen",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Cancel Button
            OutlinedButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !uiState.isSaving,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Gray
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Annuleren",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// This function shows a text field for forms (like name or email)
@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String? = null,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    // Put everything in a column (top to bottom)
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, color = TextSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .background(Background, RoundedCornerShape(8.dp)),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (error != null) MaterialTheme.colorScheme.error else Color.Transparent,
                focusedBorderColor = if (error != null) MaterialTheme.colorScheme.error else Primary,
                unfocusedContainerColor = Background,
                focusedContainerColor = Background
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Next
            ),
            enabled = enabled,
            singleLine = true,
            isError = error != null
        )        // Show error message if there is one
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }
    }
}

// This function shows buttons to choose the car transmission (like automatic or manual)
@Composable
private fun TransmissionSelector(
    // The current selected transmission
    selected: CarTransmission,
    // What happens when you pick one
    onSelect: (CarTransmission) -> Unit,
    enabled: Boolean
) {
    Column {
        // Show the title "Transmissie"
        Text(
            text = "Transmissie",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        // Put the buttons in a row (side by side)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {  // Make a button for each transmission type
            CarTransmission.entries.forEach { transmission ->
                FilterChip(
                    selected = selected == transmission,
                    onClick = { if (enabled) onSelect(transmission) },
                    label = { Text(transmission.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Primary,
                        selectedLabelColor = Color.White
                    ),
                    enabled = enabled
                )
            }
        }
    }
}

/**
 * Section for adding and displaying car photos
 */
@Composable
private fun PhotoSection(
    pendingPhotos: List<PendingPhoto>,
    existingPhotos: List<CarPhoto>,
    onAddPhotoClick: () -> Unit,
    onRemovePendingPhoto: (Int) -> Unit,
    onRemoveExistingPhoto: (CarPhoto) -> Unit,
    enabled: Boolean,
    isUploading: Boolean = false
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Foto's",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            if (isUploading) {
                Spacer(modifier = Modifier.width(8.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Primary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Add photo button
            item {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Background)
                        .border(
                            width = 2.dp,
                            color = if (enabled) Primary else Color.Gray,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = enabled) { onAddPhotoClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Foto toevoegen",
                            tint = if (enabled) Primary else Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Foto",
                            fontSize = 12.sp,
                            color = if (enabled) Primary else Color.Gray
                        )
                    }
                }
            }
            
            // Show existing photos from server
            items(
                items = existingPhotos,
                key = { it.id }
            ) { photo ->
                // Build full URL: BASE_URL + relative path (without leading slash)
                val fullUrl = Constants.BASE_URL + photo.url.removePrefix("/")
                
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    AsyncImage(
                        model = fullUrl,
                        contentDescription = "Auto foto",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    // Remove button
                    if (enabled) {
                        IconButton(
                            onClick = { onRemoveExistingPhoto(photo) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Verwijderen",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            
            // Show pending photos (new photos not yet uploaded)
            itemsIndexed(pendingPhotos) { index, photo ->
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    AsyncImage(
                        model = photo.uri,
                        contentDescription = "Nieuwe foto ${index + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    
                    // "New" badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .background(Primary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Nieuw",
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                    
                    // Remove button
                    if (enabled) {
                        IconButton(
                            onClick = { onRemovePendingPhoto(index) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Verwijderen",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
        
        // Show photo count
        val totalPhotos = existingPhotos.size + pendingPhotos.size
        if (totalPhotos > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            val countText = buildString {
                append("$totalPhotos foto")
                if (totalPhotos > 1) append("'s")
                if (pendingPhotos.isNotEmpty()) {
                    append(" (${pendingPhotos.size} nieuw)")
                }
            }
            Text(
                text = countText,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}
