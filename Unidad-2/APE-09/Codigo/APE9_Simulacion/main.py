#!/usr/bin/env python3
"""
APE-09 · Generación de variables aleatorias mediante el método de
aceptación-rechazo de Von Neumann.
Asignatura: Simulación · Unidad 2 · Práctica Nro. 09

Punto de entrada del programa (patrón MVC):

    Modelo       → Modelo/lcg.py                  : generador congruencial lineal
                   Modelo/aceptacion_rechazo.py   : método de Von Neumann
    Vista        → Vista/tabla.py                 : tablas y mensajes en consola
                   Vista/grafica.py               : gráficas (matplotlib)
    Controlador  → Controlador/controlador.py     : coordinación de los algoritmos

Uso:
    python3 main.py                      # ejecución completa (guía)
    python3 main.py --semilla 67890      # cambia la semilla del experimento
    python3 main.py --sin-graficas       # no genera las imágenes PNG
"""

import argparse

from Controlador.controlador import Controlador
from Modelo.lcg import SEMILLA_GUIA


def parsear_argumentos():
    parser = argparse.ArgumentParser(
        description="APE-09 · Aceptación-rechazo de Von Neumann (Python)")
    parser.add_argument("--semilla", type=int, default=SEMILLA_GUIA,
                        help="semilla inicial X(0) (por defecto 12345)")
    parser.add_argument("--sin-graficas", action="store_true",
                        help="no genera las imágenes PNG")
    return parser.parse_args()


def main():
    args = parsear_argumentos()
    controlador = Controlador(semilla=args.semilla)
    controlador.ejecutar(sin_graficas=args.sin_graficas)


if __name__ == "__main__":
    main()
