# Teba (طيبة) — Personal Debt, Revenue & Expense Manager

A modern Android application built with **Kotlin** and **Jetpack Compose** for managing client debts, tracking payments, logging daily expenses, and calculating monthly and yearly revenues and net profits in real time using **Firebase**.

---

## Features

- **Client Management:**
  - Add new clients with name, initial debt balance, optional page number (1 to 6 digits), phone number, and notes.
  - Automatic ascending sort by page number (smallest first), with real-time search by client name or phone number.
  - **Inline Editing:** Tap any field on the client details screen (name, phone number, page number, notes, or total balance) to edit and save updates directly.
  - Delete a client along with all associated transaction subcollections atomically using Firestore Batches.

- **Debt & Payment Tracking:**
  - Record **Debt Additions** (amount, item name, date) and **Cash Payments** (amount, date, optional notes).
  - Built-in validation prevents negative balances by rejecting payments that exceed the client's current debt.
  - Chronological transaction history (newest first) with **Long-Press Deletion** that automatically recalculates the client's balance via atomic Firestore Transactions.

- **Revenue Analytics:**
  - Automatically calculates **Daily**, **Monthly**, and **Yearly** revenue from all recorded client payments, defaulting to the current date with dropdown selectors to inspect any day, month, or year.

- **Expense Tracking:**
  - Log expenses with amount, expense category/type, and date.
  - Filter records by month and year (sorted newest first), delete entries via long press, and view total monthly and yearly expenses at the bottom of the log.

- **Net Profit Calculation:**
  - Computes monthly and yearly net profit or loss for any selected month and year using:
    $$\text{Net Profit} = \text{Revenue} - \text{Expenses}$$

- **Authentication & Security:**
  - Phone-number-and-password sign-in powered by Firebase Authentication, paired with `BiometricPrompt` fingerprint unlock for release builds.
  - Strict per-user data isolation in Cloud Firestore enforced via owner-based security rules (`uid`).

---

## Tech Stack

- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose, Material Design 3, Navigation Compose
- **Asynchronous & State Management:** Kotlin Coroutines, StateFlow, Flow
- **Backend & Database:** Firebase Authentication, Cloud Firestore
- **Security:** AndroidX Biometric API, Firestore Security Rules

---
```text
app/src/main/java/com/example/debtmanager/
├── data/
│   └── repository/
│       └── FirebaseDebtRepositoryImpl.kt   # Firebase Auth & Firestore implementation
├── domain/
│   ├── model/
│   │   ├── Client.kt                       # Client domain model
│   │   ├── Transaction.kt                  # Debt addition & payment model
│   │   └── Expense.kt                      # Expense domain model
│   └── repository/
│       └── DebtRepository.kt               # Repository interface contract
└── presentation/
    ├── components/
    │   └── Dialogs.kt                      # Client & transaction input dialogs
    ├── screens/
    │   ├── DashboardAndRevenueScreens.kt   # Main dashboard & revenue screen
    │   ├── HomeScreen.kt                   # Client list & search screen
    │   ├── ClientDetailsScreen.kt          # Client profile, inline editing & transaction log
    │   ├── ExpensesScreen.kt               # Expense logging & filtering screen
    │   └── ProfitsScreen.kt                # Monthly & yearly profit screen
    └── viewmodel/
        └── MainViewModel.kt                # State management, filtering, sorting & UI logic

```

---

## Setup & Installation

1. **Clone the repository:**
   git clone https://github.com/ABDELRAHMAN-MAHM0UD/Accounting-System.git

2. **Configure Firebase:**
   - Create a project in the Firebase Console (https://console.firebase.google.com/).
   - Register an Android app using the package name `com.example.debtmanager`, download `google-services.json`, and place it inside the `app/` directory.
   - Enable **Email/Password** under **Authentication -> Sign-in method**.
   - Create a **Cloud Firestore** database and apply the following security rules:
     rules_version = '2';
     service cloud.firestore {
       match /databases/{database}/documents {
         match /users/{userId}/{document=**} {
           allow read, write: if request.auth != null && request.auth.uid == userId;
         }
       }
     }

3. **Build & Run:**
   - Open the project in **Android Studio**, sync Gradle dependencies, and run on an emulator or physical Android device.

---

## Architecture

The project follows **MVVM** combined with **Clean Architecture** principles for clear separation of concerns and maintainability:


## License

This project is open for personal and educational use.
