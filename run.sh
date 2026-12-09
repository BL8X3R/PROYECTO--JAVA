#!/usr/bin/env bash
# Compila (si hace falta) y ejecuta CrediYa. Uso: ./run.sh [--demo] [--archivo]
set -e
cd "$(dirname "$0")"
if [ ! -f target/crediya.jar ]; then
  mvn -q package
fi
java -jar target/crediya.jar "$@"
