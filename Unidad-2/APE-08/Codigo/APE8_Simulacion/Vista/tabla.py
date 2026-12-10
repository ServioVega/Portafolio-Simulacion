"""
Vista · Tablas y mensajes en consola para la Práctica Nro. 08.
"""


def imprimir_titulo(texto):
    print("\n" + "=" * 70)
    print(texto)
    print("=" * 70)


def imprimir_subtitulo(texto):
    print("\n--- " + texto + " ---")


def imprimir_muestra(secuencia, cantidad=10):
    """Algoritmo 1: primeros números uniformes y cantidad generada."""
    imprimir_subtitulo(f"Primeros {cantidad} números pseudoaleatorios U(0,1)")
    for i, u in enumerate(secuencia[:cantidad], start=1):
        print(f"  U({i:3d}) = {u:.10f}")
    print(f"  ... (total generados: {len(secuencia):,})")


def imprimir_exponencial(muestra, lam, cantidad=10):
    """Algoritmo 2: primeros 10 valores X y cantidad de datos generados."""
    imprimir_subtitulo(f"Transformada Inversa: X = −ln(1 − U) / λ  (λ = {lam})")
    for i, x in enumerate(muestra[:cantidad], start=1):
        print(f"  X({i:3d}) = {x:.10f}")
    print(f"  ... (cantidad de datos generados: {len(muestra):,})")


def imprimir_estadisticas_u(m_u, v_u):
    """Estadísticas de la muestra uniforme frente a las teóricas."""
    imprimir_subtitulo("Estadísticas de la muestra uniforme U(0,1)")
    print(f"  Media experimental    = {m_u:.6f}   (teórica = 0.5)")
    print(f"  Varianza experimental = {v_u:.6f}   (teórica = 1/12 = 0.083333)")


def imprimir_estadisticas_x(m_x, v_x, lam, e_m, e_v):
    """Algoritmo 4: media y varianza experimentales vs teóricas y errores %."""
    imprimir_subtitulo(f"Estadísticas de la muestra exponencial (λ = {lam})")
    print(f"  {'Medida':<22}{'Experimental':>14}{'Teórica':>12}{'Error %':>12}")
    print(f"  {'Media (1/λ)':<22}{m_x:>14.6f}{1.0 / lam:>12.6f}{e_m:>12.4f}")
    print(f"  {'Varianza (1/λ²)':<22}{v_x:>14.6f}{1.0 / lam ** 2:>12.6f}{e_v:>12.4f}")


def imprimir_tabla_lambda(filas):
    """Tabla de Resultados Esperados de la guía (paso 5, experimento con λ).

    filas: lista de diccionarios con llaves lam, m_teo, m_exp, e_m,
           v_teo, v_exp, e_v (y variantes _java opcionales).
    """
    imprimir_subtitulo("Tabla de Resultados Esperados: experimento con diferentes λ")
    cab = (f"  {'λ':>5} | {'Media teórica':>13} | {'Media exp.':>12} | "
           f"{'Error %':>9} | {'Var. teórica':>12} | {'Var. exp.':>12} | {'Error %':>9}")
    print(cab)
    print("  " + "-" * (len(cab) - 2))
    for f in filas:
        print(f"  {f['lam']:>5.1f} | {f['m_teo']:>13.6f} | {f['m_exp']:>12.6f} | "
              f"{f['e_m']:>8.3f}% | {f['v_teo']:>12.6f} | {f['v_exp']:>12.6f} | "
              f"{f['e_v']:>8.3f}%")
    print("\n  (Media teórica = 1/λ · Varianza teórica = 1/λ² · error = "
          "|experimental − teórico| / teórico × 100)")


def imprimir_comparacion_secuencias(primeras_py, primeras_java, identicas):
    imprimir_subtitulo("Comparación Python vs Java (misma semilla y parámetros)")
    print(f"  {'i':>4} | {'Python U(i)':>18} | {'Java U(i)':>18}")
    for i, (a, b) in enumerate(zip(primeras_py, primeras_java), start=1):
        marca = "" if a == b else "  ← difieren"
        print(f"  {i:>4} | {a:>18.10f} | {b:>18.10f}{marca}")
    print(f"\n  Secuencias idénticas: {'SÍ ✔' if identicas else 'NO ✘'}")
