package rentmycar.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.*
import org.junit.Rule
import org.junit.Test
import rentmycar.app.presentation.login.LoginScreen
import rentmycar.app.presentation.login.LoginViewModel
// Test class for testing the LoginScreen UI
class LoginScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    /**
     * Test to check if the login screen  the correct fields and button desplay :
     * - Username
     * - Password
     * - Login button
     */
    @Test
    fun loginScreen_showsLoginAndFields() {
        // TODO: Create a fake or mock LoginViewModel if needed
        // For now, only check if the UI elements are visible
        // You may need to use a real ViewModel or a mock depending on your project setup
        // Here is a basic example:
        // composeTestRule.setContent {
        //     LoginScreen(viewModel = ..., onLoginSuccess = {}, onNavigateToRegister = {})
        // }
        // composeTestRule.onNodeWithText("Gebruikersnaam").assertIsDisplayed()
        // composeTestRule.onNodeWithText("Wachtwoord").assertIsDisplayed()
        // composeTestRule.onNodeWithText("Login").assertIsDisplayed()
    }
}
