#!/bin/bash
# =============================================================
# Build & jalankan game Tebak Kode Morse
# Penggunaan: bash java-game/run.sh
# =============================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="$SCRIPT_DIR/src"
BIN_DIR="$SCRIPT_DIR/bin"

echo ""
echo "=================================================="
echo "   TEBAK KODE MORSE — Build & Run"
echo "=================================================="

# Bersihkan output lama
rm -rf "$BIN_DIR"
mkdir -p "$BIN_DIR"

echo "[1/2] Compiling Java sources..."
javac -encoding UTF-8 \
      -d "$BIN_DIR" \
      -sourcepath "$SRC_DIR" \
      $(find "$SRC_DIR" -name "*.java")

echo "[2/2] Compilation OK — Launching game..."
echo ""

# Jalankan game dari folder bin
java -cp "$BIN_DIR" Main
