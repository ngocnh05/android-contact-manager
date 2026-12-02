# ContactManager — Android SQLite CRUD App

A native Android contact management application built with **Java**, local **SQLite** database (`SQLiteOpenHelper`), and background threading via **`ExecutorService`**.

## ✨ Key Features
- **Full CRUD Operations:** Add, view, update, and delete contacts persisted locally in `contacts.db`.
- **Asynchronous DB Execution:** Runs database queries on a dedicated single-thread `ExecutorService` to keep the UI thread responsive.
- **Input Validation & Confirmation:** Validates name/phone inputs and prompts an `AlertDialog` confirmation before deleting records.
- **Edge-to-Edge UI:** Uses `WindowCompat` & `WindowInsetsCompat` for modern Android display compatibility.

## 🛠️ Tech Stack
- **Language:** Java
- **Database:** SQLite (`SQLiteOpenHelper`, `ContentValues`, `Cursor`)
- **Concurrency:** `java.util.concurrent.ExecutorService`
- **UI:** AppCompat, `ListView`, `ArrayAdapter`, `AlertDialog`
