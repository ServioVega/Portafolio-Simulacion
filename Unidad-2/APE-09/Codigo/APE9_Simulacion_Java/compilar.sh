#!/usr/bin/env bash
# Compila la práctica 09 (Java). Requiere JDK 17 o superior.
set -e
cd "$(dirname "$0")"
mkdir -p bin
javac -encoding UTF-8 -d bin \
    Main.java \
    modelo/LCG.java modelo/AceptacionRechazo.java \
    vista/Tabla.java vista/Grafica.java \
    controlador/Controlador.java
echo "Compilación correcta (clases en ./bin)"
