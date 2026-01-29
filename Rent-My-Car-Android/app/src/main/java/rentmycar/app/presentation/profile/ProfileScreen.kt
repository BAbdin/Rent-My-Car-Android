package rentmycar.app.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rentmycar.app.core.ui.components.ErrorMessage
import rentmycar.app.core.ui.components.LoadingIndicator
import rentmycar.app.core.ui.theme.Primary
import rentmycar.app.core.ui.theme.PrimaryLight

/**
 * Profile screen matching the Figma design
 * Shows user info, eco score, and logout button
 */
// This screen shows the user profile
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    // ViewModel that gives profile data
    viewModel: ProfileViewModel,
    // Go to edit profile screen
    onNavigateToEdit: () -> Unit,
    // Run this after logout
    onLogoutSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Load user data when this screen opens
    LaunchedEffect(Unit) {
        viewModel.loadUserData()
    }

    // Show logout popup
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Uitloggen") },
            text = { Text("Weet je zeker dat je wilt uitloggen?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                        onLogoutSuccess()
                    }
                ) {
                    Text("Ja, uitloggen", color = Primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Annuleren", color = Color.Gray)
                }
            }
        )
    }

    // Show loading
    if (uiState.isLoading) {
        LoadingIndicator(modifier = modifier)
        return
    }

    // Show error
    if (uiState.error != null) {
        ErrorMessage(
            message = uiState.error ?: "Er is iets misgegaan",
            modifier = modifier,
            onRetry = { viewModel.loadUserData() }
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Profile icon
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(PrimaryLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "Profile Picture",
                modifier = Modifier.size(60.dp),
                tint = Primary.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Show username
        Text(
            text = uiState.user?.username ?: "Gebruiker",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Show user info
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            ProfileInfoCard(
                label = "Bonus Punten",
                value = "${uiState.user?.bonusPoints ?: 0} punten"
            )

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

            ProfileInfoCard(
                label = "Emailadres",
                value = uiState.user?.email ?: "-"
            )

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

            ProfileInfoCard(
                label = "Rol",
                value = uiState.user?.role ?: "USER"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Button: go to edit profile
        OutlinedButton(
            onClick = onNavigateToEdit,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Primary
            ),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                brush = androidx.compose.ui.graphics.SolidColor(Primary)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Profiel bewerken",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Button: logout
        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Uitloggen",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}


// This small function shows one info row (label + value)
@Composable
private fun ProfileInfoCard(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}
