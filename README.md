# SEWU DATA

**Market Operational Management Android Application**

SEWU DATA is an Android application designed to support market operational management, particularly for trader administration, transaction recording, attendance tracking, statistics, and financial reporting.

Built with modern Android development technologies, the application focuses on structured data management, a consistent user interface, and reliable local data persistence.

\<p align="center">
&#x20; \<img src="app/src/main/res/drawable-nodpi/sewu_app_icon.webp" width="110" alt="SEWU DATA App Icon" />
\</p>

## Key Features

- **Dashboard** — Overview of market operational information.
- **Trader Management** — Manage trader records and information.
- **Transaction Recording** — Record weekly trader transactions.
- **Attendance Management** — Track trader attendance records.
- **Transaction History** — Review previously recorded transactions.
- **Statistics** — Present operational and financial data.
- **Reports** — Generate and export operational reports.
- **Local Database** — Store application data locally using Room Database.

## Technology Stack

| Technology        | Purpose                      |
| ----------------- | ---------------------------- |
| Kotlin            | Primary programming language |
| Jetpack Compose   | Native Android UI            |
| MVVM              | Application architecture     |
| Room Database     | Local data persistence       |
| Kotlin Coroutines | Asynchronous operations      |
| Gradle Kotlin DSL | Build configuration          |

## Architecture

The application uses the Model-View-ViewModel (MVVM) architectural pattern.

```text
SEWU_DATA
│
├── UI Layer
│   ├── Screens
│   ├── Components
│   └── Navigation
│
├── ViewModel Layer
│   └── State Management
│
└── Data Layer
    ├── Repository
    ├── DAO
    ├── Entities
    └── Room Database
```

This structure separates the user interface, application logic, and data management to improve maintainability.

## Project Structure

```text
SEWU_DATA/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/sewu_data/
│       │   │   ├── data/
│       │   │   └── ui/
│       │   ├── res/
│       │   └── AndroidManifest.xml
│       └── test/
├── design/
├── docs/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Getting Started

### Requirements

- Android Studio
- Android SDK API 37
- JDK compatible with the project's Gradle configuration
- Android Emulator or physical Android device

### Installation

1. Clone the repository:

```bash
git clone https://github.com/Fikricakra/SEWU_DATA.git
```

2. Open the project in Android Studio.

3. Wait for Gradle Sync to complete.

4. Select an emulator or connected Android device.

5. Run the `app` configuration.

## Documentation

Additional project documentation is available in the `docs/` directory.

- [Application Documentation](docs/DOCUMENTATION.md)
- [Historical Data Import Guide](docs/IMPORT_DATA.md)
- [Design System](docs/DESIGN_SYSTEM.md)
- [Development History](docs/DEVELOPMENT_HISTORY.md)
- [Changelog](CHANGELOG.md)

## Data Privacy

This repository is intended for portfolio and educational purposes.

- Application data is stored locally using Room Database.
- Real operational datasets and private community records are excluded from this public repository.
- Signing keys, passwords, tokens, and other sensitive configuration files must not be committed.
- The original historical dataset is not distributed with this repository.

## Version Information

| Item                | Value                          |
| ------------------- | ------------------------------ |
| Application Version | 2.0.4                          |
| Version Code        | 7                              |
| Application ID      | `com.example.sewu_data.batch2` |
| Minimum SDK         | API 24                         |
| Target SDK          | API 37                         |
| Repository          | Public                         |

## Author

**Fikri Cakra**

Android Application Development Portfolio

GitHub: [@Fikricakra](https://github.com/Fikricakra)

---

\<p align="center">   \<b>SEWU DATA — Market Operational Management Application\</b>   \<br />   Built with Kotlin and Jetpack Compose. \</p>
