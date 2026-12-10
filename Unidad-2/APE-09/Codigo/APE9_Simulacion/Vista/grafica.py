"""
Vista · Gráficas con matplotlib para la Práctica Nro. 09.

Genera las imágenes de la guía («la gráfica de la curva y el histograma»):
  · curva_aceptados_rechazados.png → curva f(x) con los candidatos aceptados
    y rechazados bajo el criterio de Von Neumann,
  · histograma_N{1000,5000,10000}.png → histograma de los valores aceptados
    frente a la densidad teórica f(x) = 2x,
  · complementaria_curva.png y complementaria_histograma.png → ídem para
    la actividad complementaria f(x) = 3x²,
  · eficiencia_por_N.png → eficiencia experimental frente a la teórica.
"""

import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

plt.rcParams["font.sans-serif"] = ["Noto Sans SC", "DejaVu Sans"]
plt.rcParams["axes.unicode_minus"] = False

AZUL = "#2b7bba"          # color azul de las gráficas del portafolio
ROJO = "#d62728"
GRIS = "#7f7f7f"


def _salida(nombre):
    base = os.environ.get(
        "APE9_IMG", os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "img"))
    os.makedirs(base, exist_ok=True)
    return os.path.join(base, nombre)


def graficar_curva(resultado, f, m, expresion, titulo, archivo):
    """
    Gráfica del método: candidatos (X, M·U) frente a la curva f(x).

    Cada candidato se grafica como el punto (X, M·U): el punto queda bajo
    la curva f cuando U ≤ f(X)/M (candidato aceptado) y sobre ella cuando
    se rechaza. La envolvente M·g(x) = M delimita el rectángulo de
    muestreo: la fracción de área bajo la curva (1/M) es la eficiencia
    teórica del método.
    """
    cand = resultado["candidatos"]
    xa = [c["x"] for c in cand if c["aceptado"]]
    ya = [m * c["u"] for c in cand if c["aceptado"]]
    xr = [c["x"] for c in cand if not c["aceptado"]]
    yr = [m * c["u"] for c in cand if not c["aceptado"]]

    xs = [i / 200 for i in range(201)]
    fig, ax = plt.subplots(figsize=(8, 4.5), constrained_layout=True)
    ax.plot(xs, [m] * len(xs), color=GRIS, linestyle=":", linewidth=1.6,
            label="Envolvente M·g(x) = M")
    ax.plot(xs, [f(x) for x in xs], color=ROJO, linewidth=2.2,
            label=f"Curva objetivo {expresion}")
    ax.scatter(xa, ya, s=16, color=AZUL, alpha=0.75,
               label=f"Aceptados ({len(xa)})")
    ax.scatter(xr, yr, s=16, color=ROJO, alpha=0.5, marker="x",
               label=f"Rechazados ({len(xr)})")
    ax.set_title(titulo)
    ax.set_xlabel("Candidato X")
    ax.set_ylabel("M · U")
    ax.set_xlim(0, 1)
    ax.set_ylim(0, m * 1.05)
    ax.legend(loc="upper right", bbox_to_anchor=(1.0, 1.16), ncols=2,
              fontsize=9)
    ruta = _salida(archivo)
    fig.savefig(ruta, dpi=150)
    plt.close(fig)
    return ruta


def graficar_histograma(aceptados, n, f, expresion, titulo, archivo, bins=20):
    """Histograma (normalizado como densidad) de los aceptados frente a f(x)."""
    fig, ax = plt.subplots(figsize=(8, 4.5), constrained_layout=True)
    ax.hist(aceptados, bins=bins, range=(0, 1), density=True, color=AZUL,
            alpha=0.65, edgecolor="black",
            label=f"Aceptados (n = {len(aceptados):,} de N = {n:,})")
    xs = [i / 200 for i in range(201)]
    ax.plot(xs, [f(x) for x in xs], color=ROJO, linewidth=2.5,
            label=f"Densidad teórica {expresion}")
    ax.set_title(titulo)
    ax.set_xlabel("x")
    ax.set_ylabel("Densidad")
    ax.set_xlim(0, 1)
    ax.set_ylim(bottom=0)
    ax.legend(loc="upper left")
    ruta = _salida(archivo)
    fig.savefig(ruta, dpi=150)
    plt.close(fig)
    return ruta


def graficar_eficiencia(filas, m, titulo="Aceptación-rechazo: eficiencia según N"):
    """Eficiencia experimental de cada N frente a la teórica ET = (1/M)·100."""
    ns = [f"{f['n']:,}" for f in filas]
    ef = [f["eficiencia"] for f in filas]
    et = 100.0 / m
    fig, ax = plt.subplots(figsize=(8, 4.5), constrained_layout=True)
    barras = ax.bar(ns, ef, width=0.5, color=AZUL, alpha=0.85,
                    label="Eficiencia experimental E")
    ax.axhline(et, color=ROJO, linestyle="--", linewidth=2,
               label=f"Eficiencia teórica ET = {et:.2f} %")
    for b, e in zip(barras, ef):
        ax.text(b.get_x() + b.get_width() / 2, e + 0.9, f"{e:.2f}",
                ha="center", fontsize=10)
    ax.set_title(titulo)
    ax.set_xlabel("N (candidatos generados)")
    ax.set_ylabel("Eficiencia (%)")
    ax.set_ylim(0, 70)
    ax.legend(loc="upper right", bbox_to_anchor=(1.0, 1.16), ncols=2)
    ruta = _salida("eficiencia_por_N.png")
    fig.savefig(ruta, dpi=150)
    plt.close(fig)
    return ruta
