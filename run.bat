@echo off
rem Compile and run Placement Tracker on Windows
if not exist db.properties (
  echo db.properties not found. Copy db.properties.example to db.properties and edit it first.
  exit /b 1
)
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\placement\*.java
if errorlevel 1 exit /b 1
java -cp "out;lib/*" placement.Main
