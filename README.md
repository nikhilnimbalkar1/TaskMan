# Android To-Do App

A beautiful, modern To-Do application built with Kotlin and Jetpack Compose.

## Features
- **Create Tasks**: Add tasks with titles, summaries, and due dates.
- **Task Status**: Mark tasks as TODO, IN PROGRESS, or DONE.
- **Collections**: Group tasks into collections.
- **Notifications**: Get reminded 3 hours before a task is due.
- **Dashboard**: Prioritize and view your tasks.
- **Local Storage**: All data is stored locally using Room Database.
- **Import/Export**: Backup your data to a JSON file.

## How to Build and Install

### Prerequisites
- Android Studio Hedgehog or later.
- JDK 17 or later.

### Steps
1. **Open the Project**:
   - Open Android Studio.
   - Select "Open" and navigate to the `TodoApp` directory.

2. **Sync Gradle**:
   - Android Studio should automatically sync the project. If not, click "File" > "Sync Project with Gradle Files".

3. **Run the App**:
   - Connect your Android device or start an Emulator.
   - Click the "Run" button (green play icon) in the toolbar.

### Export/Import Data
- **Export**: Go to the Dashboard, tap the 3-dot menu, and select "Export Data". The file will be saved to `Android/data/com.example.todoapp/files/todo_backup.json`.
- **Import**: Tap the 3-dot menu and select "Import Data". Ensure the backup file exists in the same location.

## Architecture
- **MVVM**: Model-View-ViewModel pattern.
- **Jetpack Compose**: Modern UI toolkit.
- **Room**: Local database.
- **WorkManager**: Background task scheduling for notifications.
