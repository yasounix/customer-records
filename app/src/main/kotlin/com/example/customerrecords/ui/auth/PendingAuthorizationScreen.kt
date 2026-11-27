package com.example.customerrecords.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.customerrecords.model.AuthSessionState
import com.example.customerrecords.model.UserRole
import com.example.customerrecords.ui.theme.CustomerRecordsTheme
import kotlinx.coroutines.launch

@Composable
fun PendingAuthorizationScreen(
  state: AuthSessionState.Unauthorized,
  onRefreshAccess: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val isRevoked = state.role == UserRole.REVOKED

  Scaffold(
    modifier = modifier.fillMaxSize(),
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color =
          if (isRevoked) MaterialTheme.colorScheme.errorContainer
          else MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.size(72.dp),
      ) {
        Icon(
          imageVector = if (isRevoked) Icons.Outlined.Block else Icons.Outlined.HourglassTop,
          contentDescription = null,
          tint =
            if (isRevoked) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.padding(18.dp),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = if (isRevoked) "Access Revoked" else "Authorization Required",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text =
          if (isRevoked) {
            "Your account access to customer records has been revoked. Contact an administrator if this is unexpected."
          } else {
            "Your account is signed in, but an administrator must authorize your access before you can view or manage customer records."
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(20.dp))

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Account Details",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          if (state.displayName.isNotBlank()) {
            Text(text = "Name: ${state.displayName}", style = MaterialTheme.typography.bodyMedium)
          }
          Text(text = "Email: ${state.email}", style = MaterialTheme.typography.bodyMedium)
          Text(
            text = "Status: ${state.role.label}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "UID: ${state.uid}",
              style = MaterialTheme.typography.bodySmall,
              fontFamily = FontFamily.Monospace,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = {
                clipboardManager.setText(AnnotatedString(state.uid))
                scope.launch { snackbarHostState.showSnackbar("User UID copied") }
              }
            ) {
              Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy UID")
            }
          }
        }
      }

      if (!isRevoked) {
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text =
              "First-time setup: An admin can approve you from the Authorized Users screen, or for the initial admin, set role = \"admin\" on Firestore document users/${state.uid}.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      state.errorMessage?.let { error ->
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = error,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = onRefreshAccess,
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(8.dp))
        Text("Check Authorization")
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedButton(
        onClick = onSignOut,
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text("Sign Out")
      }
    }
  }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PendingAuthorizationPreview() {
  CustomerRecordsTheme {
    PendingAuthorizationScreen(
      state =
        AuthSessionState.Unauthorized(
          uid = "abc123456789",
          email = "staff@company.com",
          displayName = "Jordan Taylor",
          role = UserRole.PENDING,
        ),
      onRefreshAccess = {},
      onSignOut = {},
    )
  }
}
