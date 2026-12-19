# Mobile Communication & Utility App

A native Android application developed in Java as an academic mobile application development project. The application brings together account management, communication tools, media utilities, mapping, and support features in one Android application.

**Project status:** Academic / learning project. Some features depend on device hardware, runtime permissions, network access, or external service configuration. This repository is not presented as a production-ready application.

---

## Contents

1. [Overview](#overview)
2. [Features](#features)
3. [System Diagrams and Documentation](#system-diagrams-and-documentation)
4. [Application Screenshots](#application-screenshots)
5. [Technology Stack](#technology-stack)
6. [Requirements](#requirements)
7. [Getting Started](#getting-started)
8. [Permissions and Device Requirements](#permissions-and-device-requirements)
9. [Database](#database)
10. [External Services and Credentials](#external-services-and-credentials)
11. [Project Structure](#project-structure)
12. [Data and Privacy](#data-and-privacy)
13. [Known Limitations](#known-limitations)
14. [Author](#author)
15. [License](#license)

---

## Overview

The application is built using the Android SDK and Java. It demonstrates several common Android development concepts, including:

- Android activities and application navigation.
- User registration, authentication, and profile management.
- Local data persistence using Room and SQLite.
- Runtime permission handling.
- Communication and messaging functionality.
- Camera and media access.
- Integration with Android device capabilities.
- External service integration.

The application ID is:

`com.example.mobileappdevelopment`

---

## Features

The application includes the following functional modules.

### 1. Account and Profile Management

- User registration.
- User login and authentication.
- User profile viewing and editing.
- Profile picture selection and validation.
- Input validation and error handling.
- Local user and session data management.

### 2. Communication

- Phone-call interface.
- Incoming and outgoing call functionality.
- Call history management.
- SMS-related screens and verification workflow.
- Email composition functionality.
- In-app live chat.
- Support chat.
- AI chat interface.

### 3. Media and Device Utilities

- Camera capture functionality.
- Image selection and cropping.
- Image editing.
- Voice recording.
- Ringtone-related functionality.
- Bluetooth-related functionality.

### 4. Maps

- Map interface using OpenStreetMap.
- OSMDroid integration.
- Location-related functionality.

### 5. Database Management

- Local database storage.
- Room persistence library.
- SQLite database.
- User information management.
- SMS verification records.
- Call logs.
- User sessions.
- Chat messages.
- Activity logs.

---

## System Diagrams and Documentation

The project includes system diagrams and flowcharts to illustrate the application's architecture, database structure, and major functional workflows.

All diagrams are available in:

`docs/diagrams/`

### Available Diagrams

| No. | Diagram |
|---|---|
| 01 | Database Diagram |
| 02 | System Architecture |
| 03 | Signup Module Flowchart |
| 04 | User Login Module |
| 05 | Camera Functionality |
| 06 | SMS Verification Flowchart |
| 07 | Phone Call Module Flowchart |
| 08 | Live Chat System Flowchart |
| 09 | AI Chat Module Flowchart |
| 10 | Data Flow Diagram |

The original editable draw.io diagram is also included in the diagrams directory.

**Browse all diagrams:** [docs/diagrams](docs/diagrams/)

---

## Application Screenshots

The repository includes screenshots documenting the application's user interface, database tables, input validation, and functional modules.

All screenshots are available in:

`docs/screenshots/`

### 1. Database and Data Management

| No. | Screenshot |
|---|---|
| 01 | User Table |
| 02 | SMS Table |
| 03 | Call Logs Table |
| 04 | Activity Logs Table |
| 05 | Chat Message Table |
| 06 | Live Chat Table |
| 07 | User Session Table |
| 08 | Database Browser |

### 2. Input Validation and Registration

| No. | Screenshot |
|---|---|
| 09 | Input Validation |
| 10 | Full Name Validation |
| 11 | Number Validation |
| 12 | Profile Picture Validation |
| 13 | Password Validation |
| 14 | Password Confirmation |
| 15 | Password Match |
| 16 | Successful Registration |

### 3. Login and SMS Verification

| No. | Screenshot |
|---|---|
| 17 | Login with Empty Fields |
| 19 | Unregistered Login |
| 20 | Invalid Password |
| 21 | SMS Verification |
| 22 | Invalid SMS Code |
| 23 | New Verification Code |

### 4. Main Interface and Navigation

| No. | Screenshot |
|---|---|
| 24 | Home Screen |
| 25 | Navigation Bar |
| 38 | Drawer Menu Icons |

### 5. Phone and Call Management

| No. | Screenshot |
|---|---|
| 26 | Call Interface |
| 27 | Incoming Call |
| 28 | Call Answered |
| 29 | Making a Call |
| 30 | Making a Call Interface |
| 31 | Call History |
| 32 | Received Call History |
| 33 | Outgoing Call History |
| 34 | Missed Call History |

### 6. Chat and AI Communication

| No. | Screenshot |
|---|---|
| 35 | Support Chat |
| 36 | Support Chat Interface |
| 37 | AI Chat |
| 38 | AI Chat Interface |

**Browse all application screenshots:** [docs/screenshots](docs/screenshots/)

---

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| IDE | Android Studio |
| Android Gradle Plugin | 9.2.1 |
| Compile SDK | 35 |
| Minimum SDK | 24 |
| Target SDK | 35 |
| Java Compatibility | Java 17 |
| Local Database | Room and SQLite |
| UI Framework | AndroidX AppCompat |
| UI Components | Material Components |
| Layout System | ConstraintLayout |
| Camera | CameraX |
| Maps | OSMDroid / OpenStreetMap |
| Networking | OkHttp |
| Email | Android JavaMail Library |
| Version Control | Git |
| Repository Hosting | GitHub |

---

## Requirements

To open and build the project, you will need:

- Android Studio with Android SDK Platform 35 installed.
- JDK 17.
- An internet connection for the initial Gradle synchronization.
- An Android emulator or physical Android device.
- Git (for cloning the repository).

Some features require a physical device with suitable hardware or services, such as a camera, microphone, telephony, Bluetooth, or SMS capability.

---

## Getting Started

### 1. Clone the Repository

Open a terminal and execute:

```bash
git clone https://github.com/abheethakumara98-del/Android-Communication-Utility.git
```

### 2. Open the Project

1. Launch Android Studio.
2. Select **Open**.
3. Choose the cloned `Android-Communication-Utility` folder.
4. Allow Android Studio to synchronize the Gradle project.
5. Install any missing Android SDK components if requested.

### 3. Run the Application

1. Create or select an Android emulator, or connect an Android device.
2. Enable USB debugging if using a physical device.
3. Select the application run configuration.
4. Click **Run**.

The launcher activity is:

`SplashActivity`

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

---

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

Android may request permissions at runtime.

Grant only the permissions required for the feature being tested.

Some operations may be restricted by Android version, device manufacturer, SIM/carrier support, emulator limitations, or system policies.

### Safety and Privacy

- Test calling and SMS features only with your own device/account and with the consent of anyone involved.
- Avoid using real personal information in screenshots or sample records.
- Do not grant permissions unless you understand why the application requires them.

---

## Database

The project uses SQLite for local data storage, with Room serving as the database persistence layer within the Android application.

The repository also includes an SQL database export:

`Database/user_database.sql`

### Database Information

| Property | Description |
|---|---|
| Database Type | SQLite |
| File Format | SQL Dump |
| File Name | user_database.sql |
| Location | Database/ |
| Purpose | Database inspection and reference |

The SQL file contains table definitions and sample records relating to:

- User information.
- SMS verification.
- Call logs.
- User sessions.
- Chat messages.
- Activity logs.

### How to Inspect the Database

Using DB Browser for SQLite:

1. Install DB Browser for SQLite.
2. Open the application.
3. Create a new SQLite database or open an existing database.
4. Select the **Execute SQL** tab.
5. Load the `user_database.sql` file.
6. Execute the SQL statements.
7. Browse the resulting tables using the **Browse Data** tab.

Alternatively, execute the SQL file using the SQLite command-line utility:

```bash
sqlite3 user_database.db < Database/user_database.sql
```

**Note:** The SQL file is provided for database inspection and reference. It should not be confused with the application's runtime database, which is managed through Room.

---

## External Services and Credentials

This repository must not contain active API keys, access tokens, email passwords, or other secrets.

### AI Chat

The source includes a placeholder for the Zhipu AI credential.

The AI chat feature will not connect until a valid credential is configured.

### Email

Email sending requires valid mail-service configuration.

Do not place a personal email password or app password directly in the source code.

### Production Security

Credentials embedded in an Android application can be extracted from the APK.

For a production application, requests requiring private credentials should be handled through a backend service, with secrets stored securely on the server.

Never commit real credentials to GitHub.

If a key was previously exposed, revoke it with its provider even after removing it from the repository.

---

## Project Structure

The repository is organized as follows:

```text
Android-Communication-Utility/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/example/mobileappdevelopment/
│   │   │   │       ├── activities and UI screens
│   │   │   │       ├── Room entities and DAOs
│   │   │   │       ├── database classes
│   │   │   │       └── validation and helper classes
│   │   │   │
│   │   │   ├── res/
│   │   │   │   ├── drawable/
│   │   │   │   ├── layout/
│   │   │   │   ├── mipmap/
│   │   │   │   └── values/
│   │   │   │
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/
│   │   └── androidTest/
│   │
│   └── build.gradle
│
├── Database/
│   └── user_database.sql
│
├── docs/
│   ├── diagrams/
│   │   ├── 01. DATABASE Diagram.png
│   │   ├── 02. SYSTEM ARCHITECTURE.png
│   │   ├── 03. SIGNUP MODULE FLOWCHART .png
│   │   ├── 04. User Login Module.png
│   │   ├── 05. Camera Functionality.png
│   │   ├── 06. SMS VERIFICATION FLOWCHART.png
│   │   ├── 07. PHONE CALL MODULE FLOWCHART.png
│   │   ├── 08. LIVE CHAT SYSTEM FLOWCHART.png
│   │   ├── 09. AI CHAT MODULE FLOWCHART.png
│   │   ├── 10. DATA FLOW DIAGRAM.png
│   │   └── Untitled Diagram.drawio
│   │
│   └── screenshots/
│       ├── 01. User Table.png
│       ├── 02. SMS table.png
│       ├── 03. call logs table.png
│       ├── 04. activity logs table.png
│       ├── 05. chatmesage table.png
│       ├── 06. live chat tabl.png
│       ├── 07. user session table.png
│       ├── 08. DB.png
│       ├── 09. input validation.png
│       ├── 10. full namr validation.png
│       ├── 11. number validation.png
│       ├── 12. profile picture validation.png
│       ├── 13. password.png
│       ├── 14. password 2.png
│       ├── 14. password match.png
│       ├── 15. success creat.png
│       ├── 16. login empty validation.png
│       ├── 17. unregistered login.png
│       ├── 19. invalid password.png
│       ├── 20. verification sms.png
│       ├── 21. invalid sms code.png
│       ├── 22. new code.png
│       ├── 23. Home screen.png
│       ├── 24. nav bar.png
│       ├── 25. call interface.png
│       ├── 26. Incoming Call.png
│       ├── 27. Call Answered.png
│       ├── 28. Call_Making_a_Call.png
│       ├── 29. Making a call.png
│       ├── 30. call history.png
│       ├── 31. call received history.png
│       ├── 32. call outgoing history.png
│       ├── 33. call missed history.png
│       ├── 34. support chat.png
│       ├── 35. support chat.png
│       ├── 36. AI Chat.png
│       ├── 37. AI Chat 2.png
│       └── 38. Drawer menu icons.png
│
├── gradle/
├── .gitattributes
├── .gitignore
├── README.md
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle
```

**Note:** The directory structure above is a documentation overview. Actual source files and filenames should be checked against the repository.

---

## Data and Privacy

The application uses Room/SQLite for local application data.

The local runtime database and machine-specific configuration are not included in this repository.

When testing the application:

- Use test data instead of real personal records.
- Do not commit database files containing private information.
- Do not upload call logs, messages, phone numbers, or profile photographs.
- Keep API keys, access tokens, and other secrets outside the repository.

---

## Known Limitations

- External AI and email integrations require valid configuration.
- Device-specific features may behave differently on emulators and physical devices.
- Runtime permission behavior varies across Android versions.
- Some communication functions depend on device and carrier capabilities.
- External services require appropriate configuration and network connectivity.
- The project may require additional testing, refactoring, and security improvements before production use.

---

## Author

**Abheetha Isuru**

This repository is maintained by the author as part of an academic software development project and learning portfolio.

---

## License

No license has been added to this repository.

Unless a license is added, the code remains under its default copyright terms. Others do not automatically receive permission to reuse, modify, or distribute it.
