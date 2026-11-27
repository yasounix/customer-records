package com.example.customerrecords.ui.customers

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.customerrecords.model.CustomerStatus
import com.example.customerrecords.ui.theme.CustomerRecordsTheme
import kotlinx.coroutines.launch

@Composable
fun CustomerFormRoute(
  customerId: String?,
  viewModel: CustomerFormViewModel,
  onBack: () -> Unit,
  onCustomerSaved: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  CustomerFormScreen(
    customerId = customerId,
    uiState = uiState,
    onFullNameChange = viewModel::onFullNameChanged,
    onEmailChange = viewModel::onEmailChanged,
    onPhoneChange = viewModel::onPhoneChanged,
    onCompanyChange = viewModel::onCompanyChanged,
    onAddressChange = viewModel::onAddressChanged,
    onNotesChange = viewModel::onNotesChanged,
    onStatusChange = viewModel::onStatusChanged,
    onSave = viewModel::saveCustomer,
    onBack = onBack,
    onCustomerSaved = onCustomerSaved,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomerFormScreen(
  customerId: String?,
  uiState: CustomerFormUiState,
  onFullNameChange: (String) -> Unit,
  onEmailChange: (String) -> Unit,
  onPhoneChange: (String) -> Unit,
  onCompanyChange: (String) -> Unit,
  onAddressChange: (String) -> Unit,
  onNotesChange: (String) -> Unit,
  onStatusChange: (CustomerStatus) -> Unit,
  onSave: () -> Unit,
  onBack: () -> Unit,
  onCustomerSaved: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()

  LaunchedEffect(uiState.saved) {
    if (uiState.saved) {
      onCustomerSaved()
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text(if (customerId == null) "Add Customer" else "Edit Customer") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { scope.launch { onSave() } },
            enabled = !uiState.isSubmitting,
          ) {
            if (uiState.isSubmitting) {
              CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
              Icon(
                imageVector = Icons.Outlined.Save,
                contentDescription = "Save Customer",
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      uiState.errorMessage?.let { error ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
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

      OutlinedTextField(
        value = uiState.fullName,
        onValueChange = onFullNameChange,
        label = { Text("Full Name") },
        singleLine = true,
        enabled = !uiState.isSubmitting,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = uiState.email,
        onValueChange = onEmailChange,
        label = { Text("Email") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        enabled = !uiState.isSubmitting,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = uiState.phone,
        onValueChange = onPhoneChange,
        label = { Text("Phone") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
        enabled = !uiState.isSubmitting,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = uiState.company,
        onValueChange = onCompanyChange,
        label = { Text("Company") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        enabled = !uiState.isSubmitting,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = uiState.address,
        onValueChange = onAddressChange,
        label = { Text("Address") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        enabled = !uiState.isSubmitting,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = uiState.notes,
        onValueChange = onNotesChange,
        label = { Text("Notes") },
        enabled = !uiState.isSubmitting,
        modifier = Modifier.fillMaxWidth().height(80.dp),
      )
      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Status",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      var statusMenuOpen by remember { mutableStateOf(false) }
      DropdownMenu(
        expanded = statusMenuOpen,
        onDismissRequest = { statusMenuOpen = false },
      ) {
        CustomerStatus.entries.forEach { status ->
          DropdownMenuItem(
            onClick = {
              statusMenuOpen = false
              onStatusChange(status)
            },
            text = { Text(text = status.label) },
          )
        }
      }
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().clickable { statusMenuOpen = true },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(text = uiState.status.label, style = MaterialTheme.typography.bodyMedium)
          Spacer(modifier = Modifier.weight(1f))
          Icon(
            imageVector = Icons.Outlined.ArrowDropDown,
            contentDescription = "Select status",
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = { scope.launch { onSave() } },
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
          Text(if (customerId == null) "Add Customer" else "Save Changes")
        }
      }
    }
  }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CustomerFormPreview() {
  CustomerRecordsTheme {
    CustomerFormScreen(
      customerId = null,
      uiState = CustomerFormUiState(isLoading = false),
      onFullNameChange = {},
      onEmailChange = {},
      onPhoneChange = {},
      onCompanyChange = {},
      onAddressChange = {},
      onNotesChange = {},
      onStatusChange = {},
      onSave = {},
      onBack = {},
      onCustomerSaved = {},
    )
  }
}
