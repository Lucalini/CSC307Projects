#!/bin/bash

# T5 Enhanced Pong Game - Compilation Script
# This script compiles the Java files and runs the game

echo "T5 Enhanced Pong Game - Compilation Script"
echo "=========================================="

# Create output directory
mkdir -p out

# Compile all Java files
echo "Compiling Java files..."
javac -d out *.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo ""
    echo "To run the game:"
    echo "  Player 1: java -cp out assignment4.T5PongGame 1"
    echo "  Player 2: java -cp out assignment4.T5PongGame 2"
    echo ""
    echo "Or run both players:"
    echo "  java -cp out assignment4.T5PongGame 1 &"
    echo "  java -cp out assignment4.T5PongGame 2"
    echo ""
    echo "Alternative compilation methods:"
    echo "  # Using javac directly:"
    echo "  javac -d out *.java"
    echo ""
    echo "  # Using Maven (if installed):"
    echo "  mvn clean compile"
    echo "  mvn exec:java -Dexec.args=\"1\""
else
    echo "Compilation failed!"
    echo ""
    echo "Troubleshooting:"
    echo "1. Make sure you have Java 8 or higher installed"
    echo "2. Check that all Java files are in the current directory"
    echo "3. Verify there are no syntax errors in the code"
    exit 1
fi
