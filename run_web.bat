@echo off
echo ============================================
echo   Delhi Metro Route Planner - Web Mode
echo ============================================

:: Compile all Java source files into out/ folder
echo.
echo [1/3] Compiling Java source files...
if not exist out mkdir out
javac -d out Graph_M.java Heap.java server/MetroServer.java

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Compilation failed. Make sure Java JDK 11+ is installed.
    pause
    exit /b 1
)

echo [2/3] Compilation successful!
echo.
echo [3/3] Starting Metro Web Server on http://localhost:8080 ...
echo        Press Ctrl+C to stop the server.
echo.

:: Open the browser after a short delay
timeout /t 2 /nobreak >nul
start http://localhost:8080

:: Start the server (blocks until Ctrl+C)
java -cp out server.MetroServer

pause
