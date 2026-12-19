# Mobile Communication & Utility App

A native Android application developed in Java as an academic mobile application development project. The app brings together account and profile screens, communication tools, media utilities, and support features in one Android application.

> **Project status:** Academic / learning project. Some features depend on device hardware, runtime permissions, network access, or external service configuration. This repository is not presented as a production-ready application.

## Contents

- [Overview](#overview)
- [Features](#features)
- [Technology stack](#technology-stack)
- [Requirements](#requirements)
- [Getting started](#getting-started)
- [Permissions and device requirements](#permissions-and-device-requirements)
- [External services and credentials](#external-services-and-credentials)
- [Project structure](#project-structure)
- [Data and privacy](#data-and-privacy)
- [Known limitations](#known-limitations)
- [Author](#author)
- [License](#license)

## Overview

The application is built with the Android SDK and Java. Its screens demonstrate several common Android development concepts, including activities and navigation, local data persistence, runtime permission handling, media access, and integration with Android device capabilities.

The application ID is `com.example.mobileappdevelopment`.

## Features

The source project includes screens and implementation for the following areas:

### Account and profile
- Login and registration flow
- User profile viewing and editing
- Local user/session data management
- Input validation helpers

### Communication
- Phone-call interface and call-history functionality
- SMS-related screens and verification workflow
- Email composition functionality
- In-app chat and support-chat screens
- AI chat screen

### Media and device utilities
- Camera capture
- Image selection, editing, and cropping
- Voice recording
- Ringtone-related functionality
- Bluetooth-related screen and functionality

### Maps
- Map screen using OpenStreetMap through OSMDroid

### Database

The project uses SQLite for local data storage, with Room serving as the database persistence layer within the Android application.

The repository includes a `Database/user_database.sql` file containing an SQL database export.

**Database file information:**
- **File:** `user_database.sql`
- **Database type:** SQLite
- **Format:** SQL dump
- **Contents:** Table definitions and sample records, including user information, SMS verification, call logs, user sessions, chat messages, and activity logs.

**How to inspect the database:**

1. Install DB Browser for SQLite.
2. Open DB Browser.
3. Create a new SQLite database or open an existing database.
4. Select the Execute SQL tab.
5. Load the `user_database.sql` file.
6. Execute the SQL statements.
7. Browse the resulting tables using the Browse Data tab.

Alternatively, the SQL file can be executed using the SQLite command-line utility:

```bash
sqlite3 user_database.db < Database/user_database.sql
```

**Note:** The SQL file is provided for database inspection and reference. It should not be confused with the application's runtime database, which is managed through Room.

The presence of a feature in the source code does not guarantee that it will work on every emulator or device. See [Permissions and device requirements](#permissions-and-device-requirements).

## Technology stack

- **Language:** Java
- **IDE:** Android Studio
- **Android Gradle Plugin:** 9.2.1 (as configured in the project)
- **Compile SDK:** 35
- **Minimum SDK:** 24
- **Target SDK:** 35
- **Java compatibility:** Java 17
- **Local database:** Room with SQLite
- **UI:** AndroidX AppCompat, Material Components, ConstraintLayout
- **Camera:** CameraX
- **Maps:** OSMDroid / OpenStreetMap
- **Networking:** OkHttp
- **Email:** Android JavaMail library

## Requirements

To open and build the project, you will need:

1. Android Studio with Android SDK Platform 35 installed.
2. JDK 17.
3. An internet connection for the first Gradle sync so dependencies can be downloaded.
4. An Android emulator or a physical Android device for running and testing the application.

Some features require a physical device with suitable hardware or services, such as a camera, microphone, telephony, Bluetooth, or SMS capability.

## Getting started

### 1. Clone the repository

```bash
git clone https://github.com/YOUR-GITHUB-USERNAME/Android-Communication-Utility.git
```

Replace `YOUR-GITHUB-USERNAME` with your GitHub username.

### 2. Open the project

1. Launch Android Studio.
2. Select **Open**.
3. Choose the cloned project folder (the folder containing `settings.gradle`).
4. Allow Android Studio to sync the Gradle project.
5. If Android Studio requests an SDK component, install the required Android SDK Platform 35 and build tools.

### 3. Run the application

1. Create or select an Android emulator, or connect an Android device with USB debugging enabled.
2. Select the `app` run configuration.
3. Click **Run**.

The launcher activity is `SplashActivity`.

### Optional: Build from the command line

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

On macOS or Linux:

```bash
./gradlew assembleDebug
```

The debug APK is normally generated under:

```text
app/build/outputs/apk/debug/
```

Build output is excluded from version control and should not be committed.

## Permissions and device requirements

The Android manifest declares permissions for capabilities such as camera, microphone, media access, location, Bluetooth, phone calls, contacts, SMS, notifications, and network access.

Android may ask for permissions at runtime. Grant only the permissions needed for the feature you are testing. Some operations may be restricted by Android version, device manufacturer, SIM/carrier support, emulator limitations, or system policy.

For safety and privacy:
- Test calling and SMS features only with your own device/account and with the consent of anyone involved.
- Avoid using real personal information in screenshots, test records, or sample data.
- Do not grant permissions unless you understand why the app needs them.

## External services and credentials

This repository must not contain active API keys, access tokens, email passwords, or other secrets.

- **AI chat:** The source includes a placeholder for the Zhipu AI credential. The AI chat feature will not connect until a valid credential is configured.
- **Email:** Email sending requires valid mail-service configuration. Do not place a personal email password or app password directly in source code.
- **Production security:** Credentials embedded in an Android application can be extracted from the APK. For a production app, move requests requiring private credentials to a backend service and keep secrets on the server.

Never commit a real credential to GitHub. If a key was previously exposed, revoke it with its provider even after removing it from the repository.

## Project structure

```text
.
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/mobileappdevelopment/
│   │   │   │   ├── activities and UI screens
│   │   │   │   ├── Room entities, DAOs, and database classes
│   │   │   │   └── validation and helper classes
│   │   │   ├── res/
│   │   │   │   ├── drawable/
│   │   │   │   ├── layout/
│   │   │   │   ├── mipmap/
│   │   │   │   └── values/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle
├── gradle/
├── gradlew
├── gradlew.bat
├── build.gradle
├── gradle.properties
├── settings.gradle
├── .gitignore
└── README.md
```

## Data and privacy

The app uses Room/SQLite for local application data. The local database file and machine-specific configuration are not included in this repository.

When testing the application, use test data rather than real personal records. Do not commit database files, call logs, messages, phone numbers, profile photos, credentials, or other private information.

## Known limitations

- External AI and email integrations require valid configuration.
- Device-specific features may behave differently on emulators and physical devices.
- Runtime permission behavior varies across Android versions.
- This is an academic project and may require further testing, refactoring, and security improvements before any production use.

## Author

**Abheetha Isuru**

This repository is maintained by the author as part of a software development learning portfolio.

## License

No license has been added yet. Unless a license is added, the code remains under the default copyright terms and others do not automatically receive permission to reuse, modify, or distribute it.
