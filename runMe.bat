@echo off
rem Compile and run Fortune's Fast Food (run from this folder)
javac -d bin src\*.java
if errorlevel 1 (
    echo Compile failed. Make sure Java ^(JDK 8 or newer^) is installed.
    pause
    exit /b 1
)
java -cp bin FortuneFastFood
pause
