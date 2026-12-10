"""Vista/graficos.py: generacion y guardado de graficas de las distribuciones."""
from pathlib import Path
import numpy as np
from matplotlib.figure import Figure


def crear_grafica(nombre, teorica, muestras, fila):
    """Construye la figura Matplotlib con histograma, densidad/masa teorica y medias."""
    figura = Figure(figsize=(8, 4.5), layout='tight')
    eje = figura.subplots()
    if nombre == 'Poisson':
        valores = np.arange(0, int(max(muestras))+2)
        eje.hist(muestras, bins=np.arange(-.5, valores[-1]+1.5), density=True,
                 alpha=.6, label='Histograma')
        eje.stem(valores, teorica.pmf(valores), linefmt='C1-', markerfmt='C1o',
                 basefmt=' ', label='Masa teórica')
        eje.set_ylabel('Probabilidad')
    else:
        valores = np.linspace(min(muestras), max(muestras), 500)
        eje.hist(muestras, bins=48, density=True, alpha=.6, label='Histograma')
        eje.plot(valores, teorica.pdf(valores), label='Densidad teórica')
        eje.set_ylabel('Densidad')
    eje.axvline(fila['Media teórica'], color='green', linestyle='--', label='Media teórica')
    eje.axvline(fila['Media experimental'], color='purple', linestyle=':', label='Media experimental')
    eje.set(title=nombre, xlabel='Valor de la variable')
    eje.grid(alpha=.2)
    eje.legend()
    return figura


def guardar_graficas(resultados, carpeta_img):
    """Guarda las nueve graficas PNG en la carpeta indicada."""
    carpeta = Path(carpeta_img)
    carpeta.mkdir(parents=True, exist_ok=True)
    for nombre, teorica, muestras, fila in resultados:
        figura = crear_grafica(nombre, teorica, muestras, fila)
        figura.savefig(carpeta/f'{nombre.lower().replace(" ", "_")}.png', dpi=140)
