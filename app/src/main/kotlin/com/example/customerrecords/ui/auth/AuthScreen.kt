package com.example.customerrecords.ui.auth

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.customerrecords.ui.theme.CustomerRecordsTheme

@Composable
fun AuthRoute(viewModel: AuthViewModel, modifier: Modifier = Modifier) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  AuthScreen(
    uiState = uiState,
    onModeChange = viewModel::setSignUpMode,
    onDisplayNameChange = viewModel::onDisplayNameChanged,
    onEmailChange = viewModel::onEmailChanged,
    onPasswordChange = viewModel::onPasswordChanged,
    onConfirmPasswordChange = viewModel::onConfirmPasswordChanged,
    onSubmit = viewModel::submit,
    onSendPasswordReset = viewModel::sendPasswordReset,
    modifier = modifier,
  )
}

@Composable
internal fun AuthScreen(
  uiState: AuthUiState,
  onModeChange: (Boolean) -> Unit,
  onDisplayNameChange: (String) -> Unit,
  onEmailChange: (String) -> Unit,
  onPasswordChange: (String) -> Unit,
  onConfirmPasswordChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onSendPasswordReset: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var passwordVisible by rememberSaveable { mutableStateOf(false) }
  var showResetDialog by rememberSaveable { mutableStateOf(false) }

  Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(72.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Badge,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(18.dp),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Customer Records",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Authorized staff portal backed by Firebase",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(24.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = !uiState.isSignUpMode,
          onClick = { onModeChange(false) },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          enabled = !uiState.isSubmitting,
        ) {
          Text("Sign In")
        }
        SegmentedButton(
          selected = uiState.isSignUpMode,
          onClick = { onModeChange(true) },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          enabled = !uiState.isSubmitting,
        ) {
          Text("Create Account")
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      AnimatedVisibility(visible = uiState.isSignUpMode) {
        Column {
          OutlinedTextField(
            value = uiState.displayName,
            onValueChange = onDisplayNameChange,
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
            singleLine = true,
            enabled = !uiState.isSubmitting,
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
              ),
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(12.dp))
        }
      }

      OutlinedTextField(
        value = uiState.email,
        onValueChange = onEmailChange,
        label = { Text("Work Email") },
        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
        singleLine = true,
        enabled = !uiState.isSubmitting,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
          ),
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = uiState.password,
        onValueChange = onPasswordChange,
        label = { Text("Password") },
        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
              imageVector =
                if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
              contentDescription = if (passwordVisible) "Hide password" else "Show password",
            )
          }
        },
        visualTransformation =
          if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        enabled = !uiState.isSubmitting,
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (uiState.isSignUpMode) ImeAction.Next else ImeAction.Done,
          ),
        keyboardActions =
          KeyboardActions(
            onDone = { if (!uiState.isSignUpMode) onSubmit() }
          ),
        modifier = Modifier.fillMaxWidth(),
      )

      AnimatedVisibility(visible = uiState.isSignUpMode) {
        Column {
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedTextField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = { Text("Confirm Password") },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            visualTransformation =
              if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            enabled = !uiState.isSubmitting,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
              ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      if (!uiState.isSignUpMode) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          TextButton(
            onClick = { showResetDialog = true },
            enabled = !uiState.isSubmitting,
          ) {
            Text("Forgot password?")
          }
        }
      } else {
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text =
              "New accounts are created in Pending status and require an administrator to authorize access before customer records become visible.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      uiState.errorMessage?.let { error ->
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.errorContainer,
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = error,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      uiState.infoMessage?.let { info ->
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = info,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = onSubmit,
        enabled = !uiState.isSubmitting,
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        if (uiState.isSubmitting) {
          CircularProgressIndicator(
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
          )
        } else {
          Text(if (uiState.isSignUpMode) "Create Account" else "Sign In")
        }
      }
    }
  }

  if (showResetDialog) {
    PasswordResetDialog(
      initialEmail = uiState.email,
      onDismiss = { showResetDialog = false },
      onConfirm = { email ->
        showResetDialog = false
        onSendPasswordReset(email)
      },
    )
  }
}

@Composable
private fun PasswordResetDialog(
  initialEmail: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var email by remember(initialEmail) { mutableStateOf(initialEmail) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Reset Password") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Enter your account email address to receive a password reset link.",
          style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(email) }) { Text("Send Link") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AuthScreenPreview() {
  CustomerRecordsTheme {
    AuthScreen(
      uiState = AuthUiState(email = "alex@company.com"),
      onModeChange = {},
      onDisplayNameChange = {},
      onEmailChange = {},
      onPasswordChange = {},
      onConfirmPasswordChange = {},
      onSubmit = {},
      onSendPasswordReset = {},
    )
  }
}
