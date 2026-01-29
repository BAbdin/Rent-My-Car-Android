package rentmycar.app.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rentmycar.app.core.ui.components.ErrorMessage
import rentmycar.app.core.ui.components.LoadingIndicator
import rentmycar.app.core.ui.theme.Primary
import rentmycar.app.core.ui.theme.Background
import rentmycar.app.core.ui.theme.TextSecondary

/**
 * Profile Edit screen
 * Allows user to edit their username and email (backend only supports these fields)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    // ViewModel that holds data and logic
    viewModel: ProfileEditViewModel,
    // Function to go back to previous screen
    onNavigateBack: () -> Unit,
    // Function called when update is successful
    onUpdateSuccess: () -> Unit
) {
    // Read the UI state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()

    // Edit fields - initialize with current user data
    var editUsername by rememberSaveable { mutableStateOf("") }
    var editEmail by rememberSaveable { mutableStateOf("") }
    // This makes sure we fill fields only one time
    var fieldsInitialized by rememberSaveable { mutableStateOf(false) }

    // this code its for user if loadign changed
    //here we fill the input with user date
    LaunchedEffect(uiState.user, uiState.isLoading) {
        if (!uiState.isLoading && uiState.user != null && !fieldsInitialized) {
            editUsername = uiState.user?.username ?: ""
            editEmail = uiState.user?.email ?: ""
            fieldsInitialized = true
        }
    }

    // This code is for of the save is okay  if its okay we are going back
    LaunchedEffect(uiState.updateSuccess) {
        if (uiState.updateSuccess) {
            viewModel.resetUpdateSuccess()
            onUpdateSuccess()
        }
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
    // Main screen layout
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Profiel bewerken",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Terug"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },        // Screen background color
        containerColor = Color.White
    ) { paddingValues ->

        // if the data bussy with loading show its loading

        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        // Show error if the loading  failed
        if (uiState.error != null && uiState.user == null) {
            ErrorMessage(
                message = uiState.error ?: "Er is iets misgegaan",
                modifier = Modifier.padding(paddingValues),
                onRetry = onNavigateBack
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Username input
            OutlinedTextField(
                value = editUsername,
                onValueChange = { editUsername = it },
                label = { Text("Gebruikersnaam") },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Background, RoundedCornerShape(8.dp)),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Primary,
                    unfocusedContainerColor = Background,
                    focusedContainerColor = Background
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                enabled = !uiState.isSaving,
                singleLine = true
            )

            // Email
            OutlinedTextField(
                value = editEmail,
                onValueChange = { editEmail = it },
                label = { Text("Emailadres") },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Background, RoundedCornerShape(8.dp)),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Primary,
                    unfocusedContainerColor = Background,
                    focusedContainerColor = Background
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                enabled = !uiState.isSaving,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save Button
            Button(
                onClick = {
                    viewModel.updateProfile(
                        username = editUsername,
                        email = editEmail
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !uiState.isSaving && editUsername.isNotBlank() && editEmail.isNotBlank(),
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
                        text = "Opslaan",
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
