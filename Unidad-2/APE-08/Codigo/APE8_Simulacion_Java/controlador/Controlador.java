package controlador;

import modelo.LCG;
import modelo.Transformada;
import vista.Grafica;
import vista.Tabla;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controlador · Coordinación de la Práctica Nro. 08 (patrón MVC).
 *
 * Pasos (guía):
 *  1. Genera 10 000 números uniformes U(0,1) con el LCG y calcula su media
 *     y varianza (Algoritmo 1 · Generar_Uniformes).
 *  2. Aplica la Transformada Inversa X = −ln(1 − U)/λ con λ = 0.5 y muestra
 *     los primeros 10 valores (Algoritmo 2 · Transformada_Inversa).
 *  3. Construye el histograma empírico de X y lo superpone con la densidad
 *     teórica f(x) = λ·e^(−λx) (Algoritmo 3 · Comparar_Distribuciones).
 *  4. Compara las medidas estadísticas experimentales con las teóricas
 *     (media 1/λ, varianza 1/λ²) y calcula los errores porcentuales
 *     (Algoritmo 4 · Comparar_Estadisticas).
 *  5. Repite el experimento con λ = 0.5, 1.0 y 2.0 y completa la tabla de
 *     Resultados Esperados (Algoritmo 5 · Comparar_Valores_Lambda).
 *  6. Compara la secuencia Java contra la secuencia Python (mismos
 *     parámetros) y exporta todos los CSV a la carpeta Resultados/.
 */
public class Controlador {

    public static final int PRIMEROS = 1_000;

    private final long semilla;
    private final int n;
    private final Path carpetaResultados;

    public Controlador(long semilla, int n) {
        this.semilla = semilla;
        this.n = n;
        String env = System.getenv("APE8_RES");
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
        // ---------- Algoritmo 1: variables uniformes ----------
        LCG lcg = new LCG(semilla);
        Tabla.imprimirTitulo("APE-08 · Práctica 08 · Transformada Inversa: "
                + "uniforme y exponencial (JAVA)");
        System.out.printf(Locale.ROOT,
                "Parámetros LCG: a=%d, c=%d, m=%d, X(0)=%d%n",
                LCG.A_GUIA, LCG.C_GUIA, LCG.M_GUIA, semilla);
        long tGen = System.nanoTime();
        double[] secuencia = lcg.generarSecuencia(n);
        double tGenS = (System.nanoTime() - tGen) / 1e9;
        Tabla.imprimirMuestra(secuencia, 10);
        double mU = Transformada.media(secuencia);
        double vU = Transformada.varianza(secuencia);
        Tabla.imprimirEstadisticasU(mU, vU);
        System.out.printf(Locale.ROOT, "  Tiempo de generación de %,d números: %.4f s%n", n, tGenS);

        // ---------- Algoritmo 2: Transformada Inversa (λ = 0.5) ----------
        // LCG nuevo con la misma semilla: la muestra principal de la guía y
        // la fila λ = 0.5 del Algoritmo 5 usan la misma secuencia U(1..N).
        long tExp = System.nanoTime();
        double[] muestra = Transformada.generarExponencial(new LCG(semilla), n,
                Transformada.LAMBDA_GUIA);
        double tExpS = (System.nanoTime() - tExp) / 1e9;
        Tabla.imprimirExponencial(muestra, Transformada.LAMBDA_GUIA, 10);
        System.out.printf(Locale.ROOT, "  Tiempo de la transformación: %.4f s%n", tExpS);

        // ---------- Algoritmo 4: estadísticas experimentales vs teóricas ----------
        double mX = Transformada.media(muestra);
        double vX = Transformada.varianza(muestra);
        double eM = Transformada.errorPorcentual(mX, 1.0 / Transformada.LAMBDA_GUIA);
        double eV = Transformada.errorPorcentual(vX, 1.0 / (Transformada.LAMBDA_GUIA * Transformada.LAMBDA_GUIA));
        Tabla.imprimirEstadisticasX(mX, vX, Transformada.LAMBDA_GUIA, eM, eV);

        // ---------- Algoritmo 5: experimento con diferentes λ ----------
        List<double[]> muestrasLambda = new ArrayList<>();
        List<Tabla.FilaLambda> filas = new ArrayList<>();
        for (double lam : Transformada.TASAS_LAMBDA) {
            LCG l = new LCG(semilla);
            double[] s = Transformada.generarExponencial(l, n, lam);
            muestrasLambda.add(s);
            double m = Transformada.media(s);
            double v = Transformada.varianza(s);
            filas.add(new Tabla.FilaLambda(lam, 1.0 / lam, m,
                    Transformada.errorPorcentual(m, 1.0 / lam),
                    1.0 / (lam * lam), v,
                    Transformada.errorPorcentual(v, 1.0 / (lam * lam))));
        }
        Tabla.imprimirTablaLambda(filas);

        // ---------- Exportación de CSV ----------
        guardarSecuencia();
        guardarExponencial(muestra);
        guardarEstadisticas(mU, vU, mX, vX, eM, eV);
        guardarTablaLambda(filas);

        // ---------- Gráficas (Algoritmos 1, 3 y 5) ----------
        if (!sinGraficas) {
            try {
                double[] lambdas = Transformada.TASAS_LAMBDA;
                String r1 = Grafica.graficarUniforme(secuencia,
                        "Distribución uniforme U(0,1): histograma de 10 000 números");
                String r2 = Grafica.graficarExponencial(muestra, Transformada.LAMBDA_GUIA,
                        String.format(Locale.ROOT,
                                "Exponencial(λ = %.1f): histograma empírico vs densidad teórica",
                                Transformada.LAMBDA_GUIA));
                String r3 = Grafica.graficarComparacionLambda(muestrasLambda, lambdas,
                        "Efecto de λ en la distribución exponencial");
                System.out.println();
                System.out.println("Gráficas guardadas en:");
                System.out.println("  " + r1);
                System.out.println("  " + r2);
                System.out.println("  " + r3);
            } catch (IOException e) {
                System.out.println("(Aviso) No se pudieron generar las gráficas: " + e.getMessage());
            }
        }

        // ---------- Comparación Java vs Python ----------
        compararConPython();
        mezclarPython(filas);
        Tabla.imprimirTablaLambda(filas);
        guardarTablaMezclada(filas);

        System.out.println();
        System.out.println("Resultados Java guardados en: " + carpetaResultados);
        System.out.println("=".repeat(70));
        System.out.println("Fin de la ejecución (Java)");
        System.out.println("=".repeat(70));
    }

