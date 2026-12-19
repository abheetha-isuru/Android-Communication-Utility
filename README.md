# Android Communication Utility

A Java-based native Android application developed as an academic mobile application development project. It brings together account management, communication tools, media utilities, mapping, and support features in one Android application.

**Project Type:** Academic Project / Educational Learning Resource

This repository is publicly shared to help students, beginner Android developers, and software development enthusiasts explore practical Android application development using Java.

---

## Table of Contents

- [Overview](#overview)
- [Project Objectives](#project-objectives)
- [Features](#features)
- [System Diagrams and Documentation](#system-diagrams-and-documentation)
- [Visual Project Gallery](#visual-project-gallery)
- [Technology Stack](#technology-stack)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
- [Permissions and Device Requirements](#permissions-and-device-requirements)
- [Database](#database)
- [External Services and Credentials](#external-services-and-credentials)
- [Project Structure](#project-structure)
- [Data and Privacy](#data-and-privacy)
- [Known Limitations](#known-limitations)
- [Educational Use and Contributions](#educational-use-and-contributions)
- [Author](#author)
- [License](#license)

---

## Overview

Android Communication Utility is a native Android application developed using Java as part of an academic mobile application development project.

The application combines account management, communication tools, media utilities, mapping, and support features into a single Android application.

This repository is publicly shared as an **educational resource for students, beginner Android developers, and anyone interested in learning Android application development**.

The project demonstrates practical implementations of various Android development concepts, including:

- Android activities, layouts, and application navigation.
- User registration, authentication, and profile management.
- Local database management using Room and SQLite.
- Runtime permissions and Android device capabilities.
- Camera, media, and audio functionality.
- Phone calls and SMS-related workflows.
- Live chat and AI chat interfaces.
- Integration with external services and libraries.
- Application architecture and database design.

Students can explore the source code, examine the system diagrams, understand the implementation of different Android components, and use the project as a reference for their own learning and development.

**Application ID:**

`com.example.mobileappdevelopment`

---

## Project Objectives

The main objectives of this project are:

1. Develop a multifunctional Android application using Java.
2. Demonstrate practical Android application development concepts.
3. Implement user authentication and local data management.
4. Integrate communication and device-related functionalities.
5. Explore Android runtime permissions and hardware capabilities.
6. Apply database design and application architecture principles.
7. Provide an educational reference for students learning Android development.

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

The project includes system diagrams and flowcharts illustrating the application's architecture, database structure, data flow, and major functional workflows.

All diagrams are available in:

[`docs/diagrams/`](docs/diagrams/)

### Available System Diagrams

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

**Browse:** [All System Diagrams](docs/diagrams/)

---

## Visual Project Gallery

This section showcases the database design, system architecture, application interface, and major functionalities implemented in the project.

### 1. Database and System Architecture

The project documentation includes:

- Database Schema Diagram.
- System Architecture Diagram.
- Data Flow Diagram.

[Browse Database and Architecture Diagrams](docs/diagrams/)

### 2. Functional System Flowcharts

The following flowcharts document the application's main functional workflows:

- User Registration Workflow.
- User Login Workflow.
- Camera Functionality.
- SMS Verification Workflow.
- Phone Call Module.
- Live Chat System.
- AI Chat Module.

[Browse Functional Flowcharts](docs/diagrams/)

### 3. Database and Data Management Screenshots

Screenshots demonstrating the database tables and local data management.

[Browse Database Screenshots](docs/screenshots/)

### 4. Registration and Input Validation

Screenshots demonstrating the registration process and validation mechanisms.

[Browse Registration and Validation Screenshots](docs/screenshots/)

### 5. Login and SMS Verification

Screenshots demonstrating login functionality and SMS verification workflows.

[Browse Login and Verification Screenshots](docs/screenshots/)

### 6. Main Application Interface and Navigation

Screenshots showcasing the application's main interface and navigation.

[Browse Main Interface Screenshots](docs/screenshots/)

### 7. Phone and Call Management

Screenshots demonstrating the phone interface, incoming and outgoing calls, and call history.

[Browse Phone and Call Management Screenshots](docs/screenshots/)

### 8. Support Chat and AI Communication

Screenshots showcasing support chat and AI communication interfaces.

[Browse Chat and AI Screenshots](docs/screenshots/)

### Complete Documentation

- [All System Diagrams](docs/diagrams/)
- [All Application Screenshots](docs/screenshots/)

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

Install the following software before opening and building the project:

- Android Studio with Android SDK Platform 35 installed.
- JDK 17.
- An internet connection for the initial Gradle synchronization.
- An Android emulator or physical Android device.
- Git for cloning the repository.

Some features require a physical device with suitable hardware or services, such as a camera, microphone, telephony, Bluetooth, or SMS capability.

---

## Getting Started

Follow these instructions to download, open, and run the application.

### 1. Clone the Repository

Open a terminal and execute:

```bash
git clone https://github.com/abheetha-isuru/Android-Communication-Utility.git
```

Navigate to the project directory:

```bash
cd Android-Communication-Utility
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

```text
Database/user_database.sql
```

### Database Information

| Property | Description |
|---|---|
| Database Type | SQLite |
| File Format | SQL Dump |
| File Name | `user_database.sql` |
| Location | `Database/` |
| Purpose | Database inspection and reference |

The SQL file contains table definitions and sample records relating to:

- User information.
- SMS verification.
- Call logs.
- User sessions.
- Chat messages.
- Activity logs.

### How to Inspect the Database

**Using DB Browser for SQLite:**

1. Install DB Browser for SQLite.
2. Open the application.
3. Create a new SQLite database or open an existing database.
4. Select the **Execute SQL** tab.
5. Load the `Database/user_database.sql` file.
6. Execute the SQL statements.
7. Browse the resulting tables using the **Browse Data** tab.

Alternatively, execute the SQL file using the SQLite command-line utility:

```bash
sqlite3 user_database.db < Database/user_database.sql
```

**Note:** The SQL file is provided for database inspection and reference. It should not be confused with the application's runtime database, which is managed through Room.

---

## External Services and Credentials

This repository must not contain active API keys, access tokens, email passwords, or other private credentials.

### AI Chat

The source includes a placeholder for the Zhipu AI credential.

The AI chat feature will not connect until a valid credential is configured.

Do not commit a real API key to the repository.

### Email

Email sending requires valid mail-service configuration.

Do not place a personal email password or app password directly in the source code.

Use the appropriate credentials and configuration method for the email service.

### Production Security

Credentials embedded in an Android application can be extracted from the APK.

For a production application, requests requiring private credentials should be handled through a backend service, with secrets stored securely on the server.

**Never commit real credentials to GitHub.**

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
│       └── Application and database screenshots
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

## Educational Use and Contributions

This project is publicly shared to support students, beginner Android developers, and software development enthusiasts who want to learn Android application development using Java.

You are welcome to:

- Explore and study the source code.
- Learn how different Android components and features are implemented.
- Examine the database design, system architecture, and flowcharts.
- Use the project as a reference for academic learning and personal development.
- Modify and adapt the code for educational and personal projects.
- Experiment with the application and implement additional features.
- Improve the implementation and suggest new ideas.
- Share feedback and contribute to the project.

### Learning and Academic Integrity

This repository is intended as a learning resource. Students should understand the code they use, develop their own technical skills, and follow their university or institution's academic integrity requirements.

Students are encouraged to use this project to understand concepts and implementation approaches rather than submitting someone else's work as their own.

If you use or adapt this project, please consider acknowledging the original repository:

[Android Communication Utility – GitHub](https://github.com/abheetha-isuru/Android-Communication-Utility)

Suggestions, improvements, and educational contributions are welcome.

---

## Author

**Abheetha Isuru**

GitHub: [@abheetha-isuru](https://github.com/abheetha-isuru)

This repository is maintained by the author as part of an academic software development project and learning portfolio.

---

## License

This project is licensed under the **MIT License**.

You are free to use, copy, modify, merge, publish, distribute, sublicense, and share this software, including for educational, academic, and personal projects, subject to the conditions of the MIT License.

The original copyright notice and license text must be included in copies or substantial portions of the software.

See the [LICENSE](LICENSE) file for the complete license terms.

---

**Thank you for visiting this repository!**

I hope this project helps students and developers learn, experiment, improve their programming skills, and build their own Android applications.