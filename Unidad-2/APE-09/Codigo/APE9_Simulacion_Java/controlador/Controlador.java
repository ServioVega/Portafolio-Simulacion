package controlador;

import modelo.AceptacionRechazo;
import modelo.LCG;
import vista.Grafica;
import vista.Tabla;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controlador · Coordinación de la Práctica Nro. 09 (patrón MVC).
 *
 * Pasos (guía):
 *  1. Aplica el algoritmo de aceptación-rechazo de Von Neumann a la
 *     distribución objetivo f(x) = 2x con la propuesta uniforme g(x) = 1
 *     y M = 2, para N = 1 000, 5 000 y 10 000 candidatos.
 *  2. Registra las tasas de aceptación y compara la eficiencia
 *     experimental de cada N con la teórica (1/M)·100 = 50 %.
 *  3. Genera la gráfica de la curva con los valores aceptados y
 *     rechazados, y el histograma de los aceptados para cada N.
 *  4. Repite el experimento para la actividad complementaria
 *     f(x) = 3x² (M = 3, criterio U ≤ X², ET = 33.33 %).
 *  5. Compara los candidatos generados en Java con los de Python
 *     (mismos parámetros) y mezcla las tablas cruzadas.
 *  6. Exporta los CSV a la carpeta Resultados/.
 */
public class Controlador {

    public static final int[] NIVEL_N = {1_000, 5_000, 10_000};
    public static final long[] SEMILLAS = {12345L, 67890L, 246810L, 13579L, 999983L};
    public static final int N_SEMILLAS = 5_000;
    public static final int PRIMEROS = 1_000;

    private final long semilla;
    private final Path carpetaResultados;

    public Controlador(long semilla) {
        this.semilla = semilla;
        String env = System.getenv("APE9_RES");
        this.carpetaResultados = (env != null && !env.isEmpty())
                ? Paths.get(env)
                : Paths.get("..", "..", "Resultados").toAbsolutePath().normalize();
        try {
            Files.createDirectories(carpetaResultados);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear Resultados/: " + e.getMessage());
        }
    }

    public void ejecutar(boolean sinGraficas) {
        Tabla.imprimirTitulo("APE-09 · Práctica 09 · Aceptación-rechazo de Von "
                + "Neumann (JAVA)");
        System.out.printf(Locale.ROOT, "Parámetros LCG: a=%d, c=%d, m=%,d, X(0)=%d%n",
                LCG.A_GUIA, LCG.C_GUIA, LCG.M_GUIA, semilla);

        // ---------- Experimento principal: f(x) = 2x, g(x) = 1, M = 2 ----------
        System.out.println("\nDistribución objetivo f(x) = 2x · propuesta g(x) = 1 · M = 2");
        List<Tabla.FilaTabla> filas = new ArrayList<>();
        List<AceptacionRechazo.Resultado> resultados = new ArrayList<>();
        for (int n : NIVEL_N) {
            AceptacionRechazo.Resultado r = experimento(n, false, "f(x) = 2x");
            filas.add(new Tabla.FilaTabla(n, r.na, r.nr, r.eficiencia));
            resultados.add(r);
        }
        Tabla.imprimirTablaAceptacion(filas, 100.0 / AceptacionRechazo.M_PRINCIPAL,
                "Tabla de Resultados Esperados: aceptación-rechazo (Java)");
        Tabla.imprimirCandidatos(resultados.get(0), 10);

        // ---------- Actividad complementaria: f(x) = 3x², M = 3 ----------
        System.out.println("\nActividad complementaria: f(x) = 3x² · g(x) = 1 · M = 3");
        List<Tabla.FilaTabla> filasComp = new ArrayList<>();
        List<AceptacionRechazo.Resultado> resultadosComp = new ArrayList<>();
        for (int n : NIVEL_N) {
            AceptacionRechazo.Resultado r = experimento(n, true, "f(x) = 3x²");
            filasComp.add(new Tabla.FilaTabla(n, r.na, r.nr, r.eficiencia));
            resultadosComp.add(r);
        }
        Tabla.imprimirTablaAceptacion(filasComp, 100.0 / AceptacionRechazo.M_COMPLEMENTARIA,
                "Tabla de la actividad complementaria: f(x) = 3x² (Java)");

        // ---------- Experimento por semillas ----------
        List<Tabla.FilaSemilla> filasSem = eficienciaPorSemilla();
        Tabla.imprimirEficienciaPorSemilla(filasSem, 50.0);

        // ---------- Exportación de CSV ----------
        guardarTablas(filas, filasComp, filasSem, resultados.get(0));

        // ---------- Gráficas ----------
        if (!sinGraficas) {
            try {
                List<String> rutas = new ArrayList<>();
                rutas.add(Grafica.graficarCurva(resultados.get(0),
                        AceptacionRechazo.M_PRINCIPAL, false,
                        "Aceptación-rechazo de Von Neumann: curva f(x) = 2x y "
                                + "candidatos (N = 1 000)",
                        "curva_aceptados_rechazados.png"));
                for (int i = 0; i < NIVEL_N.length; i++) {
                    rutas.add(Grafica.graficarHistograma(
                            aceptados(resultados.get(i)), NIVEL_N[i], false,
                            "Histograma de los valores aceptados (N = "
                                    + String.format(Locale.ROOT, "%,d", NIVEL_N[i]) + ")",
                            "histograma_N" + NIVEL_N[i] + ".png"));
                }
                rutas.add(Grafica.graficarCurva(resultadosComp.get(0),
                        AceptacionRechazo.M_COMPLEMENTARIA, true,
                        "Actividad complementaria: curva f(x) = 3x² y candidatos "
                                + "(N = 1 000)",
                        "complementaria_curva.png"));
                rutas.add(Grafica.graficarHistograma(
                        aceptados(resultadosComp.get(resultadosComp.size() - 1)),
                        NIVEL_N[NIVEL_N.length - 1], true,
                        "Histograma complementario de los aceptados (N = "
                                + String.format(Locale.ROOT, "%,d", NIVEL_N[NIVEL_N.length - 1]) + ")",
                        "complementaria_histograma.png"));
                System.out.println("\nGráficas guardadas en:");
                for (String r : rutas) System.out.println("  " + r);
            } catch (Exception e) {
                System.out.println("\n(Aviso) No se pudieron generar las gráficas: " + e.getMessage());
            }
        }

        // ---------- Comparación Java vs Python ----------
        compararConPython(resultados.get(0));

        Tabla.imprimirTitulo("Fin de la ejecución (Java)");
    }

