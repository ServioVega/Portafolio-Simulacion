"""
Controlador · Coordinación de la Práctica Nro. 09 (patrón MVC).

Pasos que ejecuta (siguiendo la guía):

  1. Aplica el algoritmo de aceptación-rechazo de Von Neumann a la
     distribución objetivo f(x) = 2x con la propuesta uniforme g(x) = 1
     y M = 2, para N = 1 000, 5 000 y 10 000 candidatos.
  2. Registra las tasas de aceptación y compara la eficiencia
     experimental de cada N con la teórica (1/M)·100 = 50 %.
  3. Genera la gráfica de la curva con los valores aceptados y
     rechazados, y el histograma de los aceptados para cada N.
  4. Repite el experimento para la actividad complementaria
     f(x) = 3x² (M = 3, criterio U ≤ X², ET = 33.33 %).
  5. Compara los candidatos generados en Python con los de Java
     (mismos parámetros) y mezcla las tablas cruzadas.
  6. Exporta los CSV a la carpeta Resultados/.
"""

import csv
import os

from Modelo import aceptacion_rechazo as ar
from Modelo.lcg import A_GUIA, C_GUIA, M_GUIA, SEMILLA_GUIA, LCG
from Vista import grafica, tabla

RAIZ_APE = os.path.dirname(os.path.abspath(__file__))   # .../APE-09/Codigo/APE9_Simulacion/Controlador
CARPETA_RESULTADOS = os.path.join(RAIZ_APE, "..", "..", "..", "Resultados")
CARPETA_IMG = os.path.join(RAIZ_APE, "..", "..", "..", "img")

NIVEL_N = [1_000, 5_000, 10_000]          # tamaños de la guía
SEMILLAS = [12345, 67890, 246810, 13579, 999983]   # experimento por semilla
N_SEMILLAS = 5_000
PRIMEROS = 1_000                          # candidatos usados en la comparación Python/Java


