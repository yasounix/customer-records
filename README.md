Customer Records
Functioning
User login and account creation with Firebase Authentication (email/password)
Authorization gate: new accounts start as Pending until an admin approves them
Full customer record management: create, view, edit, and delete customers stored in Cloud Firestore
Search customers by name, company, email, or phone
Filter customers by status (Active, Lead, Inactive)
Customer details with contact actions (call, email) and audit trail (created/updated by and when)
Admin user management: view all users and change roles (Admin, Staff, Pending, Revoked)
Password reset via email
Tech Stack
Language: Kotlin
UI: Jetpack Compose (Material 3)
Navigation: androidx.navigation3
Backend: Firebase Authentication, Cloud Firestore
Build System: Gradle (Kotlin DSL)
Minimum SDK: 24
Target SDK: 36
