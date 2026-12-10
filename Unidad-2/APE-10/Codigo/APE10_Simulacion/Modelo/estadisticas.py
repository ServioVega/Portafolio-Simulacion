"""Modelo/estadisticas.py: calculo de medidas estadisticas teoricas y experimentales."""
import numpy as np


def calcular_estadisticas(nombre, teorica, parametros, muestras, intentos, tasa):
    """Calcula estadisticos teoricos, experimentales y tasas de aceptacion."""
    return {
        'Distribución': nombre,
        'Parámetros': parametros,
        'N': len(muestras),
        'Media teórica': float(teorica.mean()),
        'Media experimental': float(np.mean(muestras)),
        'Varianza teórica': float(teorica.var()),
        'Varianza experimental': float(np.var(muestras)),
        'Desv. teórica': float(teorica.std()),
        'Desv. experimental': float(np.std(muestras)),
        'Intentos': intentos,
        'Aceptados': len(muestras),
        'Aceptación experimental (%)': 100*(len(muestras)/intentos),
        'Aceptación teórica (%)': 100*tasa,
    }
