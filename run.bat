@echo off
REM Set Java Home - Update this path to your Java installation
set JAVA_HOME=C:\Program Files\Java\jdk-17

REM Build the project
echo Building project...
call mvnw.cmd clean package -DskipTests

if %ERRORLEVEL% neq 0 (
    echo Build failed!
    exit /b 1
)

echo.
echo Build successful! Running application...
echo.

REM Run the application
java -jar target/pika_user_manager-0.0.1-SNAPSHOT.jar

pause

