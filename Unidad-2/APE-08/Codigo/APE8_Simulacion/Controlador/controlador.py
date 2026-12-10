"""
Controlador · Coordinación de la Práctica Nro. 08 (patrón MVC).

Pasos que ejecuta (siguiendo la guía):

  1. Genera 10 000 números uniformes U(0,1) con el LCG y calcula su media
     y varianza (Algoritmo 1 · Generar_Uniformes).
  2. Aplica la Transformada Inversa X = −ln(1 − U)/λ con λ = 0.5 y muestra
     los primeros 10 valores (Algoritmo 2 · Transformada_Inversa).
  3. Construye el histograma empírico de X y lo superpone con la densidad
     teórica f(x) = λ·e^(−λx) (Algoritmo 3 · Comparar_Distribuciones).
  4. Compara las medidas estadísticas experimentales con las teóricas
     (media 1/λ, varianza 1/λ²) y calcula los errores porcentuales
     (Algoritmo 4 · Comparar_Estadisticas).
  5. Repite el experimento con λ = 0.5, 1.0 y 2.0 y completa la tabla de
     Resultados Esperados (Algoritmo 5 · Comparar_Valores_Lambda).
  6. Compara la secuencia Python contra la secuencia Java (mismos
     parámetros) y exporta todos los CSV a la carpeta Resultados/.
"""

import csv
import os
import time

from Modelo import transformada
from Modelo.lcg import A_GUIA, C_GUIA, M_GUIA, SEMILLA_GUIA, LCG
from Modelo.transformada import (LAMBDA_GUIA, N_GUIA, TASAS_LAMBDA,
                                 error_porcentual, generar_exponencial, media,
                                 varianza)
from Vista import grafica, tabla

RAIZ_APE = os.path.dirname(os.path.abspath(__file__))   # .../APE-08/Codigo/APE8_Simulacion/Controlador
CARPETA_RESULTADOS = os.path.join(RAIZ_APE, "..", "..", "..", "Resultados")

PRIMEROS = 1_000                    # valores usados en la comparación Python/Java


