#!/bin/bash
# Sword Hero — Linux / macOS
mkdir -p out
echo "Compiling..."
javac -d out src/*.java && echo "Launching..." && java -cp out Main
