@echo off
echo Starting Bajaj Finserv Health Qualification Application...
echo.
echo This application will:
echo 1. Generate a webhook by sending a POST request
echo 2. Determine your assigned question based on registration number
echo 3. Generate and submit the SQL solution
echo.
echo Press any key to continue...
pause >nul

java -jar target\qualification-app-0.0.1-SNAPSHOT.jar

echo.
echo Application finished. Press any key to exit...
pause >nul 