class Controlador:
    def __init__(self, semilla=SEMILLA_GUIA, n=N_GUIA):
        self.semilla = semilla
        self.n = n
        os.makedirs(CARPETA_RESULTADOS, exist_ok=True)

    # ------------------------------------------------------------------
    def ejecutar(self, sin_graficas=False):
        # ---------- Algoritmo 1: variables uniformes ----------
        lcg = LCG(semilla=self.semilla)
        tabla.imprimir_titulo("APE-08 · Práctica 08 · Transformada Inversa: "
                              "uniforme y exponencial (PYTHON)")
        print(f"Parámetros LCG: a={lcg.a}, c={lcg.c}, m={lcg.m}, X(0)={lcg.semilla_inicial}")
        t_gen = time.perf_counter()
        secuencia = lcg.generar_secuencia(self.n)
        t_gen = time.perf_counter() - t_gen
        tabla.imprimir_muestra(secuencia)
        m_u = media(secuencia)
        v_u = varianza(secuencia)
        tabla.imprimir_estadisticas_u(m_u, v_u)
        print(f"  Tiempo de generación de {self.n:,} números: {t_gen:.4f} s")

        # ---------- Algoritmo 2: Transformada Inversa (λ = 0.5) ----------
        # LCG nuevo con la misma semilla: la muestra principal de la guía y
        # la fila λ = 0.5 del Algoritmo 5 usan la misma secuencia U(1..N).
        t_exp = time.perf_counter()
        muestra = generar_exponencial(LCG(semilla=self.semilla), self.n, LAMBDA_GUIA)
        t_exp = time.perf_counter() - t_exp
        tabla.imprimir_exponencial(muestra, LAMBDA_GUIA)
        print(f"  Tiempo de la transformación: {t_exp:.4f} s")

        # ---------- Algoritmo 4: estadísticas experimentales vs teóricas ----------
        m_x = media(muestra)
        v_x = varianza(muestra)
        e_m = error_porcentual(m_x, 1.0 / LAMBDA_GUIA)
        e_v = error_porcentual(v_x, 1.0 / LAMBDA_GUIA ** 2)
        tabla.imprimir_estadisticas_x(m_x, v_x, LAMBDA_GUIA, e_m, e_v)

        # ---------- Algoritmo 5: experimento con diferentes λ ----------
        filas = self._experimento_lambda()
        tabla.imprimir_tabla_lambda(filas)

        # ---------- Exportación de CSV ----------
        self._guardar_secuencia()
        self._guardar_exponencial(muestra)
        self._guardar_estadisticas(m_u, v_u, m_x, v_x, e_m, e_v)
        self._guardar_tabla_lambda(filas)

        # ---------- Gráficas (Algoritmos 1, 3 y 5) ----------
        if not sin_graficas:
            try:
                r1 = grafica.graficar_uniforme(secuencia)
                r2 = grafica.graficar_exponencial(muestra, LAMBDA_GUIA)
                r3 = grafica.graficar_comparacion_lambda(
                    [(f["lam"], f["_muestra"]) for f in filas])
                print(f"\nGráficas guardadas en:\n  {os.path.normpath(r1)}\n"
                      f"  {os.path.normpath(r2)}\n  {os.path.normpath(r3)}")
            except Exception as e:                     # servidor sin entorno gráfico, etc.
                print(f"\n(Aviso) No se pudieron generar las gráficas: {e}")

        # ---------- Comparación Python vs Java ----------
        self._comparar_con_java(secuencia, muestra)
        self._mezclar_java(filas)
        tabla.imprimir_tabla_lambda(filas)
        self._guardar_tabla_mezclada(filas)
        self._guardar_estadisticas_mezcladas(m_u, v_u, m_x, v_x, e_m, e_v)

        tabla.imprimir_titulo("Fin de la ejecución (Python)")

    # ------------------------------------------------------------------
    # Algoritmo 5: experimento con diferentes valores de λ
    # ------------------------------------------------------------------
    def _experimento_lambda(self):
        """Para cada λ de la guía genera una muestra, calcula media y
        varianza experimentales y sus errores porcentuales."""
        filas = []
        for lam in TASAS_LAMBDA:
            lcg = LCG(semilla=self.semilla)
            muestra = generar_exponencial(lcg, self.n, lam)
            m = media(muestra)
            v = varianza(muestra)
            filas.append({
                "lam": lam,
                "m_teo": 1.0 / lam,
                "m_exp": m,
                "e_m": error_porcentual(m, 1.0 / lam),
                "v_teo": 1.0 / lam ** 2,
                "v_exp": v,
                "e_v": error_porcentual(v, 1.0 / lam ** 2),
                "_muestra": muestra,
            })
        return filas

    # ------------------------------------------------------------------
    # Exportación de CSV
    # ------------------------------------------------------------------
    def _guardar_secuencia(self):
        """Primeros 1 000 valores U(i) para la comparación con Java."""
        lcg = LCG(semilla=self.semilla)
        ruta = os.path.join(CARPETA_RESULTADOS, "python_secuencia.csv")
        with open(ruta, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["i", "u_i"])
            for i in range(PRIMEROS):
                w.writerow([i + 1, f"{lcg.siguiente_u():.15f}"])

    def _guardar_exponencial(self, muestra):
        """Primeros 1 000 valores X(i) con su U de origen."""
        lcg = LCG(semilla=self.semilla)
        ruta = os.path.join(CARPETA_RESULTADOS, "python_exponencial.csv")
        with open(ruta, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["i", "u_i", "x_i"])
            for i in range(PRIMEROS):
                u = lcg.siguiente_u()
                w.writerow([i + 1, f"{u:.15f}",
                            f"{transformada.transformar_inversa(u, LAMBDA_GUIA):.10f}"])

    def _guardar_estadisticas(self, m_u, v_u, m_x, v_x, e_m, e_v):
        ruta = os.path.join(CARPETA_RESULTADOS, "python_estadisticas.csv")
        with open(ruta, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["muestra", "media_experimental", "media_teorica",
                        "error_medio_pct", "varianza_experimental",
                        "varianza_teorica", "error_varianza_pct"])
            w.writerow(["uniforme", f"{m_u:.6f}", "0.500000", "0.000000",
                        f"{v_u:.6f}", "0.083333",
                        f"{error_porcentual(v_u, 1.0 / 12.0):.3f}"])
            w.writerow([f"exponencial_lam_{LAMBDA_GUIA}", f"{m_x:.6f}",
                        f"{1.0 / LAMBDA_GUIA:.6f}", f"{e_m:.3f}", f"{v_x:.6f}",
                        f"{1.0 / LAMBDA_GUIA ** 2:.6f}", f"{e_v:.3f}"])

    def _guardar_tabla_lambda(self, filas):
        ruta = os.path.join(CARPETA_RESULTADOS, "python_tabla_lambda.csv")
        with open(ruta, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["lambda", "media_teorica", "media_experimental",
                        "error_medio_pct", "varianza_teorica",
                        "varianza_experimental", "error_varianza_pct"])
            for x in filas:
                w.writerow([x["lam"], f"{x['m_teo']:.6f}", f"{x['m_exp']:.6f}",
                            f"{x['e_m']:.3f}", f"{x['v_teo']:.6f}",
                            f"{x['v_exp']:.6f}", f"{x['e_v']:.3f}"])

    def _guardar_estadisticas_mezcladas(self, m_u, v_u, m_x, v_x, e_m, e_v):
        """Tabla cruzada de estadísticas Python vs Java (usa java_estadisticas.csv
        si la versión Java ya se ejecutó)."""
        ruta = os.path.join(CARPETA_RESULTADOS, "java_estadisticas.csv")
        java = {}
        if os.path.exists(ruta):
            with open(ruta, newline="", encoding="utf-8") as f:
                for row in csv.DictReader(f):
                    java[row["muestra"]] = row
        ruta_sal = os.path.join(CARPETA_RESULTADOS, "estadisticas_python_java.csv")
        with open(ruta_sal, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["muestra", "media_python", "media_java",
                        "varianza_python", "varianza_java", "identicas"])
            for nombre, m_py, v_py in (
                    ("uniforme", m_u, v_u),
                    (f"exponencial_lam_{LAMBDA_GUIA}", m_x, v_x)):
                j = java.get(nombre)
                m_ja = float(j["media_experimental"]) if j else None
                v_ja = float(j["varianza_experimental"]) if j else None
                # los CSV almacenan 6 decimales: comparar con esa resolución
                identicas = (j is not None
                             and round(m_py, 6) == round(m_ja, 6)
                             and round(v_py, 6) == round(v_ja, 6))
                w.writerow([nombre, f"{m_py:.6f}",
                            "" if m_ja is None else f"{m_ja:.6f}",
                            f"{v_py:.6f}",
                            "" if v_ja is None else f"{v_ja:.6f}",
                            "Sí" if identicas else ("No" if j else "(ejecutar Java)")])
        print(f"  Estadísticas cruzadas guardadas en: {os.path.normpath(ruta_sal)}")

    def _guardar_tabla_mezclada(self, filas):
        ruta = os.path.join(CARPETA_RESULTADOS, "tabla_lambda_python_java.csv")
        with open(ruta, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["lambda", "media_teorica", "media_python", "error_medio_python_pct",
                        "varianza_python", "error_varianza_python_pct",
                        "media_java", "error_medio_java_pct",
                        "varianza_java", "error_varianza_java_pct"])
            for x in filas:
                tiene_java = x.get("m_exp_java") is not None
                w.writerow([x["lam"], f"{x['m_teo']:.6f}",
                            f"{x['m_exp']:.6f}", f"{x['e_m']:.3f}",
                            f"{x['v_exp']:.6f}", f"{x['e_v']:.3f}",
                            "" if not tiene_java else f"{x['m_exp_java']:.6f}",
                            "" if not tiene_java else f"{x['e_m_java']:.3f}",
                            "" if not tiene_java else f"{x['v_exp_java']:.6f}",
                            "" if not tiene_java else f"{x['e_v_java']:.3f}"])

    # ------------------------------------------------------------------
    # Comparación e integración con la versión Java
    # ------------------------------------------------------------------
    def _comparar_con_java(self, secuencia_py, muestra_py):
        """Compara los primeros valores con los exportados por el programa Java."""
        ruta = os.path.join(CARPETA_RESULTADOS, "java_secuencia.csv")
        if not os.path.exists(ruta):
            print("\n(Aviso) Ejecuta primero la versión Java para comparar secuencias:")
            print("        cd Codigo/APE8_Simulacion_Java && ./compilar.sh && ./ejecutar.sh")
            return
        with open(ruta, newline="", encoding="utf-8") as f:
            vals_java = [float(row[1]) for row in csv.reader(f) if row[0] != "i"]
        lcg = LCG(semilla=self.semilla)
        vals_py = [lcg.siguiente_u() for _ in range(min(PRIMEROS, len(vals_java)))]
        n_cmp = min(len(vals_py), len(vals_java))
        iguales = sum(1 for i in range(n_cmp)
                      if abs(vals_py[i] - vals_java[i]) <= 1e-12)
        identicas = iguales == n_cmp

        tabla.imprimir_comparacion_secuencias(
            vals_py[:10], vals_java[:10], identicas)
        print(f"  ({iguales} de {n_cmp} valores iguales)")

        ruta_sal = os.path.join(CARPETA_RESULTADOS, "comparacion_secuencias.csv")
        with open(ruta_sal, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["i", "python_u_i", "java_u_i", "iguales"])
            for i in range(n_cmp):
                ig = abs(vals_py[i] - vals_java[i]) <= 1e-12
                w.writerow([i + 1, f"{vals_py[i]:.10f}", f"{vals_java[i]:.10f}", ig])
        print(f"  Comparación completa guardada en: {os.path.normpath(ruta_sal)}")

        # compara también las variables exponenciales si Java ya las exportó
        ruta_x = os.path.join(CARPETA_RESULTADOS, "java_exponencial.csv")
        if not os.path.exists(ruta_x):
            return
        with open(ruta_x, newline="", encoding="utf-8") as f:
            x_java = [float(row[2]) for row in csv.reader(f) if row[0] != "i"]
        n_x = min(PRIMEROS, len(x_java), len(muestra_py))
        x_iguales = sum(1 for i in range(n_x)
                        if abs(muestra_py[i] - x_java[i]) <= 1e-9)
        print(f"  Variables exponenciales X(i) idénticas: "
              f"{'SÍ ✔' if x_iguales == n_x else 'NO ✘'} ({x_iguales} de {n_x})")

    def _mezclar_java(self, filas):
        """Añade a la tabla de λ los resultados Java si ya existen en Resultados/."""
        ruta = os.path.join(CARPETA_RESULTADOS, "java_tabla_lambda.csv")
        if not os.path.exists(ruta):
            print("\n(Aviso) La tabla cruzada se completa al ejecutar también la versión Java.")
            return
        with open(ruta, newline="", encoding="utf-8") as f:
            datos = {row["lambda"]: row for row in csv.DictReader(f)}
        for fila in filas:
            d = datos.get(f"{fila['lam']:.1f}")
            if d:
                fila["m_exp_java"] = float(d["media_experimental"])
                fila["e_m_java"] = float(d["error_medio_pct"])
                fila["v_exp_java"] = float(d["varianza_experimental"])
                fila["e_v_java"] = float(d["error_varianza_pct"])