    // ------------------------------------------------------------------
    // Exportación de CSV
    // ------------------------------------------------------------------
    private void guardarSecuencia() {
        LCG lcg = new LCG(semilla);
        List<String> lineas = new ArrayList<>();
        lineas.add("i,u_i");
        for (int i = 0; i < PRIMEROS; i++) {
            lineas.add(String.format(Locale.ROOT, "%d,%.15f", i + 1, lcg.siguienteU()));
        }
        escribir(carpetaResultados.resolve("java_secuencia.csv"), lineas);
    }

    private void guardarExponencial(double[] muestra) {
        LCG lcg = new LCG(semilla);
        List<String> lineas = new ArrayList<>();
        lineas.add("i,u_i,x_i");
        for (int i = 0; i < PRIMEROS; i++) {
            double u = lcg.siguienteU();
            lineas.add(String.format(Locale.ROOT, "%d,%.15f,%.10f", i + 1, u,
                    Transformada.transformarInversa(u, Transformada.LAMBDA_GUIA)));
        }
        escribir(carpetaResultados.resolve("java_exponencial.csv"), lineas);
    }

    private void guardarEstadisticas(double mU, double vU, double mX, double vX,
                                     double eM, double eV) {
        List<String> lineas = new ArrayList<>();
        lineas.add("muestra,media_experimental,media_teorica,error_medio_pct,"
                + "varianza_experimental,varianza_teorica,error_varianza_pct");
        lineas.add(String.format(Locale.ROOT,
                "uniforme,%.6f,0.500000,0.000000,%.6f,0.083333,%.3f",
                mU, vU, Transformada.errorPorcentual(vU, 1.0 / 12.0)));
        lineas.add(String.format(Locale.ROOT,
                "exponencial_lam_%.1f,%.6f,%.6f,%.3f,%.6f,%.6f,%.3f",
                Transformada.LAMBDA_GUIA, mX, 1.0 / Transformada.LAMBDA_GUIA, eM,
                vX, 1.0 / (Transformada.LAMBDA_GUIA * Transformada.LAMBDA_GUIA), eV));
        escribir(carpetaResultados.resolve("java_estadisticas.csv"), lineas);
    }

    private void guardarTablaLambda(List<Tabla.FilaLambda> filas) {
        List<String> lineas = new ArrayList<>();
        lineas.add("lambda,media_teorica,media_experimental,error_medio_pct,"
                + "varianza_teorica,varianza_experimental,error_varianza_pct");
        for (Tabla.FilaLambda f : filas) {
            lineas.add(String.format(Locale.ROOT,
                    "%.1f,%.6f,%.6f,%.3f,%.6f,%.6f,%.3f",
                    f.lam, f.mTeo, f.mExp, f.eM, f.vTeo, f.vExp, f.eV));
        }
        escribir(carpetaResultados.resolve("java_tabla_lambda.csv"), lineas);
    }

    private void guardarTablaMezclada(List<Tabla.FilaLambda> filas) {
        List<String> lineas = new ArrayList<>();
        lineas.add("lambda,media_teorica,media_python,error_medio_python_pct,"
                + "varianza_python,error_varianza_python_pct,"
                + "media_java,error_medio_java_pct,varianza_java,error_varianza_java_pct");
        for (Tabla.FilaLambda f : filas) {
            String pyM = "", pyEM = "", pyV = "", pyEV = "";
            if (f.pyM != null) {
                pyM = String.format(Locale.ROOT, "%.6f", f.pyM);
                pyEM = String.format(Locale.ROOT, "%.3f", f.pyEM);
                pyV = String.format(Locale.ROOT, "%.6f", f.pyV);
                pyEV = String.format(Locale.ROOT, "%.3f", f.pyEV);
            }
            lineas.add(String.format(Locale.ROOT,
                    "%.1f,%.6f,%s,%s,%s,%s,%.6f,%.3f,%.6f,%.3f",
                    f.lam, f.mTeo, pyM, pyEM, pyV, pyEV, f.mExp, f.eM, f.vExp, f.eV));
        }
        escribir(carpetaResultados.resolve("tabla_lambda_python_java.csv"), lineas);
    }

