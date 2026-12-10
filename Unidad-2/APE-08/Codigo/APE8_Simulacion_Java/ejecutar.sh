#!/usr/bin/env bash
# Ejecuta la práctica 08 (Java) desde la carpeta del proyecto Java.
# Las carpetas Resultados/ e img/ se resuelven relativas a APE-08/.
set -e
cd "$(dirname "$0")"
java -Dfile.encoding=UTF-8 -cp bin Main "$@"
