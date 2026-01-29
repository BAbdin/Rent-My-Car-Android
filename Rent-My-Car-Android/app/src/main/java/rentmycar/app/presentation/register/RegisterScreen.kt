package rentmycar.app.presentation.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rentmycar.app.R
import rentmycar.app.core.ui.components.LoadingIndicator
import rentmycar.app.core.ui.theme.Primary
import rentmycar.app.core.ui.theme.Background
import rentmycar.app.core.ui.theme.TextSecondary
import androidx.compose.runtime.saveable.rememberSaveable


@Composable
fun RegisterScreen(
    // Helps the screen to register the user
    viewModel: RegisterViewModel,
    // This runs when register is successful
    onRegisterSuccess: () -> Unit,
    // This goes back to the login screen
    onNavigateToLogin: () -> Unit
) {
    // you get the current screen state(loading, error, success)
    val uiState by viewModel.uiState.collectAsState()

    // What the user types (saved when screen rotates)
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    // Remember if the user clicked the Register button
    var hasAttemptedRegister by rememberSaveable { mutableStateOf(false) }

    // Runs one time when the screen opens
    // Clears old errors and old data
    LaunchedEffect(Unit) {
        viewModel.resetState()
    }

    // Check if register is successful
    // Only continue if the user clicked Register
    LaunchedEffect(uiState.isRegistered) {
        if (hasAttemptedRegister && uiState.isRegistered && uiState.user != null) {
            onRegisterSuccess()
        }
    }

    // Show error dialog
    if (uiState.error != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Registration Error") },
            text = { Text(uiState.error ?: "") },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Logo
            Image(
                painter = painterResource(id = R.drawable.logo2),
                contentDescription = "Rent My Car Logo",
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 16.dp)
            )

            // Register Title
            Text(
                text = "Registreer",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Username Field
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Gebruikersnaam", color = TextSecondary) },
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
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                enabled = !uiState.isLoading,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Email Field
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-mailadres", color = TextSecondary) },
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
                    imeAction = ImeAction.Next
                ),
                enabled = !uiState.isLoading,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Wachtwoord", color = TextSecondary) },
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
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                enabled = !uiState.isLoading,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm Password Field
            val passwordsMatch = password == confirmPassword
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Bevestig wachtwoord", color = TextSecondary) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Background, RoundedCornerShape(8.dp)),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = if (confirmPassword.isNotBlank() && !passwordsMatch) MaterialTheme.colorScheme.error else Color.Transparent,
                    focusedBorderColor = if (confirmPassword.isNotBlank() && !passwordsMatch) MaterialTheme.colorScheme.error else Primary,
                    unfocusedContainerColor = Background,
                    focusedContainerColor = Background
                ),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                enabled = !uiState.isLoading,
                singleLine = true,
                isError = confirmPassword.isNotBlank() && !passwordsMatch,
                supportingText = if (confirmPassword.isNotBlank() && !passwordsMatch) {
                    { Text("Wachtwoorden komen niet overeen", color = MaterialTheme.colorScheme.error) }
                } else null
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Register Button
            if (uiState.isLoading) {
                LoadingIndicator()
            } else {
                Button(
                    onClick = {
                        hasAttemptedRegister = true
                        viewModel.register(username, email, password)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = username.isNotBlank()
                            && email.isNotBlank()
                            && password.isNotBlank()
                            && confirmPassword.isNotBlank()
                            && password == confirmPassword,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Registreer",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = onNavigateToLogin,
                enabled = !uiState.isLoading
            ) {
                Text("Al een account? Login", color = Primary)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
