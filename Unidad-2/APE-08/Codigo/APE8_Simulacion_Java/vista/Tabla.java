package vista;

/**
 * Vista · Tablas y mensajes en consola para la Práctica Nro. 08.
 */
public final class Tabla {

    private Tabla() { }

    public static void imprimirTitulo(String texto) {
        System.out.println();
        System.out.println("=".repeat(70));
        System.out.println(texto);
        System.out.println("=".repeat(70));
    }

    public static void imprimirSubtitulo(String texto) {
        System.out.println();
        System.out.println("--- " + texto + " ---");
    }

    /** Algoritmo 1: primeros números uniformes y cantidad generada. */
    public static void imprimirMuestra(double[] secuencia, int cantidad) {
        imprimirSubtitulo(String.format("Primeros %d números pseudoaleatorios U(0,1)", cantidad));
        for (int i = 0; i < Math.min(cantidad, secuencia.length); i++) {
            System.out.printf(java.util.Locale.ROOT, "  U(%3d) = %.10f%n", i + 1, secuencia[i]);
        }
        System.out.printf(java.util.Locale.ROOT, "  ... (total generados: %,d)%n", secuencia.length);
    }

    /** Algoritmo 2: primeros 10 valores X y cantidad de datos generados. */
    public static void imprimirExponencial(double[] muestra, double lam, int cantidad) {
        imprimirSubtitulo(String.format(
                java.util.Locale.ROOT,
                "Transformada Inversa: X = −ln(1 − U) / λ  (λ = %.1f)", lam));
        for (int i = 0; i < Math.min(cantidad, muestra.length); i++) {
            System.out.printf(java.util.Locale.ROOT, "  X(%3d) = %.10f%n", i + 1, muestra[i]);
        }
        System.out.printf(java.util.Locale.ROOT,
                "  ... (cantidad de datos generados: %,d)%n", muestra.length);
    }

    /** Estadísticas de la muestra uniforme frente a las teóricas. */
    public static void imprimirEstadisticasU(double mU, double vU) {
        imprimirSubtitulo("Estadísticas de la muestra uniforme U(0,1)");
        System.out.printf(java.util.Locale.ROOT,
                "  Media experimental    = %.6f   (teórica = 0.5)%n", mU);
        System.out.printf(java.util.Locale.ROOT,
                "  Varianza experimental = %.6f   (teórica = 1/12 = 0.083333)%n", vU);
    }

    /** Algoritmo 4: media y varianza experimentales vs teóricas y errores %. */
    public static void imprimirEstadisticasX(double mX, double vX, double lam,
                                             double eM, double eV) {
        imprimirSubtitulo(String.format(java.util.Locale.ROOT,
                "Estadísticas de la muestra exponencial (λ = %.1f)", lam));
        System.out.printf(java.util.Locale.ROOT,
                "  %-22s%14s%12s%12s%n", "Medida", "Experimental", "Teórica", "Error %");
        System.out.printf(java.util.Locale.ROOT,
                "  %-22s%14.6f%12.6f%12.4f%n", "Media (1/λ)", mX, 1.0 / lam, eM);
        System.out.printf(java.util.Locale.ROOT,
                "  %-22s%14.6f%12.6f%12.4f%n", "Varianza (1/λ²)", vX, 1.0 / (lam * lam), eV);
    }

    /** Tabla de Resultados Esperados de la guía (experimento con λ). */
    public static void imprimirTablaLambda(java.util.List<FilaLambda> filas) {
        imprimirSubtitulo("Tabla de Resultados Esperados: experimento con diferentes λ");
        String cab = String.format(java.util.Locale.ROOT,
                "  %5s | %13s | %12s | %9s | %12s | %12s | %9s",
                "λ", "Media teórica", "Media exp.", "Error %", "Var. teórica", "Var. exp.", "Error %");
        System.out.println(cab);
        System.out.println("  " + "-".repeat(cab.length() - 2));
        for (FilaLambda f : filas) {
            System.out.printf(java.util.Locale.ROOT,
                    "  %5.1f | %13.6f | %12.6f | %8.3f%% | %12.6f | %12.6f | %8.3f%%%n",
                    f.lam, f.mTeo, f.mExp, f.eM, f.vTeo, f.vExp, f.eV);
        }
        System.out.println();
        System.out.println("  (Media teórica = 1/λ · Varianza teórica = 1/λ² · error = "
                + "|experimental − teórico| / teórico × 100)");
    }

    /** Fila de la tabla del experimento con λ (con datos Python opcionales). */
    public static class FilaLambda {
        public final double lam, mTeo, mExp, eM, vTeo, vExp, eV;
        public Double pyM, pyEM, pyV, pyEV;   // se rellenan al mezclar con Python
        public FilaLambda(double lam, double mTeo, double mExp, double eM,
                          double vTeo, double vExp, double eV) {
            this.lam = lam; this.mTeo = mTeo; this.mExp = mExp; this.eM = eM;
            this.vTeo = vTeo; this.vExp = vExp; this.eV = eV;
        }
    }

    public static void imprimirComparacionSecuencias(double[] primerasPy,
                                                     double[] primerasJava,
                                                     boolean identicas) {
        imprimirSubtitulo("Comparación Python vs Java (misma semilla y parámetros)");
        System.out.printf(java.util.Locale.ROOT, "  %4s | %18s | %18s%n",
                "i", "Python U(i)", "Java U(i)");
        for (int i = 0; i < Math.min(primerasPy.length, primerasJava.length); i++) {
            boolean ig = Math.abs(primerasPy[i] - primerasJava[i]) <= 1e-12;
            String marca = ig ? "" : "  ← difieren";
            System.out.printf(java.util.Locale.ROOT, "  %4d | %18.10f | %18.10f%s%n",
                    i + 1, primerasPy[i], primerasJava[i], marca);
        }
        System.out.println();
        System.out.println("  Secuencias idénticas: " + (identicas ? "SÍ ✔" : "NO ✘"));
    }
}
