package com.example.customerrecords.ui.customers

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.customerrecords.model.Customer
import com.example.customerrecords.model.CustomerStatus
import com.example.customerrecords.ui.components.CustomerAvatar
import com.example.customerrecords.ui.components.CustomerStatusBadge
import com.example.customerrecords.ui.components.formatTimestamp
import com.example.customerrecords.ui.theme.CustomerRecordsTheme

@Composable
fun CustomerDetailRoute(
  viewModel: CustomerDetailViewModel,
  onBack: () -> Unit,
  onEditClick: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  CustomerDetailScreen(
    uiState = uiState,
    onBack = onBack,
    onEditClick = onEditClick,
    onDeleteConfirm = { viewModel.deleteCustomer(onDeleted = onBack) },
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomerDetailScreen(
  uiState: CustomerDetailUiState,
  onBack: () -> Unit,
  onEditClick: (String) -> Unit,
  onDeleteConfirm: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
  val context = LocalContext.current

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Customer Details") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (uiState is CustomerDetailUiState.Ready) {
            IconButton(
              onClick = { onEditClick(uiState.customer.id) },
              enabled = !uiState.isDeleting,
            ) {
              Icon(Icons.Outlined.Edit, contentDescription = "Edit Customer")
            }
            IconButton(
              onClick = { showDeleteDialog = true },
              enabled = !uiState.isDeleting,
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete Customer",
                tint = MaterialTheme.colorScheme.error,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    when (uiState) {
      CustomerDetailUiState.Loading -> {
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      }
      CustomerDetailUiState.NotFound -> {
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text("Customer record was not found or has been deleted.")
        }
      }
      is CustomerDetailUiState.Error -> {
        Box(
          modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = uiState.message,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
      is CustomerDetailUiState.Ready -> {
        val customer = uiState.customer
        Column(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(innerPadding)
              .verticalScroll(rememberScrollState())
              .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          uiState.actionError?.let { error ->
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = error,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          Card(
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              CustomerAvatar(name = customer.fullName, size = 64.dp)
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = customer.fullName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
              )
              if (customer.company.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = customer.company,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              CustomerStatusBadge(status = customer.status)

              if (customer.phone.isNotBlank() || customer.email.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  if (customer.phone.isNotBlank()) {
                    FilledTonalButton(
                      onClick = {
                        runCatching {
                          context.startActivity(
                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${customer.phone}"))
                          )
                        }
                      }
                    ) {
                      Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Call")
                    }
                  }
                  if (customer.email.isNotBlank()) {
                    FilledTonalButton(
                      onClick = {
                        runCatching {
                          context.startActivity(
                            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${customer.email}"))
                          )
                        }
                      }
                    ) {
                      Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Email")
                    }
                  }
                }
              }
            }
          }

          Card(
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "Contact Information",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
              DetailInfoRow(
                icon = Icons.Outlined.Email,
                label = "Email",
                value = customer.email.ifBlank { "Not provided" },
              )
              DetailInfoRow(
                icon = Icons.Outlined.Phone,
                label = "Phone",
                value = customer.phone.ifBlank { "Not provided" },
              )
              DetailInfoRow(
                icon = Icons.Outlined.Business,
                label = "Company",
                value = customer.company.ifBlank { "Not provided" },
              )
              DetailInfoRow(
                icon = Icons.Outlined.LocationOn,
                label = "Address",
                value = customer.address.ifBlank { "Not provided" },
              )
            }
          }

          Card(
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Notes,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Notes",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              Text(
                text = customer.notes.ifBlank { "No notes recorded." },
                style = MaterialTheme.typography.bodyMedium,
                color =
                  if (customer.notes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                  else MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Card(
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Audit Trail",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
              if (customer.createdByEmail.isNotBlank()) {
                Text(
                  text = "Created by: ${customer.createdByEmail}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = "Created: ${formatTimestamp(customer.createdAtMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "Last updated: ${formatTimestamp(customer.updatedAtMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }

  if (showDeleteDialog && uiState is CustomerDetailUiState.Ready) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Delete Customer") },
      text = {
        Text(
          "Delete ${uiState.customer.fullName}'s record from Firebase? This action cannot be undone."
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteDialog = false
            onDeleteConfirm()
          }
        ) {
          Text("Delete", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun DetailInfoRow(icon: ImageVector, label: String, value: String) {
  Row(verticalAlignment = Alignment.Top) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(20.dp).padding(top = 2.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
      )
    }
  }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CustomerDetailPreview() {
  CustomerRecordsTheme {
    CustomerDetailScreen(
      uiState =
        CustomerDetailUiState.Ready(
          Customer(
            id = "c1",
            fullName = "Ada Lovelace",
            company = "Analytical Engines Ltd",
            email = "ada@analytical.io",
            phone = "+1 555-0101",
            address = "10 Downing Street, London",
            status = CustomerStatus.ACTIVE,
            notes = "Enterprise tier renewal scheduled for Q2.",
            createdByEmail = "admin@company.com",
          )
        ),
      onBack = {},
      onEditClick = {},
      onDeleteConfirm = {},
    )
  }
}
