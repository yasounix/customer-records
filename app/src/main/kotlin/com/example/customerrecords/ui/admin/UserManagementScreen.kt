package com.example.customerrecords.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.customerrecords.model.UserProfile
import com.example.customerrecords.model.UserRole
import com.example.customerrecords.ui.components.UserRoleBadge
import com.example.customerrecords.ui.components.UserAvatarIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
  viewModel: UserManagementViewModel,
  currentUserUid: String,
  onNavigateBack: () -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.roleUpdateMessage) {
    uiState.roleUpdateMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearRoleUpdateMessage()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("User Management", style = MaterialTheme.typography.titleLarge)
            if (!uiState.isLoading) {
              Text(
                "${uiState.users.size} user(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.Outlined.ArrowBack, contentDescription = "Navigate back")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
      )
    },
    snackbarHost = {
      SnackbarHost(snackbarHostState) { data ->
        Snackbar(snackbarData = data, modifier = Modifier.padding(16.dp))
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      // Search bar
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = viewModel::onSearchQueryChanged,
        placeholder = { Text("Search by name, email, or role…") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
              Icon(Icons.Outlined.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      )

      when {
        uiState.isLoading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        uiState.errorMessage != null -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(32.dp),
            ) {
              Icon(
                Icons.Outlined.AdminPanelSettings,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.error,
              )
              Spacer(Modifier.height(16.dp))
              Text(
                uiState.errorMessage!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }
        }
        uiState.users.isEmpty() -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(32.dp),
            ) {
              Icon(
                Icons.Outlined.People,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(16.dp))
              Text(
                if (uiState.searchQuery.isNotEmpty()) "No users match your search."
                else "No users found.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        else -> {
          LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(uiState.users, key = { it.uid }) { user ->
              UserRow(
                user = user,
                isCurrentUser = user.uid == currentUserUid,
                isUpdating = user.uid in uiState.updatingUids,
                onRoleChange = { newRole -> viewModel.updateRole(user.uid, newRole) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun UserRow(
  user: UserProfile,
  isCurrentUser: Boolean,
  isUpdating: Boolean,
  onRoleChange: (UserRole) -> Unit,
) {
  var showRoleDialog by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier.fillMaxWidth(),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      UserAvatarIcon(displayName = user.displayName, role = user.role)

      Spacer(Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = user.displayName.ifBlank { "—" },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (isCurrentUser) {
            Spacer(Modifier.width(6.dp))
            Text(
              "(you)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Text(
          text = user.email,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        UserRoleBadge(role = user.role)
      }

      Spacer(Modifier.width(12.dp))

      if (isUpdating) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
      } else {
        OutlinedButton(
          onClick = { showRoleDialog = true },
          enabled = !isCurrentUser,
        ) {
          Text("Change")
        }
      }
    }
  }

  if (showRoleDialog) {
    RolePickerDialog(
      currentRole = user.role,
      displayName = user.displayName.ifBlank { user.email },
      onDismiss = { showRoleDialog = false },
      onConfirm = { newRole ->
        showRoleDialog = false
        onRoleChange(newRole)
      },
    )
  }
}

@Composable
private fun RolePickerDialog(
  currentRole: UserRole,
  displayName: String,
  onDismiss: () -> Unit,
  onConfirm: (UserRole) -> Unit,
) {
  var selectedRole by rememberSaveable { mutableStateOf(currentRole) }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null) },
    title = { Text("Change Role") },
    text = {
      Column {
        Text(
          "Select a new role for $displayName:",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        UserRole.entries.forEach { role ->
          RoleOption(
            role = role,
            isSelected = role == selectedRole,
            onSelected = { selectedRole = role },
          )
          Spacer(Modifier.height(4.dp))
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onConfirm(selectedRole) },
        enabled = selectedRole != currentRole,
      ) {
        Text("Apply")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
private fun RoleOption(role: UserRole, isSelected: Boolean, onSelected: () -> Unit) {
  val containerColor =
    if (isSelected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
  val contentColor =
    if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface

  Card(
    onClick = onSelected,
    colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      UserRoleBadge(role = role)
      Spacer(Modifier.width(12.dp))
      Text(
        role.label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier.weight(1f),
      )
    }
  }
}
