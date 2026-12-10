"""
Modelo · Transformada Inversa y estadísticas de la Práctica Nro. 08.

Método: generar U ~ U(0,1) y transformarla con la inversa de la
distribución acumulada deseada:

    X = Fₓ⁻¹(U)

Para la exponencial de tasa λ:  F(x) = 1 − e^(−λx)  →  X = −ln(1 − U) / λ

Media teórica = 1/λ, Varianza teórica = 1/λ² (Algoritmo 4 de la guía).
"""

import math

#: Parámetros de la guía.
N_GUIA = 10_000          # tamaño de muestra (uniformes y exponenciales)
LAMBDA_GUIA = 0.5        # tasa de la exponencial principal
TASAS_LAMBDA = [0.5, 1.0, 2.0]   # experimento con diferentes λ (Algoritmo 5)

MEDIA_UNIFORME_TEO = 0.5         # E[U] para U(0,1)
VARIANZA_UNIFORME_TEO = 1.0 / 12.0   # Var[U] = 1/12 ≈ 0.083333


def validar_lambda(lam):
    """Verificar que lambda > 0 (paso 2 del Algoritmo 2)."""
    if lam <= 0:
        raise ValueError("lambda debe ser mayor que 0")
    return lam


def transformar_inversa(u, lam):
    """Aplica X = −ln(1 − U) / λ a un valor uniforme u ∈ [0, 1)."""
    return -math.log(1.0 - u) / lam


def generar_exponencial(lcg, n, lam):
    """Genera n variables exponenciales con la Transformada Inversa."""
    validar_lambda(lam)
    return [transformar_inversa(lcg.siguiente_u(), lam) for _ in range(n)]


def media(valores):
    """Media aritmética de la muestra."""
    return sum(valores) / len(valores)


def varianza(valores):
    """Varianza poblacional de la muestra (promedio de los cuadrados de
    las desviaciones respecto de la media)."""
    m = media(valores)
    return sum((x - m) ** 2 for x in valores) / len(valores)


def error_porcentual(experimental, teorico):
    """|experimental − teórico| / teórico × 100 (Algoritmo 4)."""
    if teorico == 0:
        return float("nan")
    return abs(experimental - teorico) / abs(teorico) * 100.0


def densidad_exponencial(x, lam):
    """Densidad teórica f(x) = λ · e^(−λx), x ≥ 0 (Algoritmo 3)."""
    return lam * math.exp(-lam * x)
