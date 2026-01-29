package rentmycar.app

import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import rentmycar.app.core.network.NetworkResult
import rentmycar.app.core.storage.UserManager
import rentmycar.app.domain.model.User
import rentmycar.app.domain.usecase.LoginUseCase
import rentmycar.app.presentation.login.LoginViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val mockLoginUseCase: LoginUseCase = mockk()
    private val mockUserManager: UserManager = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with correct credentials updates state to logged in`() = runTest {
        val viewModel = LoginViewModel(mockLoginUseCase, mockUserManager)

        val testUser = User(
            id = 1,
            username = "test",
            email = "test@rentmycar.nl",
            bonusPoints = 0,
            role = "USER"
        )

        // LoginUseCase -> succes
        coEvery { mockLoginUseCase.invoke(any(), any()) } returns NetworkResult.Success(testUser)

        // UserManager -> BELANGRIJK: zorg dat getUser() ook testUser teruggeeft
        coEvery { mockUserManager.saveUser(any()) } returns Unit
        coEvery { mockUserManager.getUser() } returns testUser

        // alleen nodig als je ViewModel hasUser() gebruikt
        every { mockUserManager.hasUser() } returns true

        viewModel.login("test", "password")

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isLoggedIn)
        assertEquals(testUser, state.user)
        assertNull(state.error)
    }

    @Test
    fun `login with wrong credentials updates state with error`() = runTest {
        // Make ViewModel with fakes
        val viewModel = LoginViewModel(mockLoginUseCase, mockUserManager)
        // Fake: LoginUseCase returns error
        coEvery { mockLoginUseCase.invoke(any(), any()) } returns NetworkResult.Error("Invalid credentials")

        // Fake: UserManager returns no user
        coEvery { mockUserManager.getUser() } returns null
        // Fake: UserManager says no user
        every { mockUserManager.hasUser() } returns false
        // Try to login
        viewModel.login("test", "wrong")
        // Wait for coroutines
        advanceUntilIdle()
        // Get state from ViewModel
        val state = viewModel.uiState.value
        // Check: user is not logged in
        assertFalse(state.isLoggedIn)
        // Check: there is an error
        assertNotNull(state.error)
    }
}
