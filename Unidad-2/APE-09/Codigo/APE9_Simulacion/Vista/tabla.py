"""
Vista · Tablas y mensajes en consola para la Práctica Nro. 09.
"""


def imprimir_titulo(texto):
    print("\n" + "=" * 70)
    print(texto)
    print("=" * 70)


def imprimir_subtitulo(texto):
    print("\n--- " + texto + " ---")


def imprimir_candidatos(candidatos, cantidad=10):
    """Muestra los primeros candidatos con su criterio de aceptación."""
    imprimir_subtitulo(f"Primeros {cantidad} candidatos (R = f(X)/(M·g(X)))")
    print(f"  {'i':>4} | {'X':>14} | {'U':>14} | {'R':>10} | ¿U ≤ R?")
    for i, c in enumerate(candidatos[:cantidad], start=1):
        print(f"  {i:>4} | {c['x']:>14.10f} | {c['u']:>14.10f} | "
              f"{c['r']:>10.6f} | {'acepta' if c['aceptado'] else 'rechaza'}")
    print(f"  ... (total de candidatos: {len(candidatos):,})")


def imprimir_tabla_aceptacion(filas, teorica, titulo):
    """
    Tabla de Resultados Esperados de la guía: candidatos, aceptados,
    rechazados y eficiencia, frente a la eficiencia teórica.
    """
    imprimir_subtitulo(titulo)
    cab = (f"  {'N':>10} | {'Aceptados':>10} | {'Rechazados':>10} | "
           f"{'E (%)':>7} | {'ET (%)':>6} | {'E−ET':>6}")
    print(cab)
    print("  " + "-" * (len(cab) - 2))
    for f in filas:
        dif = f["eficiencia"] - teorica
        print(f"  {f['n']:>10,} | {f['na']:>10,} | {f['nr']:>10,} | "
              f"{f['eficiencia']:>7.2f} | {teorica:>6.2f} | {dif:>+6.2f}")


def imprimir_eficiencia_por_semilla(filas, teorica):
    """Experimento adicional: eficiencia con el mismo N y distintas semillas."""
    imprimir_subtitulo(f"Eficiencia según la semilla (f(x) = 2x, N = {filas[0]['n']:,})")
    print(f"  {'Semilla':>9} | {'Aceptados':>10} | {'E (%)':>7} | {'ET (%)':>6}")
    print("  " + "-" * 45)
    for f in filas:
        print(f"  {f['semilla']:>9,} | {f['na']:>10,} | "
              f"{f['eficiencia']:>7.2f} | {teorica:>6.2f}")


def imprimir_comparacion_candidatos(primeras_py, primeras_java, identicos):
    """Compara los primeros candidatos X(i), U(i) de ambos lenguajes."""
    imprimir_subtitulo("Comparación Python vs Java (misma semilla y parámetros)")
    print(f"  {'i':>4} | {'Python X(i)':>16} | {'Java X(i)':>16} | "
          f"{'Python U(i)':>16} | {'Java U(i)':>16}")
    for i, (a, b) in enumerate(zip(primeras_py, primeras_java), start=1):
        iguales = (abs(a["x"] - b["x"]) <= 1e-12
                   and abs(a["u"] - b["u"]) <= 1e-12)
        marca = "" if iguales else "  ← difieren"
        print(f"  {i:>4} | {a['x']:>16.10f} | {b['x']:>16.10f} | "
              f"{a['u']:>16.10f} | {b['u']:>16.10f}{marca}")
    print(f"\n  Candidatos idénticos: {'SÍ ✔' if identicos else 'NO ✘'}")
