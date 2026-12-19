# Mobile Communication & Utility App

A native Android application developed in Java as an academic mobile application development project. The application combines account management, communication tools, media utilities, and device-related features in one Android application.

> **Project Status:** Academic / Learning Project. Some features depend on device hardware, runtime permissions, network connectivity, or external service configuration. This project is not presented as a production-ready application.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Screenshots and Diagrams](#screenshots-and-diagrams)
- [Technology Stack](#technology-stack)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
- [Permissions and Device Requirements](#permissions-and-device-requirements)
- [Database](#database)
- [External Services and Credentials](#external-services-and-credentials)
- [Project Structure](#project-structure)
- [Data and Privacy](#data-and-privacy)
- [Known Limitations](#known-limitations)
- [Author](#author)
- [License](#license)

---

## Overview

The application is built using the Android SDK and Java. It demonstrates several Android development concepts, including:

- Activity-based application development and navigation.
- User authentication and profile management interfaces.
- Local database persistence.
- Runtime permission handling.
- Media access and device hardware integration.
- Communication-related functionality.
- Integration with external services.

**Application ID:** `com.example.mobileappdevelopment`

## Features

### 1. Account and Profile Management

- Login and registration interfaces.
- User profile viewing and editing.
- Local user and session data management.
- Input validation helpers.

### 2. Communication

- Phone-call interface and call-history functionality.
- SMS-related screens and verification workflow.
- Email composition functionality.
- In-app chat and support-chat screens.
- AI chat interface.

### 3. Media and Device Utilities

- Camera capture functionality.
- Image selection, editing, and cropping.
- Voice recording.
- Ringtone-related functionality.
- Bluetooth-related screen and functionality.

### 4. Maps

- Map interface using OpenStreetMap.
- Map integration through OSMDroid.

### 5. Database Management

- Local SQLite database.
- Room persistence library.
- Database entities and data access objects.
- Local storage for application-related records.

## Screenshots and Diagrams

This repository includes visual documentation of the application's user interface, database design, system architecture, and application workflows.

### Application Screenshots

The application screenshots demonstrate the user interface, navigation, and implemented functionality of the Android application.

Browse the [Application Screenshots](docs/screenshots/) folder.

### System Diagrams

The project includes diagrams illustrating the database schema, system architecture, application workflows, and functional modules.

Browse the [System Diagrams](docs/diagrams/) folder.

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Development Environment | Android Studio |
| Android Gradle Plugin | 9.2.1 |
| Compile SDK | 35 |
| Minimum SDK | 24 |
| Target SDK | 35 |
| Java Compatibility | Java 17 |
| Local Database | Room / SQLite |
| UI Framework | AndroidX AppCompat |
| UI Components | Material Components |
| Layout System | ConstraintLayout |
| Camera | CameraX |
| Maps | OSMDroid / OpenStreetMap |
| Networking | OkHttp |
| Email | Android JavaMail Library |

## Requirements

To open, build, and run the project, you will need:

- Android Studio with Android SDK Platform 35 installed.
- JDK 17.
- An internet connection for the initial Gradle dependency synchronization.
- An Android emulator or a physical Android device.

Some features require suitable device hardware or services, including a camera, microphone, telephony, Bluetooth, or SMS capability.

## Getting Started

### 1. Clone the Repository

Open a terminal and execute:

```bash
git clone https://github.com/abheethakumara98-del/Android-Communication-Utility.git
```

### 2. Open the Project

1. Launch Android Studio.
2. Select **Open**.
3. Navigate to the cloned `Android-Communication-Utility` folder.
4. Select the folder containing `settings.gradle`.
5. Allow Android Studio to synchronize the Gradle project.
6. Install any missing Android SDK components if requested.

### 3. Run the Application

1. Create or select an Android emulator, or connect a physical Android device with USB debugging enabled.
2. Select the application run configuration.
3. Click **Run** in Android Studio.
4. The launcher activity is `SplashActivity`.

### 4. Build Using the Command Line (Optional)

**Windows PowerShell:**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux:**

```bash
./gradlew assembleDebug
```

The debug APK is normally generated at:

```text
app/build/outputs/apk/debug/
```

Build output is excluded from version control and should not be committed.

## Permissions and Device Requirements

The Android manifest declares permissions for capabilities such as:

- Camera.
- Microphone.
- Media access.
- Location.
- Bluetooth.
- Phone calls.
- Contacts.
- SMS.
- Notifications.
- Network access.

Android may request permissions at runtime. Grant only the permissions needed for the functionality being tested.

Some operations may be restricted by Android versions, device manufacturers, SIM/carrier support, emulator limitations, or system policies.

### Safety and Privacy Considerations

- Test calling and SMS features only with your own device/account and with the consent of anyone involved.
- Avoid using real personal information in screenshots or sample records.
- Do not grant permissions unless you understand why the application needs them.

## Database

The application uses SQLite for local data storage, with Room serving as the persistence layer.

The repository also includes a database export:

**Database file:** `Database/user_database.sql`

**Database type:** SQLite

**Format:** SQL dump

The export contains table definitions and sample records relating to user information, SMS verification, call logs, user sessions, chat messages, and activity logs.

### How to Inspect the Database

You can inspect the SQL export using DB Browser for SQLite.

1. Install DB Browser for SQLite.
2. Open the application.
3. Create a new SQLite database or open an existing one.
4. Navigate to the **Execute SQL** tab.
5. Load the `user_database.sql` file.
6. Execute the SQL statements.
7. Browse the resulting tables using the **Browse Data** tab.

Alternatively, use the SQLite command-line utility:

```bash
sqlite3 user_database.db < Database/user_database.sql
```

> **Note:** The SQL export is provided for database inspection and reference. It should not be confused with the application's runtime database, which is managed through Room.

## External Services and Credentials

This repository must not contain active API keys, access tokens, email passwords, or other confidential credentials.

### AI Chat

The source includes a placeholder for the Zhipu AI credential. The AI chat feature requires a valid credential and appropriate service configuration.

### Email

Email sending requires valid mail-service configuration. Do not place personal email passwords or app passwords directly in source code.

### Security Recommendation

Credentials embedded in an Android application can potentially be extracted from its APK.

For production applications, private credentials and sensitive service requests should be managed through a secure backend.

Never commit real credentials to GitHub. If a credential has previously been exposed, revoke it with its provider even after removing it from the repository.

## Project Structure

```text
Android-Communication-Utility/
│
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── com/example/mobileappdevelopment/
│       │   │       ├── Activities and UI screens
│       │   │       ├── Room entities
│       │   │       ├── DAOs
│       │   │       ├── Database classes
│       │   │       └── Helper and validation classes
│       │   │
│       │   ├── res/
│       │   │   ├── drawable/
│       │   │   ├── layout/
│       │   │   ├── mipmap/
│       │   │   └── values/
│       │   │
│       │   └── AndroidManifest.xml
│       │
│       ├── test/
│       └── androidTest/
│
├── Database/
│   └── user_database.sql
│
├── docs/
│   ├── diagrams/
│   │   └── System and database diagrams
│   │
│   └── screenshots/
│       └── Application interface screenshots
│
├── gradle/
├── .gitignore
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle
```

## Data and Privacy

The application uses Room and SQLite for local application data.

When testing the application:

- Use test data instead of real personal records.
- Do not commit database files containing private information.
- Do not upload call logs, messages, phone numbers, profile photos, or personal credentials.
- Keep API keys, access tokens, and other secrets outside the repository.

## Known Limitations

- External AI and email integrations require valid configuration.
- Device-specific features may behave differently on emulators and physical devices.
- Runtime permission behavior varies across Android versions.
- Some communication functions depend on device and carrier capabilities.
- The project may require additional testing, refactoring, and security improvements before production use.

## Author

**Abheetha Isuru**

This repository is maintained as part of an academic software development project and learning portfolio.

## License

No license has been added to this repository.

Unless a license is added, the code remains under its default copyright terms. Others do not automatically receive permission to reuse, modify, or distribute it.