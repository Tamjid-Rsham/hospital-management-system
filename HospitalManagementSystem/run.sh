#!/bin/bash
cd "$(dirname "$0")" || exit 1
FX=$(ls ~/.m2/repository/org/openjfx/javafx-*/17.0.12/*-linux.jar | tr '\n' ':')
OPTS=(--module-path "$FX" --add-modules javafx.controls,javafx.swing)

mkdir -p out && cp -r src/. out/
javac "${OPTS[@]}" -d out $(find src -name '*.java') && java "${OPTS[@]}" -cp out hms.Main
