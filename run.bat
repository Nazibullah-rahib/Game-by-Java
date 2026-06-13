@echo off
mkdir out 2>nul
echo Compiling...
javac -d out src\*.java
if %errorlevel%==0 (
    echo Launching...
    java -cp out Main
) else (
    echo Compilation failed. Make sure Java JDK is installed.
    pause
)
