# Hospital Management System (Java + JavaFX)

Requires JDK 17+ and the JavaFX SDK (https://gluonhq.com/products/javafx/).

## Compile
    javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -d out $(find src -name "*.java")

Windows (PowerShell):
    javac --module-path "C:\javafx-sdk\lib" --add-modules javafx.controls -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

## Run
    java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls -cp out hms.Main

Data is saved automatically to hospital.dat in the folder you run from.
