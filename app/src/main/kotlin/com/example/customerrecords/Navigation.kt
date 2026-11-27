package com.example.customerrecords

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.customerrecords.data.AuthRepository
import com.example.customerrecords.data.CustomerRepository
import com.example.customerrecords.model.AuthSessionState
import com.example.customerrecords.model.UserProfile
import com.example.customerrecords.ui.admin.UserManagementScreen
import com.example.customerrecords.ui.admin.UserManagementViewModel
import com.example.customerrecords.ui.auth.AuthRoute
import com.example.customerrecords.ui.auth.AuthViewModel
import com.example.customerrecords.ui.auth.FirebaseSetupScreen
import com.example.customerrecords.ui.auth.PendingAuthorizationScreen
import com.example.customerrecords.ui.auth.SessionViewModel
import com.example.customerrecords.ui.customers.CustomerDetailRoute
import com.example.customerrecords.ui.customers.CustomerDetailViewModel
import com.example.customerrecords.ui.customers.CustomerFormRoute
import com.example.customerrecords.ui.customers.CustomerFormViewModel
import com.example.customerrecords.ui.customers.CustomerListRoute
import com.example.customerrecords.ui.customers.CustomerListViewModel
import com.example.customerrecords.ui.theme.CustomerRecordsTheme

@Composable
fun MainNavigation() {
  val context = LocalContext.current
  val application = context.applicationContext as CustomerRecordsApplication
  val container: AppContainer = application.container

  val sessionViewModel = viewModel { SessionViewModel(container.authRepository) }
  val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()
  val currentState = sessionState

  CustomerRecordsTheme {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      when (currentState) {
        is AuthSessionState.FirebaseNotConfigured -> {
          FirebaseSetupScreen(modifier = Modifier.fillMaxSize())
        }
        AuthSessionState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        AuthSessionState.Unauthenticated -> {
          AuthRoute(
            viewModel = AuthViewModel(container.authRepository),
            modifier = Modifier.fillMaxSize(),
          )
        }
        is AuthSessionState.Unauthorized -> {
          PendingAuthorizationScreen(
            state = currentState,
            onRefreshAccess = { sessionViewModel.refreshAccess() },
            onSignOut = { sessionViewModel.signOut() },
            modifier = Modifier.fillMaxSize(),
          )
        }
        is AuthSessionState.Authorized -> {
          CustomerNavigation(
            currentUser = currentState.profile,
            authRepository = container.authRepository,
            customerRepository = container.customerRepository,
            onSignOut = { sessionViewModel.signOut() },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }
  }
}

@Composable
fun CustomerNavigation(
  currentUser: UserProfile,
  authRepository: AuthRepository,
  customerRepository: CustomerRepository,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val backStack = rememberNavBackStack(CustomerListDest)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider = entryProvider {
      entry<CustomerListDest> {
        CustomerListRoute(
          currentUser = currentUser,
          viewModel = CustomerListViewModel(customerRepository),
          onCustomerClick = { customerId ->
            backStack.add(CustomerDetailDest(customerId))
          },
          onAddCustomerClick = {
            backStack.add(CustomerFormDest(null))
          },
          onManageUsersClick = {
            backStack.add(UserManagementDest)
          },
          onSignOut = onSignOut,
          modifier = Modifier.fillMaxSize(),
        )
      }
      entry<CustomerDetailDest> { dest ->
        CustomerDetailRoute(
          viewModel = CustomerDetailViewModel(dest.customerId, customerRepository),
          onBack = { backStack.removeLastOrNull() },
          onEditClick = { customerId ->
            backStack.add(CustomerFormDest(customerId))
          },
          modifier = Modifier.fillMaxSize(),
        )
      }
      entry<CustomerFormDest> { dest ->
        CustomerFormRoute(
          customerId = dest.customerId,
          viewModel = CustomerFormViewModel(dest.customerId, customerRepository, currentUser),
          onBack = { backStack.removeLastOrNull() },
          onCustomerSaved = { backStack.removeLastOrNull() },
          modifier = Modifier.fillMaxSize(),
        )
      }
      entry<UserManagementDest> {
        UserManagementScreen(
          viewModel = UserManagementViewModel(authRepository),
          currentUserUid = currentUser.uid,
          onNavigateBack = { backStack.removeLastOrNull() },
        )
      }
    },
  )
}
