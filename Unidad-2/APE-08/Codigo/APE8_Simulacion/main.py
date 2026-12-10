#!/usr/bin/env python3
"""
APE-08 · Generación de variables aleatorias mediante el método de
Transformada Inversa (distribuciones uniforme y exponencial).
Asignatura: Simulación · Unidad 2 · Práctica Nro. 08

Punto de entrada del programa (patrón MVC):

    Modelo       → Modelo/lcg.py            : generador congruencial lineal
                   Modelo/transformada.py   : Transformada Inversa y estadísticas
    Vista        → Vista/grafica.py         : histogramas y gráficas comparativas
                   Vista/tabla.py           : tablas y mensajes en consola
    Controlador  → Controlador/controlador.py : coordinación y exportación CSV

Uso:
    python3 main.py                       # ejecución completa (guía)
    python3 main.py --semilla 67890       # cambia la semilla del experimento
    python3 main.py --sin-graficas        # omite la generación de gráficas
"""

import argparse

from Controlador.controlador import Controlador
from Modelo.lcg import SEMILLA_GUIA


def parsear_argumentos():
    parser = argparse.ArgumentParser(
        description="APE-08 · Transformada Inversa: uniforme y exponencial (Python)")
    parser.add_argument("--semilla", type=int, default=SEMILLA_GUIA,
                        help="semilla inicial X(0) (por defecto 12345)")
    parser.add_argument("--sin-graficas", action="store_true",
                        help="no genera las imágenes PNG de la carpeta img/")
    return parser.parse_args()


def main():
    args = parsear_argumentos()
    controlador = Controlador(semilla=args.semilla)
    controlador.ejecutar(sin_graficas=args.sin_graficas)


if __name__ == "__main__":
    main()
