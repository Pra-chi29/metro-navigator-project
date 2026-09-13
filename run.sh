#!/bin/bash
echo "============================================"
echo "  Delhi Metro Route Planner - Console Mode"
echo "============================================"
echo ""

mkdir -p out

echo "[1/2] Compiling Java source files..."
javac -d out Graph_M.java Heap.java

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed. Make sure Java JDK is installed."
    exit 1
fi

echo "[2/2] Compilation successful!"
echo ""
echo "Starting Metro Route Planner (Console Mode)..."
echo ""

java -cp out Graph_M
