@echo off
echo =====================================
echo Library Management System - Build and Run
echo =====================================
echo.

echo Checking Java version...
java -version
if %ERRORLEVEL% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)

echo.
echo Checking Maven...
mvn -version
if %ERRORLEVEL% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher
    pause
    exit /b 1
)

echo.
echo Building the application...
mvn clean install -DskipTests
if %ERRORLEVEL% neq 0 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

echo.
echo Build successful!
echo.
echo Starting the Library Management System...
echo.
echo The application will be available at:
echo - API Base URL: http://localhost:8080/api
echo - Swagger UI: http://localhost:8080/swagger-ui.html
echo.
echo Press Ctrl+C to stop the application
echo.

mvn spring-boot:run