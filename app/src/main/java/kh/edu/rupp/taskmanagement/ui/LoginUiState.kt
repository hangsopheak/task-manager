package kh.edu.rupp.taskmanagement.ui

import kh.edu.rupp.taskmanagement.auth.AuthError

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Submitting : LoginUiState
    data object SignedIn : LoginUiState
    data class Error(val error: AuthError) : LoginUiState
}
