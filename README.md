# Hospital Management System

A desktop application for managing common hospital activities. It is built with Java and JavaFX and uses a graphical user interface.

## Features

- Patient management
- Doctor management
- Appointment management and status tracking
- Billing
- Dashboard and hospital news view
- Input validation and custom exception handling
- File-based data storage

## Technologies

- Java 17
- JavaFX 17.0.12
- Bash (for the Linux run script)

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

## Screenshots

The following images show the application interface.

![Application screenshot 1](docs/screenshots/Screenshot%20From%202026-12-29%2009-40-30.png)

![Application screenshot 2](docs/screenshots/Screenshot%20From%202026-12-29%2009-41-30.png)

![Application screenshot 3](docs/screenshots/Screenshot%20From%202026-12-29%2009-42-40.png)

![Application screenshot 4](docs/screenshots/Screenshot%20From%202026-12-29%2009-43-52.png)

![Application screenshot 5](docs/screenshots/Screenshot%20From%202026-12-29%2009-46-14.png)

## Requirements

- Linux
- JDK 17
- JavaFX 17.0.12 Linux JARs available in the local Maven repository at `~/.m2/repository/org/openjfx/`

The run script expects the JavaFX dependencies to be available locally. It does not download them automatically.

## Running the Application

Open a terminal in the project directory and run:

```bash
cd HospitalManagementSystem
chmod +x run.sh
./run.sh
```

The script compiles the Java source files and starts the application.

## Data Storage

The application uses a local data file named `hospital.dat` for runtime data. The file is excluded from Git.

## Notes

The supplied run script is configured for Linux and JavaFX 17.0.12. Other operating systems or JavaFX versions may require changes to the script.
