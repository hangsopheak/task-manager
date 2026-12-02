package kh.edu.rupp.taskmanagement.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kh.edu.rupp.taskmanagement.auth.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val repository = AuthRepository()

    var uiState by mutableStateOf<LoginUiState>(LoginUiState.Idle)
        private set

    // asked each time, not kept: Firebase remembers the user, not the app
    val isSignedIn: Boolean
        get() = repository.isSignedIn

    val email: String?
        get() = repository.email

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            uiState = LoginUiState.Submitting
            val error = repository.signIn(email, password)
            uiState = if (error == null) LoginUiState.SignedIn else LoginUiState.Error(error)
        }
    }

    fun createAccount(email: String, password: String) {
        viewModelScope.launch {
            uiState = LoginUiState.Submitting
            val error = repository.createAccount(email, password)
            uiState = if (error == null) LoginUiState.SignedIn else LoginUiState.Error(error)
        }
    }

    // back to Idle, so the login screen opens with working buttons, not a spinner
    fun signOut() {
        repository.signOut()
        uiState = LoginUiState.Idle
    }
}
