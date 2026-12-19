# Mobile Communication & Utility App

A native Android application developed in Java as an academic mobile application development project. The application brings together account management, communication tools, media utilities, mapping, and support features in one Android application.

> **Project Status:** Academic / Learning Project. Some features depend on device hardware, runtime permissions, network access, or external service configuration. This repository is not presented as a production-ready application.

---

## Contents

1. [Overview](#overview)
2. [Features](#features)
3. [System Diagrams and Documentation](#system-diagrams-and-documentation)
4. [Visual Project Gallery](#visual-project-gallery)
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

**Application ID:**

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

The project includes system diagrams and flowcharts illustrating the application's architecture, database structure, data flow, and major functional workflows.

All diagrams are available in:

`docs/diagrams/`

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

**Database Schema Diagram**

![Database Diagram](docs/diagrams/01.%20DATABASE%20Diagram.png)

**System Architecture Diagram**

![System Architecture](docs/diagrams/02.%20SYSTEM%20ARCHITECTURE.png)

**Data Flow Diagram**

![Data Flow Diagram](docs/diagrams/10.%20DATA%20FLOW%20DIAGRAM.png)

### 2. Functional System Flowcharts

**User Registration Workflow**

![Signup Flowchart](docs/diagrams/03.%20SIGNUP%20MODULE%20FLOWCHART%20.png)

**User Login Workflow**

![Login Flowchart](docs/diagrams/04.%20User%20Login%20Module.png)

**Camera Functionality**

![Camera Functionality](docs/diagrams/05.%20Camera%20Functionality.png)

**SMS Verification Workflow**

![SMS Verification](docs/diagrams/06.%20SMS%20VERIFICATION%20FLOWCHART.png)

**Phone Call Module**

![Phone Call Module](docs/diagrams/07.%20PHONE%20CALL%20MODULE%20FLOWCHART.png)

**Live Chat System**

![Live Chat System](docs/diagrams/08.%20LIVE%20CHAT%20SYSTEM%20FLOWCHART.png)

**AI Chat Module**

![AI Chat Module](docs/diagrams/09.%20AI%20CHAT%20MODULE%20FLOWCHART.png)

---

### 3. Database and Data Management Screenshots

The following screenshots demonstrate the database tables and local data management.

<details>
<summary><strong>View Database Screenshots</strong></summary>

**01. User Table**

![User Table](docs/screenshots/01.%20User%20Table.png)

**02. SMS Table**

![SMS Table](docs/screenshots/02.%20SMS%20table.png)

**03. Call Logs Table**

![Call Logs Table](docs/screenshots/03.%20call%20logs%20table.png)

**04. Activity Logs Table**

![Activity Logs Table](docs/screenshots/04.%20activity%20logs%20table.png)

**05. Chat Message Table**

![Chat Message Table](docs/screenshots/05.%20chatmesage%20table.png)

**06. Live Chat Table**

![Live Chat Table](docs/screenshots/06.%20live%20chat%20tabl.png)

**07. User Session Table**

![User Session Table](docs/screenshots/07.%20user%20session%20table.png)

**08. Database Browser**

![Database Browser](docs/screenshots/08.%20DB.png)

</details>

### 4. Registration and Input Validation

These screenshots demonstrate the registration process and validation mechanisms.

<details>
<summary><strong>View Registration and Validation Screenshots</strong></summary>

**09. Input Validation**

![Input Validation](docs/screenshots/09.%20input%20validation.png)

**10. Full Name Validation**

![Full Name Validation](docs/screenshots/10.%20full%20namr%20validation.png)

**11. Number Validation**

![Number Validation](docs/screenshots/11.%20number%20validation.png)

**12. Profile Picture Validation**

![Profile Picture Validation](docs/screenshots/12.%20profile%20picture%20validation.png)

**13. Password Validation**

![Password Validation](docs/screenshots/13.%20password.png)

**14. Password Confirmation**

![Password Confirmation](docs/screenshots/14.%20password%202.png)

**14. Password Matching**

![Password Matching](docs/screenshots/14.%20password%20match.png)

**15. Successful Registration**

![Successful Registration](docs/screenshots/15.%20success%20creat.png)

</details>

### 5. Login and SMS Verification

<details>
<summary><strong>View Login and Verification Screenshots</strong></summary>

**16. Login Empty Field Validation**

![Login Empty Validation](docs/screenshots/16.%20login%20empty%20validation.png)

**17. Unregistered Login**

![Unregistered Login](docs/screenshots/17.%20unregistered%20login.png)

**19. Invalid Password**

![Invalid Password](docs/screenshots/19.%20invalid%20password.png)

**20. SMS Verification**

![SMS Verification](docs/screenshots/20.%20verification%20sms.png)

**21. Invalid SMS Code**

![Invalid SMS Code](docs/screenshots/21.%20invalid%20sms%20code.png)

**22. New Verification Code**

![New Verification Code](docs/screenshots/22.%20new%20code.png)

</details>

### 6. Main Application Interface and Navigation

<details>
<summary><strong>View Main Interface Screenshots</strong></summary>

**23. Home Screen**

![Home Screen](docs/screenshots/23.%20Home%20screen.png)

**24. Navigation Bar**

![Navigation Bar](docs/screenshots/24.%20nav%20bar.png)

**38. Drawer Menu Icons**

![Drawer Menu Icons](docs/screenshots/38.%20Drawer%20menu%20icons.png)

</details>

### 7. Phone and Call Management

The following screenshots demonstrate the phone interface, incoming and outgoing calls, and call history.

<details>
<summary><strong>View Phone and Call Management Screenshots</strong></summary>

**25. Call Interface**

![Call Interface](docs/screenshots/25.%20call%20interface.png)

**26. Incoming Call**

![Incoming Call](docs/screenshots/26.%20Incoming%20Call.png)

**27. Call Answered**

![Call Answered](docs/screenshots/27.%20Call%20Answered.png)

**28. Call Making Interface**

![Call Making Interface](docs/screenshots/28.%20Call_Making_a_Call.png)

**29. Making a Call**

![Making a Call](docs/screenshots/29.%20Making%20a%20call.png)

**30. Call History**

![Call History](docs/screenshots/30.%20call%20history.png)

**31. Received Call History**

![Received Call History](docs/screenshots/31.%20call%20received%20history.png)

**32. Outgoing Call History**

![Outgoing Call History](docs/screenshots/32.%20call%20outgoing%20history.png)

**33. Missed Call History**

![Missed Call History](docs/screenshots/33.%20call%20missed%20history.png)

</details>

### 8. Support Chat and AI Communication

<details>
<summary><strong>View Chat and AI Screenshots</strong></summary>

**34. Support Chat**

![Support Chat](docs/screenshots/34.%20support%20chat.png)

**35. Support Chat Interface**

![Support Chat Interface](docs/screenshots/35.%20support%20chat.png)

**36. AI Chat**

![AI Chat](docs/screenshots/36.%20AI%20Chat.png)

**37. AI Chat Interface**

![AI Chat Interface](docs/screenshots/37.%20AI%20Chat%202.png)

</details>

---

**Complete Documentation:**

- [Browse all system diagrams](docs/diagrams/)
- [Browse all application screenshots](docs/screenshots/)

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
- Git for cloning the repository.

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
│       └── Application and database screenshots (38 files)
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

## Author

**Abheetha Isuru**

This repository is maintained by the author as part of an academic software development project and learning portfolio.

---

## License

No license has been added to this repository.

Unless a license is added, the code remains under its default copyright terms. Others do not automatically receive permission to reuse, modify, or distribute it.