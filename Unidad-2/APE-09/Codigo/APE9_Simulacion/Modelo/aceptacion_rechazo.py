"""
Modelo · Método de aceptación-rechazo de Von Neumann (Práctica Nro. 09).

Actividad principal:
    Distribución objetivo:   f(x) = 2x,   0 ≤ x ≤ 1
    Distribución propuesta:   g(x) = 1,    0 ≤ x ≤ 1   (uniforme)
    Constante de aceptación: M = max f(x)/g(x) = 2
    Criterio de aceptación:  U ≤ R = f(X) / (M · g(X))   (equivalente a U ≤ X)
    Eficiencia:              E  = (NA / NG) · 100
    Eficiencia teórica:       ET = (1/M) · 100 = 50 %

Actividad complementaria:
    f(x) = 3x²,  M = 3,  criterio U ≤ X²,  ET = 33.33 %

Implementación idéntica (paso a paso) a la versión Java para que ambas
produzcan exactamente los mismos candidatos con los mismos parámetros.
"""

M_PRINCIPAL = 2.0            # max f(x)/g(x) con f(x) = 2x y g(x) = 1
M_COMPLEMENTARIA = 3.0       # max f(x)/g(x) con f(x) = 3x² y g(x) = 1


def f_principal(x):
    """Densidad objetivo de la actividad principal: f(x) = 2x, 0 ≤ x ≤ 1."""
    return 2.0 * x


def f_complementaria(x):
    """Densidad objetivo de la actividad complementaria: f(x) = 3x², 0 ≤ x ≤ 1."""
    return 3.0 * x * x


def g(x):
    """Densidad propuesta (uniforme en [0, 1]): g(x) = 1."""
    return 1.0


def generar(lcg, n, m, cuadratica=False):
    """
    Algoritmo ACEPTACION_RECHAZO de la guía (pasos 5.1 a 5.6).

    Repite n veces (n = NG, número de candidatos generados):
      5.1  genera X aleatorio entre 0 y 1 (candidato con densidad g),
      5.2  genera U aleatorio entre 0 y 1,
      5.3  calcula f(X) = 2·X (o 3·X² en la actividad complementaria),
      5.4  calcula g(X) = 1,
      5.5  calcula R = f(X) / (M · g(X)),
      5.6  si U ≤ R acepta X (NA + 1); en caso contrario lo rechaza (NR + 1).

    Devuelve los candidatos (x, u, r, aceptado), los valores aceptados y
    la eficiencia experimental E = (NA/NG)·100 frente a la teórica (1/M)·100.
    """
    candidatos = []
    aceptados = []
    for _ in range(n):
        x = lcg.siguiente_u()                                   # 5.1
        u = lcg.siguiente_u()                                   # 5.2
        fx = f_complementaria(x) if cuadratica else f_principal(x)   # 5.3
        r = fx / (m * g(x))                                      # 5.5
        ok = u <= r                                              # 5.6
        candidatos.append({"x": x, "u": u, "r": r, "aceptado": ok})
        if ok:
            aceptados.append(x)
    na = len(aceptados)
    return {
        "candidatos": candidatos,
        "aceptados": aceptados,
        "na": na,
        "nr": n - na,
        "eficiencia": 100.0 * na / n if n else 0.0,
        "eficiencia_teorica": 100.0 / m,
    }
