#!/bin/bash
echo "============================================"
echo "  Delhi Metro Route Planner - Web Mode"
echo "============================================"
echo ""

mkdir -p out

echo "[1/3] Compiling all Java source files..."
javac -d out Graph_M.java Heap.java server/MetroServer.java

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed. Make sure Java JDK 11+ is installed."
    exit 1
fi

echo "[2/3] Compilation successful!"
echo ""
echo "[3/3] Starting Metro Web Server..."
echo "       Open http://localhost:8080 in your browser."
echo "       Press Ctrl+C to stop."
echo ""

# Try to open browser (Linux)
if command -v xdg-open &> /dev/null; then
    (sleep 2 && xdg-open http://localhost:8080) &
elif command -v open &> /dev/null; then
    (sleep 2 && open http://localhost:8080) &
fi

java -cp out server.MetroServer