    // ------------------------------------------------------------------
    /** Ejecuta el algoritmo para un N de la guía con un LCG nuevo. */
    private AceptacionRechazo.Resultado experimento(int n, boolean cuadratica, String etiqueta) {
        LCG lcg = new LCG(semilla, LCG.A_GUIA, LCG.C_GUIA, LCG.M_GUIA);
        AceptacionRechazo.Resultado r = AceptacionRechazo.generar(lcg, n,
                cuadratica ? AceptacionRechazo.M_COMPLEMENTARIA
                           : AceptacionRechazo.M_PRINCIPAL,
                cuadratica);
        System.out.printf(Locale.ROOT,
                "  %s · N = %,6d → aceptados = %,6d  rechazados = %,6d  E = %.2f %%%n",
                etiqueta, n, r.na, r.nr, r.eficiencia);
        return r;
    }

    /** Experimento adicional: N fijo y cinco semillas distintas. */
    private List<Tabla.FilaSemilla> eficienciaPorSemilla() {
        System.out.println();
        List<Tabla.FilaSemilla> filas = new ArrayList<>();
        for (long s : SEMILLAS) {
            LCG lcg = new LCG(s, LCG.A_GUIA, LCG.C_GUIA, LCG.M_GUIA);
            AceptacionRechazo.Resultado r = AceptacionRechazo.generar(lcg, N_SEMILLAS,
                    AceptacionRechazo.M_PRINCIPAL, false);
            filas.add(new Tabla.FilaSemilla(s, N_SEMILLAS, r.na, r.eficiencia));
            System.out.printf(Locale.ROOT,
                    "  Semilla %,7d → aceptados = %,6d  E = %.2f %%%n", s, r.na, r.eficiencia);
        }
        return filas;
    }

    /** Valores X de los candidatos aceptados. */
    private static double[] aceptados(AceptacionRechazo.Resultado r) {
        double[] out = new double[r.na];
        int j = 0;
        for (int i = 0; i < r.x.length; i++) {
            if (r.aceptado[i]) out[j++] = r.x[i];
        }
        return out;
    }

    // ------------------------------------------------------------------
    private void guardarTablas(List<Tabla.FilaTabla> filas, List<Tabla.FilaTabla> filasComp,
                               List<Tabla.FilaSemilla> filasSem,
                               AceptacionRechazo.Resultado res0) {
        // tablas propias (que lee la versión Python para mezclar la tabla)
        List<String> lineas = new ArrayList<>();
        lineas.add("n,aceptados,rechazados,eficiencia");
        for (Tabla.FilaTabla f : filas) {
            lineas.add(String.format(Locale.ROOT, "%d,%d,%d,%.2f", f.n(), f.na(), f.nr(),
                    f.eficiencia()));
        }
        escribir(carpetaResultados.resolve("java_tabla_aceptacion.csv"), lineas);

        lineas = new ArrayList<>();
        lineas.add("n,aceptados,rechazados,eficiencia");
        for (Tabla.FilaTabla f : filasComp) {
            lineas.add(String.format(Locale.ROOT, "%d,%d,%d,%.2f", f.n(), f.na(), f.nr(),
                    f.eficiencia()));
        }
        escribir(carpetaResultados.resolve("java_tabla_complementaria.csv"), lineas);

        lineas = new ArrayList<>();
        lineas.add("semilla,n,aceptados,eficiencia");
        for (Tabla.FilaSemilla f : filasSem) {
            lineas.add(String.format(Locale.ROOT, "%d,%d,%d,%.2f", f.semilla(), f.n(),
                    f.na(), f.eficiencia()));
        }
        escribir(carpetaResultados.resolve("java_eficiencia_por_semilla.csv"), lineas);

        // tablas cruzadas con Python (si ya se ejecutó)
        mezclarPython(filas, "python_tabla_aceptacion.csv",
                "tabla_aceptacion_python_java.csv", 100.0 / AceptacionRechazo.M_PRINCIPAL);
        mezclarPython(filasComp, "python_tabla_complementaria.csv",
                "tabla_complementaria_python_java.csv",
                100.0 / AceptacionRechazo.M_COMPLEMENTARIA);

        // primeros 1000 candidatos de la distribución principal
        lineas = new ArrayList<>();
        lineas.add("i,x_i,u_i,r_i,aceptado");
        for (int i = 0; i < Math.min(PRIMEROS, res0.x.length); i++) {
            lineas.add(String.format(Locale.ROOT, "%d,%.15f,%.15f,%.15f,%s",
                    i + 1, res0.x[i], res0.u[i], res0.r[i], res0.aceptado[i]));
        }
        escribir(carpetaResultados.resolve("java_candidatos.csv"), lineas);
        System.out.println("\nResultados Java guardados en: " + carpetaResultados);
    }

