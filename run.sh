#!/usr/bin/env bash
# Compile and run Placement Tracker on Linux / macOS
set -e
cd "$(dirname "$0")"
if [ ! -f db.properties ]; then
  echo "db.properties not found. Copy db.properties.example to db.properties and edit it first."
  exit 1
fi
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out src/placement/*.java
java -cp "out:lib/*" placement.Main
