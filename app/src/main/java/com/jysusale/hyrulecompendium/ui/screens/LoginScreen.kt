package com.jysusale.hyrulecompendium.ui.screens

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.jysusale.hyrulecompendium.R

private enum class EmailFieldError {
    None,
    Required,
    InvalidFormat
}

private enum class PasswordFieldError {
    None,
    Required
}

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onSignInSuccess: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    // Password is kept only in composition memory and is deliberately not saveable.
    var password by remember { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf(EmailFieldError.None) }
    var passwordError by rememberSaveable { mutableStateOf(PasswordFieldError.None) }
    var credentialsError by rememberSaveable { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val passwordFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_hyrule_emblem),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.login_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.login_subtitle),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { value ->
                            email = value
                            emailError = EmailFieldError.None
                            credentialsError = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.email_label)) },
                        singleLine = true,
                        isError = emailError != EmailFieldError.None,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { passwordFocusRequester.requestFocus() }
                        ),
                        supportingText = {
                            when (emailError) {
                                EmailFieldError.Required -> Text(stringResource(R.string.error_email_required))
                                EmailFieldError.InvalidFormat -> Text(stringResource(R.string.error_email_format))
                                EmailFieldError.None -> Unit
                            }
                        }
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { value ->
                            password = value
                            passwordError = PasswordFieldError.None
                            credentialsError = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(passwordFocusRequester),
                        label = { Text(stringResource(R.string.password_label)) },
                        singleLine = true,
                        isError = passwordError != PasswordFieldError.None || credentialsError,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        trailingIcon = {
                            TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                Text(
                                    stringResource(
                                        if (passwordVisible) R.string.action_hide_password
                                        else R.string.action_show_password
                                    )
                                )
                            }
                        },
                        supportingText = {
                            when {
                                passwordError == PasswordFieldError.Required ->
                                    Text(stringResource(R.string.error_password_required))
                                credentialsError ->
                                    Text(stringResource(R.string.error_invalid_credentials))
                            }
                        }
                    )

                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            emailError = EmailFieldError.None
                            passwordError = PasswordFieldError.None
                            credentialsError = false

                            val normalizedEmail = email.trim()
                            emailError = when {
                                normalizedEmail.isEmpty() -> EmailFieldError.Required
                                !Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches() ->
                                    EmailFieldError.InvalidFormat
                                else -> EmailFieldError.None
                            }
                            if (password.isEmpty()) {
                                passwordError = PasswordFieldError.Required
                            }

                            if (emailError != EmailFieldError.None ||
                                passwordError != PasswordFieldError.None
                            ) {
                                return@Button
                            }

                            // Email comparison is exact and case-sensitive after trimming outer whitespace.
                            if (normalizedEmail == DEMO_EMAIL && password == DEMO_PASSWORD) {
                                password = ""
                                passwordVisible = false
                                focusManager.clearFocus()
                                onSignInSuccess()
                            } else {
                                credentialsError = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.action_sign_in))
                    }
                }
            }
        }
    }
}

// Demo credentials are embedded in a client app and are not suitable for protecting real accounts.
private const val DEMO_EMAIL = "tallercmovil@gmail.com"
private const val DEMO_PASSWORD = "t4ll3rcm0v1l?"
