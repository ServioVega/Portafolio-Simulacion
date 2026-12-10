"""Controlador/controlador.py: coordina el Modelo y la Vista."""
from pathlib import Path
import numpy as np

from Modelo.distribuciones import DISTRIBUCIONES, generar_muestras
from Modelo.estadisticas import calcular_estadisticas
from Vista.graficos import guardar_graficas
from Vista.tabla_vista import guardar_tabla, mostrar_tabla

# Raiz de la carpeta APE-10: controlador.py -> Controlador -> APE10_Simulacion -> Codigo -> APE-10
RAIZ_PROYECTO = Path(__file__).resolve().parents[3]


def ejecutar(cantidad=10000, semilla=2026):
    """Ejecuta la simulacion para las 9 distribuciones, guarda graficas y CSV."""
    if not 1 <= cantidad <= 1000000:
        raise ValueError('La cantidad debe estar entre 1 y 1000000.')
    if not 0 <= semilla < 2**32:
        raise ValueError('La semilla debe estar entre 0 y 4294967295.')

    resultados = []
    semillas = np.random.SeedSequence(semilla).spawn(len(DISTRIBUCIONES))
    for datos, semilla_individual in zip(DISTRIBUCIONES, semillas):
        nombre, teorica, parametros, tasa = datos
        azar = np.random.default_rng(semilla_individual)
        muestras, intentos = generar_muestras(nombre, cantidad, azar, tasa)
        fila = calcular_estadisticas(nombre, teorica, parametros, muestras, intentos, tasa)
        resultados.append((nombre, teorica, muestras, fila))

    guardar_graficas(resultados, RAIZ_PROYECTO / 'img')
    tabla = guardar_tabla(
        [fila for _, _, _, fila in resultados],
        RAIZ_PROYECTO / 'Reporte_Tecnico' / 'tabla_comparativa.csv',
    )
    mostrar_tabla(tabla)
    return resultados
