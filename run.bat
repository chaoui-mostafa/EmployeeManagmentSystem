@echo off
echo ===============================
echo Employee Management System
echo ===============================

echo Cleaning bin folder...
if exist bin rmdir /s /q bin
mkdir bin

echo Compiling source files...
javac -d bin -cp "lib/*" ^
src/com/gestion/employees/Main.java ^
src/com/gestion/employees/model/*.java ^
src/com/gestion/employees/database/*.java ^
src/com/gestion/employees/dao/*.java ^
src/com/gestion/employees/gui/*.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Running application...
java -cp "bin;lib/*" com.gestion.employees.Main

pause
