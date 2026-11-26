#!/bin/sh
# Double-click this file to compile and run the program (macOS).
# On Linux you can run it with:  sh run.command
cd "$(dirname "$0")"
if ! command -v javac >/dev/null 2>&1; then
  echo "Java JDK not found. Install JDK 17 or newer from https://adoptium.net and try again."
  read -r _
  exit 1
fi
mkdir -p bin
javac -d bin src/attackmap/*.java || { echo "Compile failed."; read -r _; exit 1; }
java -cp bin attackmap.Main "$@"
echo
echo "Press Enter to close."
read -r _
