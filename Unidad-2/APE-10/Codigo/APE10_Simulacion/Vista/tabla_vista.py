"""Vista/tabla_vista.py: presentacion en consola y exportacion a CSV de la tabla comparativa."""
from pathlib import Path
import pandas as pd


def guardar_tabla(filas, ruta_csv):
    """Construye el DataFrame comparativo y lo exporta a CSV."""
    ruta = Path(ruta_csv)
    ruta.parent.mkdir(parents=True, exist_ok=True)
    tabla = pd.DataFrame(filas)
    tabla.to_csv(ruta, index=False, float_format='%.6f')
    return tabla


def mostrar_tabla(tabla):
    """Imprime la tabla comparativa redondeada en consola."""
    print(tabla.round(4).to_string(index=False))
