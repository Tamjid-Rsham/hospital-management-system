# Hospital Management System

A Java-based desktop application built with JavaFX to manage common hospital operations through a graphical user interface.

The system brings together patient records, doctor information, appointments, billing, and dashboard functionality in one application.

## Screenshots

The following screenshots show the application's graphical interface.

![Hospital Management System - Screenshot 1](docs/screenshots/Screenshot%20From%202026-12-29%2009-40-30.png)

![Hospital Management System - Screenshot 2](docs/screenshots/Screenshot%20From%202026-12-29%2009-41-30.png)

![Hospital Management System - Screenshot 3](docs/screenshots/Screenshot%20From%202026-12-29%2009-42-40.png)

![Hospital Management System - Screenshot 4](docs/screenshots/Screenshot%20From%202026-12-29%2009-43-52.png)

![Hospital Management System - Screenshot 5](docs/screenshots/Screenshot%20From%202026-12-29%2009-46-14.png)

## Features

- **Patient Management** — Manage patient information and records.
- **Doctor Management** — Maintain doctor information.
- **Appointment Management** — Manage appointments and track their status.
- **Billing** — Handle hospital billing operations.
- **Dashboard** — Access the application's main dashboard.
- **Hospital News View** — Display hospital-related news.
- **Input Validation** — Validate user input to help prevent invalid data.
- **Custom Exception Handling** — Handle application-specific errors.
- **File-Based Storage** — Store application data locally.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| JavaFX 17.0.12 | Graphical user interface |
| Bash | Linux application launch script |

## Project Structure

```text
hospital-management-system/
├── HospitalManagementSystem/
│   ├── src/
│   │   └── hms/
│   │       ├── Main.java
│   │       ├── model/
│   │       ├── gui/
│   │       ├── service/
│   │       ├── data/
│   │       ├── crawler/
│   │       ├── exception/
│   │       └── util/
│   ├── run.sh
│   └── README.md
├── docs/
│   └── screenshots/
├── .gitignore
└── README.md
```

## Requirements

Before running the application, make sure you have:

- Linux operating system
- JDK 17
- JavaFX 17.0.12 Linux dependencies
- Bash shell

The application expects JavaFX JAR files to be available in the local Maven repository:

```text
~/.m2/repository/org/openjfx/
```

**Note:** The supplied launch script uses locally available JavaFX dependencies. It does not automatically download them.

## Running the Application

### 1. Clone the repository

```bash
git clone https://github.com/Tamjid-Rsham/hospital-management-system.git
```

### 2. Open the project directory

```bash
cd hospital-management-system/HospitalManagementSystem
```

### 3. Make the launch script executable

```bash
chmod +x run.sh
```

### 4. Start the application

```bash
./run.sh
```

The launch script compiles the Java source files and starts the JavaFX application.

## Data Storage

The application uses a local file named `hospital.dat` for runtime data storage.

This file is excluded from version control through `.gitignore`, so local runtime data is not included in the GitHub repository.

## Platform Compatibility

The supplied `run.sh` script is configured for Linux with Java 17 and JavaFX 17.0.12.

Running the application on Windows or macOS may require adjustments to the launch script and JavaFX configuration.

## Author

**Tamjid-Rsham**

GitHub: [Tamjid-Rsham](https://github.com/Tamjid-Rsham)