    /** Añade las columnas Python a la tabla cruzada si ya existen. */
    private void mezclarPython(List<Tabla.FilaTabla> filas, String nombrePython,
                               String nombreSalida, double teorica) {
        Path ruta = carpetaResultados.resolve(nombrePython);
        if (!Files.exists(ruta)) return;
        var datos = new java.util.HashMap<Integer, String[]>();
        try (BufferedReader br = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea = br.readLine();                    // cabecera
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                datos.put(Integer.parseInt(p[0]), p);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("(Aviso) No se pudo leer " + nombrePython + ": " + e.getMessage());
            return;
        }
        List<String> lineas = new ArrayList<>();
        lineas.add("n,python_aceptados,python_rechazados,python_eficiencia,"
                + "java_aceptados,java_rechazados,java_eficiencia,eficiencia_teorica");
        for (Tabla.FilaTabla f : filas) {
            String[] p = datos.get(f.n());
            lineas.add(String.format(Locale.ROOT, "%d,%s,%s,%s,%d,%d,%.2f,%.2f",
                    f.n(),
                    p[1], p[2], p[3],
                    f.na(), f.nr(), f.eficiencia(), teorica));
        }
        escribir(carpetaResultados.resolve(nombreSalida), lineas);
    }

    // ------------------------------------------------------------------
    /** Compara los primeros candidatos con los exportados por Python. */
    private void compararConPython(AceptacionRechazo.Resultado res) {
        Path ruta = carpetaResultados.resolve("python_candidatos.csv");
        if (!Files.exists(ruta)) {
            System.out.println("\n(Aviso) Ejecuta primero la versión Python para comparar candidatos:");
            System.out.println("        cd ../APE9_Simulacion && python3 main.py");
            return;
        }
        double[] xPy, uPy;
        try (BufferedReader br = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            List<Double> xs = new ArrayList<>(), us = new ArrayList<>();
            String linea = br.readLine();                    // cabecera
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                xs.add(Double.parseDouble(p[1]));
                us.add(Double.parseDouble(p[2]));
            }
            xPy = new double[xs.size()];
            uPy = new double[us.size()];
            for (int i = 0; i < xPy.length; i++) xPy[i] = xs.get(i);
            for (int i = 0; i < uPy.length; i++) uPy[i] = us.get(i);
        } catch (IOException | NumberFormatException e) {
            System.out.println("(Aviso) No se pudo leer python_candidatos.csv: " + e.getMessage());
            return;
        }
        int nCmp = Math.min(PRIMEROS, Math.min(xPy.length, res.x.length));
        boolean identicos = true;
        for (int i = 0; i < nCmp; i++) {
            if (Math.abs(res.x[i] - xPy[i]) > 1e-12
                    || Math.abs(res.u[i] - uPy[i]) > 1e-12) { identicos = false; break; }
        }
        Tabla.imprimirComparacion(xPy, uPy, res.x, res.u, identicos);

        List<String> lineas = new ArrayList<>();
        lineas.add("i,python_x_i,java_x_i,python_u_i,java_u_i,iguales");
        for (int i = 0; i < nCmp; i++) {
            boolean ig = Math.abs(res.x[i] - xPy[i]) <= 1e-12
                    && Math.abs(res.u[i] - uPy[i]) <= 1e-12;
            lineas.add(String.format(Locale.ROOT, "%d,%.10f,%.10f,%.10f,%.10f,%s",
                    i + 1, xPy[i], res.x[i], uPy[i], res.u[i], ig));
        }
        escribir(carpetaResultados.resolve("comparacion_secuencias.csv"), lineas);
        System.out.println("  Comparación completa guardada en: " + carpetaResultados
                .resolve("comparacion_secuencias.csv"));
    }

    private void escribir(Path ruta, List<String> lineas) {
        try {
            Files.write(ruta, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("(Aviso) No se pudo escribir " + ruta + ": " + e.getMessage());
        }
    }
}
