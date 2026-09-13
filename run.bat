@echo off
echo ============================================
echo   Delhi Metro Route Planner - Console Mode
echo ============================================

:: Compile all Java source files
echo.
echo [1/2] Compiling Java source files...
javac -d out Graph_M.java Heap.java

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Compilation failed. Make sure Java JDK is installed.
    pause
    exit /b 1
)

echo [2/2] Compilation successful!
echo.
echo Starting Metro Route Planner (Console Mode)...
echo.

:: Run the console application
java -cp out Graph_M

pause
