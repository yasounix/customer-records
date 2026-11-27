package com.example.customerrecords

import android.app.Application
import com.example.customerrecords.data.AuthRepository
import com.example.customerrecords.data.CustomerRepository
import com.example.customerrecords.data.FirebaseAuthRepository
import com.example.customerrecords.data.FirestoreCustomerRepository

interface AppContainer {
  val authRepository: AuthRepository
  val customerRepository: CustomerRepository
}

class DefaultAppContainer(application: Application) : AppContainer {
  override val authRepository: AuthRepository by lazy { FirebaseAuthRepository(application) }
  override val customerRepository: CustomerRepository by lazy { FirestoreCustomerRepository(application) }
}

class CustomerRecordsApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = DefaultAppContainer(this)
  }
}