class Controlador:
    def __init__(self, semilla=SEMILLA_GUIA):
        self.semilla = semilla
        os.makedirs(CARPETA_RESULTADOS, exist_ok=True)

    # ------------------------------------------------------------------
    def ejecutar(self, sin_graficas=False):
        tabla.imprimir_titulo("APE-09 · Práctica 09 · Aceptación-rechazo de Von "
                              "Neumann (PYTHON)")
        print(f"Parámetros LCG: a={A_GUIA}, c={C_GUIA}, m={M_GUIA:,}, "
              f"X(0)={self.semilla}")

        # ---------- Experimento principal: f(x) = 2x, g(x) = 1, M = 2 ----------
        print("\nDistribución objetivo f(x) = 2x · propuesta g(x) = 1 · M = 2")
        resultados = self._experimento(ar.M_PRINCIPAL, cuadratica=False,
                                       etiqueta="f(x) = 2x")
        tabla.imprimir_tabla_aceptacion(
            resultados["filas"], 100.0 / ar.M_PRINCIPAL,
            "Tabla de Resultados Esperados: aceptación-rechazo (Python)")
        tabla.imprimir_candidatos(resultados["filas"][0]["candidatos"])

        # ---------- Actividad complementaria: f(x) = 3x², M = 3 ----------
        print("\nActividad complementaria: f(x) = 3x² · g(x) = 1 · M = 3")
        resultados_comp = self._experimento(ar.M_COMPLEMENTARIA, cuadratica=True,
                                            etiqueta="f(x) = 3x²")
        tabla.imprimir_tabla_aceptacion(
            resultados_comp["filas"], 100.0 / ar.M_COMPLEMENTARIA,
            "Tabla de la actividad complementaria: f(x) = 3x² (Python)")

        # ---------- Experimento por semillas ----------
        filas_sem = self._eficiencia_por_semilla()
        tabla.imprimir_eficiencia_por_semilla(filas_sem, 50.0)

        # ---------- Exportación de CSV ----------
        self._guardar_tablas(resultados, resultados_comp, filas_sem)

        # ---------- Gráficas ----------
        if not sin_graficas:
            try:
                rutas = []
                rutas.append(grafica.graficar_curva(
                    resultados["filas"][0], ar.f_principal, ar.M_PRINCIPAL,
                    "f(x) = 2x",
                    "Aceptación-rechazo de Von Neumann: curva f(x) = 2x y "
                    "candidatos (N = 1 000)",
                    "curva_aceptados_rechazados.png"))
                for fila in resultados["filas"]:
                    rutas.append(grafica.graficar_histograma(
                        fila["aceptados"], fila["n"], ar.f_principal, "f(x) = 2x",
                        f"Histograma de los valores aceptados (N = {fila['n']:,})",
                        f"histograma_N{fila['n']}.png"))
                rutas.append(grafica.graficar_eficiencia(resultados["filas"],
                                                          ar.M_PRINCIPAL))
                rutas.append(grafica.graficar_curva(
                    resultados_comp["filas"][0], ar.f_complementaria,
                    ar.M_COMPLEMENTARIA, "f(x) = 3x²",
                    "Actividad complementaria: curva f(x) = 3x² y candidatos "
                    "(N = 1 000)",
                    "complementaria_curva.png"))
                fila_comp = resultados_comp["filas"][-1]
                rutas.append(grafica.graficar_histograma(
                    fila_comp["aceptados"], fila_comp["n"], ar.f_complementaria,
                    "f(x) = 3x²",
                    f"Histograma complementario de los aceptados "
                    f"(N = {fila_comp['n']:,})",
                    "complementaria_histograma.png"))
                print("\nGráficas guardadas en:")
                for r in rutas:
                    print(f"  {os.path.normpath(r)}")
            except Exception as e:                     # servidor sin entorno gráfico, etc.
                print(f"\n(Aviso) No se pudieron generar las gráficas: {e}")

        # ---------- Comparación Python vs Java ----------
        self._comparar_con_java(resultados["filas"][0]["candidatos"])

        tabla.imprimir_titulo("Fin de la ejecución (Python)")

    # ------------------------------------------------------------------
    def _experimento(self, m, cuadratica, etiqueta):
        """Ejecuta el algoritmo para cada N de la guía con un LCG nuevo."""
        filas = []
        for n in NIVEL_N:
            lcg = LCG(semilla=self.semilla)
            res = ar.generar(lcg, n, m, cuadratica=cuadratica)
            filas.append({"n": n, "candidatos": res["candidatos"],
                          "aceptados": res["aceptados"], "na": res["na"],
                          "nr": res["nr"], "eficiencia": res["eficiencia"]})
            print(f"  {etiqueta} · N = {n:>6,} → aceptados = {res['na']:>6,}  "
                  f"rechazados = {res['nr']:>6,}  E = {res['eficiencia']:.2f} %")
        return {"filas": filas}

    def _eficiencia_por_semilla(self):
        """Experimento adicional: N fijo y cinco semillas distintas."""
        print()
        filas = []
        for semilla in SEMILLAS:
            lcg = LCG(semilla=semilla)
            res = ar.generar(lcg, N_SEMILLAS, ar.M_PRINCIPAL)
            filas.append({"semilla": semilla, "n": N_SEMILLAS, "na": res["na"],
                          "eficiencia": res["eficiencia"]})
            print(f"  Semilla {semilla:>7,} → aceptados = {res['na']:>6,}  "
                  f"E = {res['eficiencia']:.2f} %")
        return filas

    # ------------------------------------------------------------------
    def _guardar_tablas(self, resultados, resultados_comp, filas_sem):
        """CSV propios, tabla cruzada con Java y candidatos para comparar."""
        # tablas propias (que lee la versión Java para mezclar la tabla)
        for datos, nombre in ((resultados["filas"], "python_tabla_aceptacion.csv"),
                              (resultados_comp["filas"], "python_tabla_complementaria.csv")):
            with open(os.path.join(CARPETA_RESULTADOS, nombre), "w",
                      newline="", encoding="utf-8") as f:
                w = csv.writer(f)
                w.writerow(["n", "aceptados", "rechazados", "eficiencia"])
                for x in datos:
                    w.writerow([x["n"], x["na"], x["nr"], f"{x['eficiencia']:.2f}"])

        # experimento por semillas
        with open(os.path.join(CARPETA_RESULTADOS, "python_eficiencia_por_semilla.csv"),
                  "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["semilla", "n", "aceptados", "eficiencia"])
            for x in filas_sem:
                w.writerow([x["semilla"], x["n"], x["na"], f"{x['eficiencia']:.2f}"])

        # tablas cruzadas con Java (si ya se ejecutó)
        self._mezclar_java(resultados["filas"], "java_tabla_aceptacion.csv",
                           "tabla_aceptacion_python_java.csv",
                           100.0 / ar.M_PRINCIPAL)
        self._mezclar_java(resultados_comp["filas"], "java_tabla_complementaria.csv",
                           "tabla_complementaria_python_java.csv",
                           100.0 / ar.M_COMPLEMENTARIA)

        # primeros 1000 candidatos de la distribución principal
        fila0 = resultados["filas"][0]
        with open(os.path.join(CARPETA_RESULTADOS, "python_candidatos.csv"), "w",
                  newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["i", "x_i", "u_i", "r_i", "aceptado"])
            for i, c in enumerate(fila0["candidatos"][:PRIMEROS], start=1):
                w.writerow([i, f"{c['x']:.15f}", f"{c['u']:.15f}",
                            f"{c['r']:.15f}", c["aceptado"]])
        print(f"\nResultados Python guardados en: {os.path.normpath(CARPETA_RESULTADOS)}")

    def _mezclar_java(self, filas_py, nombre_java, nombre_salida, teorica):
        """Añade las columnas Java a la tabla cruzada si ya existen."""
        ruta = os.path.join(CARPETA_RESULTADOS, nombre_java)
        datos = {}
        if os.path.exists(ruta):
            with open(ruta, newline="", encoding="utf-8") as f:
                for row in csv.DictReader(f):
                    datos[int(row["n"])] = row
        with open(os.path.join(CARPETA_RESULTADOS, nombre_salida), "w",
                  newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["n", "python_aceptados", "python_rechazados",
                        "python_eficiencia", "java_aceptados", "java_rechazados",
                        "java_eficiencia", "eficiencia_teorica"])
            for x in filas_py:
                d = datos.get(x["n"])
                w.writerow([x["n"], x["na"], x["nr"], f"{x['eficiencia']:.2f}",
                            d["aceptados"] if d else "",
                            d["rechazados"] if d else "",
                            d["eficiencia"] if d else "",
                            f"{teorica:.2f}"])

    # ------------------------------------------------------------------
    def _comparar_con_java(self, candidatos_py):
        """Compara los primeros candidatos con los exportados por Java."""
        ruta = os.path.join(CARPETA_RESULTADOS, "java_candidatos.csv")
        if not os.path.exists(ruta):
            print("\n(Aviso) Ejecuta primero la versión Java para comparar candidatos:")
            print("        cd Codigo/APE9_Simulacion_Java && ./compilar.sh && ./ejecutar.sh")
            return
        with open(ruta, newline="", encoding="utf-8") as f:
            vals_java = [row for row in csv.DictReader(f)]
        n_cmp = min(PRIMEROS, len(vals_java), len(candidatos_py))
        identicos = all(
            abs(candidatos_py[i]["x"] - float(vals_java[i]["x_i"])) <= 1e-12
            and abs(candidatos_py[i]["u"] - float(vals_java[i]["u_i"])) <= 1e-12
            for i in range(n_cmp)
        )
        tabla.imprimir_comparacion_candidatos(
            candidatos_py[:min(n_cmp, 10)],
            [{"x": float(v["x_i"]), "u": float(v["u_i"])} for v in vals_java[:min(n_cmp, 10)]],
            identicos)

        ruta_sal = os.path.join(CARPETA_RESULTADOS, "comparacion_secuencias.csv")
        with open(ruta_sal, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["i", "python_x_i", "java_x_i", "python_u_i", "java_u_i",
                        "iguales"])
            for i in range(n_cmp):
                px, jx = candidatos_py[i]["x"], float(vals_java[i]["x_i"])
                pu, ju = candidatos_py[i]["u"], float(vals_java[i]["u_i"])
                ig = abs(px - jx) <= 1e-12 and abs(pu - ju) <= 1e-12
                w.writerow([i + 1, f"{px:.10f}", f"{jx:.10f}", f"{pu:.10f}",
                            f"{ju:.10f}", ig])
        print(f"  Comparación completa guardada en: {os.path.normpath(ruta_sal)}")
