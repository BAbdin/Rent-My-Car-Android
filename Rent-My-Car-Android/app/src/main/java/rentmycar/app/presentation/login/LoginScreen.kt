
// This file is for the login screen
package rentmycar.app.presentation.login

// We use Image to show pictures
import androidx.compose.foundation.Image
// We use background to set colors
import androidx.compose.foundation.background
// We use layout for arranging things
import androidx.compose.foundation.layout.*
// This helps us scroll the screen
import androidx.compose.foundation.rememberScrollState
// This makes corners round
import androidx.compose.foundation.shape.RoundedCornerShape
// This is for keyboard settings
import androidx.compose.foundation.text.KeyboardOptions
// This lets us scroll up and down
import androidx.compose.foundation.verticalScroll
// Material3 is for buttons, text, etc.
import androidx.compose.material3.*
// Runtime is for saving and changing values
import androidx.compose.runtime.*
// Alignment helps us put things in the center or side
import androidx.compose.ui.Alignment
// Modifier changes how things look
import androidx.compose.ui.Modifier
// Color is for colors
import androidx.compose.ui.graphics.Color
// painterResource loads pictures
import androidx.compose.ui.res.painterResource
// FontWeight makes text bold
import androidx.compose.ui.text.font.FontWeight
// ImeAction is for keyboard actions
import androidx.compose.ui.text.input.ImeAction
// KeyboardType is for text or password
import androidx.compose.ui.text.input.KeyboardType
// This hides the password
import androidx.compose.ui.text.input.PasswordVisualTransformation
// TextAlign puts text in the center or side
import androidx.compose.ui.text.style.TextAlign
// dp is for size
import androidx.compose.ui.unit.dp
// sp is for text size
import androidx.compose.ui.unit.sp
// R is for resources like images
import rentmycar.app.R
// LoadingIndicator shows a loading circle
import rentmycar.app.core.ui.components.LoadingIndicator
// Primary is the main color
import rentmycar.app.core.ui.theme.Primary
// Background is the background color
import rentmycar.app.core.ui.theme.Background
// TextSecondary is another text color
import rentmycar.app.core.ui.theme.TextSecondary
// rememberSaveable keeps values when screen changes
import androidx.compose.runtime.saveable.rememberSaveable
// This is the login screen. The user can log in here.
@Composable
fun LoginScreen(
    // This is the ViewModel for login
    viewModel: LoginViewModel,
    // This goes to the next screen if login is ok
    onLoginSuccess: () -> Unit,
    // This goes to the register screen
    onNavigateToRegister: () -> Unit
) {
    // Get the screen state (how the screen looks)
    val uiState by viewModel.uiState.collectAsState()
    // Save the username
    var username by rememberSaveable { mutableStateOf("") }
    // Save the password
    var password by rememberSaveable { mutableStateOf("") }

    // True when the user clicks login
    var hasAttemptedLogin by rememberSaveable { mutableStateOf(false) }

    // This runs when the screen opens
    LaunchedEffect(Unit) {
        // Clear old data
        viewModel.resetState()
    }

    // This runs when login state changes
    LaunchedEffect(uiState.isLoggedIn) {
        // If user clicked login and login is ok
        if (hasAttemptedLogin && uiState.isLoggedIn && uiState.user != null) {
            // Go to next screen
            onLoginSuccess()
        }
    }

    // If there is an error message
    if (uiState.error != null) {
        // Show error dialog
        AlertDialog(
            // Close dialog when user clicks outside or back
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Login Error") },
            text = { Text(uiState.error ?: "") },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }


    // Make a box for the screen
    Box(
        modifier = Modifier
            .fillMaxSize() // Fill the whole screen
            .background(Color.White) // Make background white
    ) {
        // Put all items under each other
        Column(
            modifier = Modifier
                .fillMaxSize() // Fill the whole screen
                .verticalScroll(rememberScrollState()) // Make it scrollable
                .padding(horizontal = 32.dp), // Add space on the sides
            horizontalAlignment = Alignment.CenterHorizontally // Center everything
        ) {
            // Add space at the top
            Spacer(modifier = Modifier.height(48.dp))

            // Show the logo
            Image(
                painter = painterResource(id = R.drawable.logo2), // Get the logo image
                contentDescription = "Rent My Car Logo2", // Text for blind people
                modifier = Modifier
                    .size(200.dp) // Make logo big
                    .padding(bottom = 24.dp) // Space under logo
            )

            // Show the title
            Text(
                text = "Login", // The title text
                fontSize = 32.sp, // Big text
                fontWeight = FontWeight.Bold, // Bold text
                color = Color.Black, // Black color
                textAlign = TextAlign.Center, // Center text
                modifier = Modifier.padding(bottom = 32.dp) // Space under title
            )

            // Add space
            Spacer(modifier = Modifier.height(16.dp))

            // Username field
            OutlinedTextField(
                value = username, // The username
                onValueChange = { username = it }, // Change username
                label = { Text("Gebruikersnaam", color = TextSecondary) }, // Label for field
                modifier = Modifier
                    .fillMaxWidth() // Fill the width
                    .background(Background, RoundedCornerShape(8.dp)), // Background and round corners
                shape = RoundedCornerShape(8.dp), // Round corners
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent, // No border when not clicked
                    focusedBorderColor = Primary, // Main color when clicked
                    unfocusedContainerColor = Background, // Background color
                    focusedContainerColor = Background // Background color
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text, // Normal text
                    imeAction = ImeAction.Next // Go to next field
                ),
                enabled = !uiState.isLoading, // Disable when loading
                singleLine = true // Only one line
            )

            // Add space
            Spacer(modifier = Modifier.height(16.dp))

            // Password field
            OutlinedTextField(
                value = password, // The password
                onValueChange = { password = it }, // Change password
                label = { Text("Wachtwoord", color = TextSecondary) }, // Label for field
                modifier = Modifier
                    .fillMaxWidth() // Fill the width
                    .background(Background, RoundedCornerShape(8.dp)), // Background and round corners
                shape = RoundedCornerShape(8.dp), // Round corners
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent, // No border when not clicked
                    focusedBorderColor = Primary, // Main color when clicked
                    unfocusedContainerColor = Background, // Background color
                    focusedContainerColor = Background // Background color
                ),
                visualTransformation = PasswordVisualTransformation(), // Hide password
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password, // Password type
                    imeAction = ImeAction.Done // Done button
                ),
                enabled = !uiState.isLoading, // Disable when loading
                singleLine = true // Only one line
            )

            // Add space
            Spacer(modifier = Modifier.height(32.dp))

            // Login button
            if (uiState.isLoading) {
                // Show loading circle
                LoadingIndicator()
            } else {
                // Show login button
                Button(
                    onClick = {
                        hasAttemptedLogin = true // User tries to login
                        viewModel.login(username, password) // Try to login
                    },
                    modifier = Modifier
                        .fillMaxWidth() // Fill the width
                        .height(56.dp), // Button height
                    enabled = username.isNotBlank() && password.isNotBlank(), // Only if both filled
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary, // Main color
                        contentColor = Color.White // Text color
                    ),
                    shape = RoundedCornerShape(8.dp) // Round corners
                ) {
                    // Button text
                    Text(
                        text = "Login", // Text
                        fontSize = 16.sp, // Text size
                        fontWeight = FontWeight.Medium // Medium bold
                    )
                }
            }

            // Add space
            Spacer(modifier = Modifier.height(16.dp))

            // Register button
            TextButton(
                onClick = onNavigateToRegister, // Go to register
                enabled = !uiState.isLoading // Only if not loading
            ) {
                Text("Nog geen account? Registreer", color = Primary) // Button text
            }

            // Add space at the bottom
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
