package com.example.customerrecords.ui.customers

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.customerrecords.model.Customer
import com.example.customerrecords.model.CustomerStatus
import com.example.customerrecords.model.UserProfile
import com.example.customerrecords.model.UserRole
import com.example.customerrecords.ui.components.CustomerAvatar
import com.example.customerrecords.ui.components.CustomerStatusBadge
import com.example.customerrecords.ui.theme.CustomerRecordsTheme

@Composable
fun CustomerListRoute(
  currentUser: UserProfile,
  viewModel: CustomerListViewModel,
  onCustomerClick: (String) -> Unit,
  onAddCustomerClick: () -> Unit,
  onManageUsersClick: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  CustomerListScreen(
    currentUser = currentUser,
    uiState = uiState,
    onSearchQueryChange = viewModel::onSearchQueryChanged,
    onStatusFilterSelected = viewModel::onStatusFilterSelected,
    onCustomerClick = onCustomerClick,
    onAddCustomerClick = onAddCustomerClick,
    onManageUsersClick = onManageUsersClick,
    onSignOut = onSignOut,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomerListScreen(
  currentUser: UserProfile,
  uiState: CustomerListUiState,
  onSearchQueryChange: (String) -> Unit,
  onStatusFilterSelected: (CustomerStatus?) -> Unit,
  onCustomerClick: (String) -> Unit,
  onAddCustomerClick: () -> Unit,
  onManageUsersClick: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showSignOutDialog by rememberSaveable { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(text = "Customer Records", fontWeight = FontWeight.Bold)
            Text(
              text = "${currentUser.displayName.ifBlank { currentUser.email }} • ${currentUser.role.label}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        actions = {
          if (currentUser.role == UserRole.ADMIN) {
            IconButton(onClick = onManageUsersClick) {
              Icon(
                imageVector = Icons.Outlined.AdminPanelSettings,
                contentDescription = "Manage Authorized Users",
              )
            }
          }
          IconButton(onClick = { showSignOutDialog = true }) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.Logout,
              contentDescription = "Sign Out",
            )
          }
        },
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = onAddCustomerClick,
        icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
        text = { Text("Add Customer") },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
    ) {
      OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text("Search name, company, email, phone") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(Icons.Outlined.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      )

      Row(
        modifier =
          Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = uiState.selectedStatus == null,
          onClick = { onStatusFilterSelected(null) },
          label = { Text("All (${uiState.totalCount})") },
        )
        FilterChip(
          selected = uiState.selectedStatus == CustomerStatus.ACTIVE,
          onClick = { onStatusFilterSelected(CustomerStatus.ACTIVE) },
          label = { Text("Active (${uiState.activeCount})") },
        )
        FilterChip(
          selected = uiState.selectedStatus == CustomerStatus.LEAD,
          onClick = { onStatusFilterSelected(CustomerStatus.LEAD) },
          label = { Text("Leads (${uiState.leadCount})") },
        )
        FilterChip(
          selected = uiState.selectedStatus == CustomerStatus.INACTIVE,
          onClick = { onStatusFilterSelected(CustomerStatus.INACTIVE) },
          label = { Text("Inactive (${uiState.inactiveCount})") },
        )
      }

      uiState.errorMessage?.let { error ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        ) {
          Text(
            text = error,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      when {
        uiState.isLoading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        uiState.customers.isEmpty() -> {
          EmptyCustomersState(
            hasFilter = uiState.searchQuery.isNotBlank() || uiState.selectedStatus != null,
            modifier = Modifier.fillMaxSize(),
          )
        }
        else -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(items = uiState.customers, key = { it.id }) { customer ->
              CustomerListCard(
                customer = customer,
                onClick = { onCustomerClick(customer.id) },
              )
            }
          }
        }
      }
    }
  }

  if (showSignOutDialog) {
    AlertDialog(
      onDismissRequest = { showSignOutDialog = false },
      title = { Text("Sign Out") },
      text = { Text("Are you sure you want to sign out of ${currentUser.email}?") },
      confirmButton = {
        TextButton(
          onClick = {
            showSignOutDialog = false
            onSignOut()
          }
        ) {
          Text("Sign Out")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun CustomerListCard(
  customer: Customer,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      CustomerAvatar(name = customer.fullName)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = customer.fullName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
          )
          CustomerStatusBadge(status = customer.status)
        }

        if (customer.company.isNotBlank()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.Business,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = customer.company,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (customer.email.isNotBlank()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.Email,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = customer.email,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        if (customer.phone.isNotBlank()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.Phone,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = customer.phone,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyCustomersState(hasFilter: Boolean, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Outlined.PeopleOutline,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(56.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = if (hasFilter) "No matching customers" else "No customer records yet",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text =
        if (hasFilter) "Try adjusting your search query or status filter."
        else "Tap Add Customer below to store your first customer record in Firebase.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CustomerListPreview() {
  CustomerRecordsTheme {
    CustomerListScreen(
      currentUser =
        UserProfile(
          uid = "u1",
          email = "admin@company.com",
          displayName = "Jordan Admin",
          role = UserRole.ADMIN,
        ),
      uiState =
        CustomerListUiState(
          isLoading = false,
          totalCount = 2,
          activeCount = 1,
          leadCount = 1,
          customers =
            listOf(
              Customer(
                id = "c1",
                fullName = "Ada Lovelace",
                company = "Analytical Engines Ltd",
                email = "ada@analytical.io",
                phone = "+1 555-0101",
                status = CustomerStatus.ACTIVE,
              ),
              Customer(
                id = "c2",
                fullName = "Grace Hopper",
                company = "Compiler Systems",
                email = "grace@compiler.dev",
                phone = "+1 555-0199",
                status = CustomerStatus.LEAD,
              ),
            ),
        ),
      onSearchQueryChange = {},
      onStatusFilterSelected = {},
      onCustomerClick = {},
      onAddCustomerClick = {},
      onManageUsersClick = {},
      onSignOut = {},
    )
  }
}
