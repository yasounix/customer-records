package com.example.customerrecords.data

import android.content.Context
import com.google.firebase.FirebaseApp

object FirebaseSessionProvider {
  fun isFirebaseConfigured(context: Context): Boolean {
    return runCatching {
      FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    }.getOrDefault(false)
  }
}
