# Hospital Management System

A desktop-based Hospital Management System built with **Java** and **JavaFX**. The application organizes common hospital workflows through a graphical interface and separates user-interface code from core models, services, and data-storage components.

## Features

- Patient and doctor management
- Appointment management and appointment status
- Billing support
- Dashboard and hospital news view
- Input validation and custom exception handling
- Repository and file-based data persistence

## Technology

- Java (JDK 17 or newer recommended)
- JavaFX (`javafx.controls`)
- File-based persistence

## Project structure

```text
src/
└── hms/
    ├── Main.java
    ├── model/       # Patient, Doctor, Appointment, Bill, Department, etc.
    ├── gui/         # JavaFX screens and UI utilities
    ├── service/     # Hospital service logic
    ├── data/        # Repository and file storage
    ├── crawler/     # Health-news crawler and news model
    ├── exception/   # Application-specific exception
    └── util/        # Validation helpers
```

## Requirements

1. Install **JDK 17 or newer**.
2. Download and extract a JavaFX SDK compatible with your operating system and JDK.
3. Make sure the JavaFX `lib` directory is available on your computer.

## Compile and run

Run these commands from the project root.

### Linux / macOS

Replace `/path/to/javafx-sdk/lib` with the actual path to your JavaFX SDK's `lib` directory.

```bash
mkdir -p out
javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -d out $(find src -name "*.java")
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -cp out hms.Main
```

### Windows PowerShell

Replace `C:\path\to\javafx-sdk\lib` with your actual JavaFX `lib` directory.

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force out
javac --module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls -d out $sources
java --module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls -cp out hms.Main
```

## Data storage

The application uses a local data file named `hospital.dat` in the launch directory. This file is excluded from Git because it contains runtime data rather than source code.

## Screenshots

Add genuine screenshots of the running application to `docs/screenshots/`, then embed them here. Do not use mock screenshots.

```text
docs/
└── screenshots/
```

## Notes

- This repository documents the supplied project structure and setup approach.
- If your JavaFX SDK version or JDK differs, adjust the paths and compatibility settings accordingly.
