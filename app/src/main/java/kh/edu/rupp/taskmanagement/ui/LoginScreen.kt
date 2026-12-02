package kh.edu.rupp.taskmanagement.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kh.edu.rupp.taskmanagement.R
import kh.edu.rupp.taskmanagement.auth.AuthError
import kh.edu.rupp.taskmanagement.ui.form.LoginFormState
import kh.edu.rupp.taskmanagement.ui.form.MIN_PASSWORD_LENGTH
import kh.edu.rupp.taskmanagement.ui.theme.TaskManagerTheme

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val form = remember { LoginFormState() }
    val isSubmitting = uiState is LoginUiState.Submitting
    Column(
        // this screen sits outside AppScaffold, so it clears the system bars itself
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp, top = 64.dp, end = 32.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(R.string.login_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            OutlinedTextField(
                value = form.email,
                onValueChange = { form.email = it },
                label = { Text(stringResource(R.string.login_email)) },
                isError = form.showEmailError,
                supportingText = {
                    if (form.showEmailError) Text(stringResource(R.string.login_email_error))
                },
                singleLine = true,
                // the right keyboard is the cheapest help a form can give
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.password,
                onValueChange = { form.password = it },
                label = { Text(stringResource(R.string.login_password)) },
                isError = form.showPasswordError,
                supportingText = {
                    if (form.showPasswordError) {
                        Text(stringResource(R.string.login_password_error, MIN_PASSWORD_LENGTH))
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                // hiding the characters is a way of drawing the value, not a different field
                visualTransformation =
                    if (form.isPasswordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { form.isPasswordVisible = !form.isPasswordVisible }) {
                        Icon(
                            painterResource(
                                if (form.isPasswordVisible) R.drawable.ic_visibility_off
                                else R.drawable.ic_visibility
                            ),
                            contentDescription = stringResource(
                                if (form.isPasswordVisible) R.string.login_hide_password
                                else R.string.login_show_password
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (uiState is LoginUiState.Error) {
                Text(
                    stringResource(errorText(uiState.error)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                // a second tap while waiting would send the same request twice
                onClick = { if (!isSubmitting) onSignIn(form.email, form.password) },
                enabled = form.isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.login_signing_in))
                } else {
                    Text(stringResource(R.string.login_sign_in))
                }
            }
            // the demo account goes into the fields first, so the room sees exactly what is sent
            TextButton(
                onClick = {
                    form.email = DEMO_EMAIL
                    form.password = DEMO_PASSWORD
                    form.isPasswordVisible = true
                    onCreateAccount(DEMO_EMAIL, DEMO_PASSWORD)
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.login_create_account),
                    textDecoration = TextDecoration.Underline
                )
            }
        }
    }
}

// the same every time, so a second tap shows the account-exists message and Sign in works
private const val DEMO_EMAIL = "demo@example.com"
private const val DEMO_PASSWORD = "demo1234"

// the screen owns the wording, one sentence for each thing that can go wrong
private fun errorText(error: AuthError): Int = when (error) {
    AuthError.WEAK_PASSWORD -> R.string.auth_weak_password
    AuthError.WRONG_CREDENTIALS -> R.string.auth_wrong_credentials
    AuthError.ACCOUNT_EXISTS -> R.string.auth_account_exists
    AuthError.NO_CONNECTION -> R.string.auth_no_connection
    AuthError.OTHER -> R.string.auth_other
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    TaskManagerTheme {
        LoginScreen(LoginUiState.Idle, onSignIn = { _, _ -> }, onCreateAccount = { _, _ -> })
    }
}
