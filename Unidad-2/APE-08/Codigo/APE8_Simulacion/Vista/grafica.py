"""
Vista · Gráficas con matplotlib para la Práctica Nro. 08.

Genera tres imágenes (Algoritmos 1, 3 y 5 de la guía):
  · histograma_uniforme.png              → muestra U(0,1) con media teórica,
  · exponencial_histograma_teorica.png   → histograma empírico de X y densidad
                                           teórica f(x) = λ·e^(−λx),
  · comparacion_lambda.png               → efecto de λ = 0.5, 1.0, 2.0.
"""

import math
import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

from Modelo import transformada

plt.rcParams["font.sans-serif"] = ["Noto Sans SC", "DejaVu Sans"]
plt.rcParams["axes.unicode_minus"] = False

COLOR_HIST = "#2b7bba"
COLOR_TEO = "#d62728"
COLORS_LAMBDA = ["#2b7bba", "#2ca02c", "#ff7f0e"]


def _salida(nombre):
    base = os.environ.get(
        "APE8_IMG", os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "img"))
    os.makedirs(base, exist_ok=True)
    return os.path.join(base, nombre)


def graficar_uniforme(secuencia, titulo="Distribución uniforme U(0,1): histograma de 10 000 números"):
    """Histograma de la muestra uniforme con la media teórica marcada."""
    fig, ax = plt.subplots(figsize=(8, 4.5), constrained_layout=True)
    ax.hist(secuencia, bins=20, range=(0, 1), density=True, alpha=0.65,
            color=COLOR_HIST, edgecolor="black", label="Muestra U(0,1)")
    ax.axhline(1.0, color=COLOR_TEO, linestyle="--", linewidth=2,
               label="Densidad teórica f(u) = 1")
    ax.axvline(transformada.MEDIA_UNIFORME_TEO, color="#2ca02c", linestyle=":",
               linewidth=2, label="Media teórica = 0.5")
    ax.set_title(titulo)
    ax.set_xlabel("u")
    ax.set_ylabel("Densidad")
    ax.set_xlim(0, 1)
    ax.legend(loc="upper right", bbox_to_anchor=(1.0, 1.14), ncols=3, fontsize=9)
    ruta = _salida("histograma_uniforme.png")
    fig.savefig(ruta, dpi=150)
    plt.close(fig)
    return ruta


def graficar_exponencial(muestra, lam, titulo=None):
    """Histograma de densidad empírica de X contra la curva teórica
    f(x) = λ·e^(−λx) (Algoritmo 3)."""
    if titulo is None:
        titulo = f"Exponencial(λ = {lam}): histograma empírico vs densidad teórica"
    x_max = max(muestra)
    xs = [i * x_max / 300.0 for i in range(301)]
    fs = [transformada.densidad_exponencial(x, lam) for x in xs]

    fig, ax = plt.subplots(figsize=(8, 4.5), constrained_layout=True)
    ax.hist(muestra, bins=40, density=True, alpha=0.65, color=COLOR_HIST,
            edgecolor="black", label="Histograma empírico (muestra)")
    ax.plot(xs, fs, color=COLOR_TEO, linestyle="--", linewidth=2.2,
            label=f"Densidad teórica f(x) = {lam}·e^(−{lam}·x)")
    ax.set_title(titulo)
    ax.set_xlabel("x = −ln(1 − U) / λ")
    ax.set_ylabel("Densidad")
    ax.set_xlim(0, x_max)
    ax.legend(loc="upper right", bbox_to_anchor=(1.0, 1.14), ncols=2, fontsize=9)
    ruta = _salida("exponencial_histograma_teorica.png")
    fig.savefig(ruta, dpi=150)
    plt.close(fig)
    return ruta


def graficar_comparacion_lambda(muestras, titulo="Efecto de λ en la distribución exponencial"):
    """Una gráfica comparativa: histograma + densidad teórica para cada λ
    (Algoritmo 5)."""
    fig, ejes = plt.subplots(1, len(muestras), figsize=(13, 4.2),
                             constrained_layout=True, sharey=True)
    for ax, (lam, muestra), color in zip(ejes, muestras, COLORS_LAMBDA):
        x_max = max(muestra)
        xs = [i * x_max / 300.0 for i in range(301)]
        fs = [transformada.densidad_exponencial(x, lam) for x in xs]
        ax.hist(muestra, bins=40, density=True, alpha=0.6, color=color,
                edgecolor="black", label="Empírica")
        ax.plot(xs, fs, color=COLOR_TEO, linestyle="--", linewidth=2,
                label="Teórica")
        ax.set_title(f"λ = {lam}   (media 1/λ = {1.0 / lam:.2f})")
        ax.set_xlabel("x")
        ax.set_xlim(0, x_max)
        ax.legend(loc="upper right", fontsize=8)
    ejes[0].set_ylabel("Densidad")
    fig.suptitle(titulo)
    ruta = _salida("comparacion_lambda.png")
    fig.savefig(ruta, dpi=150)
    plt.close(fig)
    return ruta