    // ------------------------------------------------------------------
    // Comparación e integración con la versión Python
    // ------------------------------------------------------------------
    private void compararConPython() {
        Path ruta = carpetaResultados.resolve("python_secuencia.csv");
        if (!Files.exists(ruta)) {
            System.out.println("\n(Aviso) Ejecuta primero la versión Python para comparar secuencias:");
            System.out.println("        cd ../APE8_Simulacion && python3 main.py");
            return;
        }
        double[] valoresPython = leerCsvU(ruta);
        LCG lcg = new LCG(semilla);
        int nCmp = Math.min(PRIMEROS, Math.min(valoresPython.length, PRIMEROS));
        int iguales = 0;
        List<String> lineas = new ArrayList<>();
        lineas.add("i,python_u_i,java_u_i,iguales");
        for (int i = 0; i < nCmp; i++) {
            double uJava = lcg.siguienteU();
            boolean ig = Math.abs(uJava - valoresPython[i]) <= 1e-12;
            if (ig) iguales++;
            lineas.add(String.format(Locale.ROOT, "%d,%.10f,%.10f,%s",
                    i + 1, valoresPython[i], uJava, ig));
        }
        boolean identicas = iguales == nCmp;

        // primeros 10 valores de cada lenguaje para la vista
        double[] primerasPy = new double[Math.min(10, nCmp)];
        double[] primerasJa = new double[primerasPy.length];
        LCG l2 = new LCG(semilla);
        for (int i = 0; i < primerasPy.length; i++) {
            primerasPy[i] = valoresPython[i];
            primerasJa[i] = l2.siguienteU();
        }

        Tabla.imprimirComparacionSecuencias(primerasPy, primerasJa, identicas);
        System.out.printf(Locale.ROOT, "  (%d de %d valores iguales)%n", iguales, nCmp);

        escribir(carpetaResultados.resolve("comparacion_secuencias.csv"), lineas);
        System.out.println("  Comparación completa guardada en: "
                + carpetaResultados.resolve("comparacion_secuencias.csv"));

        // compara también las variables exponenciales si Python ya las exportó
        Path rutaX = carpetaResultados.resolve("python_exponencial.csv");
        if (!Files.exists(rutaX)) return;
        double[] xPython = leerCsvColumna(rutaX, 2);
        int nX = Math.min(PRIMEROS, Math.min(xPython.length, PRIMEROS));
        LCG l3 = new LCG(semilla);
        int xIguales = 0;
        for (int i = 0; i < nX; i++) {
            double xJava = Transformada.transformarInversa(l3.siguienteU(),
                    Transformada.LAMBDA_GUIA);
            if (Math.abs(xJava - xPython[i]) <= 1e-9) xIguales++;
        }
        System.out.printf(Locale.ROOT,
                "  Variables exponenciales X(i) idénticas: %s (%d de %d)%n",
                xIguales == nX ? "SÍ ✔" : "NO ✘", xIguales, nX);
    }

    /** Añade a la tabla de λ los resultados Python si ya existen en Resultados/. */
    private void mezclarPython(List<Tabla.FilaLambda> filas) {
        Path ruta = carpetaResultados.resolve("python_tabla_lambda.csv");
        if (!Files.exists(ruta)) {
            System.out.println("\n(Aviso) La tabla cruzada se completa al ejecutar también la versión Python.");
            return;
        }
        try (BufferedReader br = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea = br.readLine();                    // cabecera
            Map<String, String[]> datos = new HashMap<>();
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                datos.put(p[0], p);
            }
            for (Tabla.FilaLambda f : filas) {
                String[] p = datos.get(String.format(Locale.ROOT, "%.1f", f.lam));
                if (p != null) {
                    f.pyM = Double.parseDouble(p[2]);
                    f.pyEM = Double.parseDouble(p[3]);
                    f.pyV = Double.parseDouble(p[5]);
                    f.pyEV = Double.parseDouble(p[6]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("(Aviso) No se pudo leer python_tabla_lambda.csv: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    private double[] leerCsvU(Path ruta) { return leerCsvColumna(ruta, 1); }

    private double[] leerCsvColumna(Path ruta, int columna) {
        try (BufferedReader br = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            List<Double> vals = new ArrayList<>();
            String linea = br.readLine();                    // cabecera
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                vals.add(Double.parseDouble(p[columna]));
            }
            double[] out = new double[vals.size()];
            for (int i = 0; i < out.length; i++) out[i] = vals.get(i);
            return out;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ruta + ": " + e.getMessage());
        }
    }

    private void escribir(Path ruta, List<String> lineas) {
        try {
            Files.write(ruta, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("(Aviso) No se pudo escribir " + ruta + ": " + e.getMessage());
        }
    }
}
