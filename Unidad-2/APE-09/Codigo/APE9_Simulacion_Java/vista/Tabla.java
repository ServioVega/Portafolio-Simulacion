package vista;

import java.util.List;
import java.util.Locale;

/**
 * Vista · Tablas y mensajes en consola para la Práctica Nro. 09.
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

    /** Muestra los primeros candidatos con su criterio de aceptación. */
    public static void imprimirCandidatos(modelo.AceptacionRechazo.Resultado res, int cantidad) {
        imprimirSubtitulo("Primeros " + cantidad + " candidatos (R = f(X)/(M·g(X)))");
        System.out.printf(Locale.ROOT, "  %4s | %14s | %14s | %10s | ¿U ≤ R?%n",
                "i", "X", "U", "R");
        for (int i = 0; i < cantidad && i < res.x.length; i++) {
            System.out.printf(Locale.ROOT, "  %4d | %14.10f | %14.10f | %10.6f | %s%n",
                    i + 1, res.x[i], res.u[i], res.r[i],
                    res.aceptado[i] ? "acepta" : "rechaza");
        }
        System.out.printf(Locale.ROOT, "  ... (total de candidatos: %,d)%n", res.x.length);
    }

    /**
     * Tabla de Resultados Esperados de la guía: candidatos, aceptados,
     * rechazados y eficiencia, frente a la eficiencia teórica.
     */
    public static void imprimirTablaAceptacion(List<FilaTabla> filas, double teorica,
                                               String titulo) {
        imprimirSubtitulo(titulo);
        System.out.printf(Locale.ROOT,
                "  %10s | %10s | %10s | %7s | %6s | %6s%n",
                "N", "Aceptados", "Rechazados", "E (%)", "ET (%)", "E−ET");
        System.out.println("  " + "-".repeat(62));
        for (FilaTabla f : filas) {
            System.out.printf(Locale.ROOT, "  %,10d | %,10d | %,10d | %7.2f | %6.2f | %+6.2f%n",
                    f.n, f.na, f.nr, f.eficiencia, teorica, f.eficiencia - teorica);
        }
    }

    /** Experimento adicional: eficiencia con el mismo N y distintas semillas. */
    public static void imprimirEficienciaPorSemilla(List<FilaSemilla> filas, double teorica) {
        imprimirSubtitulo(String.format("Eficiencia según la semilla (f(x) = 2x, N = %,d)",
                filas.get(0).n));
        System.out.printf(Locale.ROOT, "  %9s | %10s | %7s | %6s%n",
                "Semilla", "Aceptados", "E (%)", "ET (%)");
        System.out.println("  " + "-".repeat(45));
        for (FilaSemilla f : filas) {
            System.out.printf(Locale.ROOT, "  %,9d | %,10d | %7.2f | %6.2f%n",
                    f.semilla, f.na, f.eficiencia, teorica);
        }
    }

    /** Compara los primeros candidatos X(i), U(i) de ambos lenguajes. */
    public static void imprimirComparacion(double[] xPy, double[] uPy,
                                           double[] xJava, double[] uJava, boolean identicos) {
        imprimirSubtitulo("Comparación Python vs Java (misma semilla y parámetros)");
        System.out.printf(Locale.ROOT, "  %4s | %16s | %16s | %16s | %16s%n",
                "i", "Python X(i)", "Java X(i)", "Python U(i)", "Java U(i)");
        int n = Math.min(Math.min(xPy.length, xJava.length), 10);
        for (int i = 0; i < n; i++) {
            boolean iguales = Math.abs(xPy[i] - xJava[i]) <= 1e-12
                    && Math.abs(uPy[i] - uJava[i]) <= 1e-12;
            String marca = iguales ? "" : "  ← difieren";
            System.out.printf(Locale.ROOT, "  %4d | %16.10f | %16.10f | %16.10f | %16.10f%s%n",
                    i + 1, xPy[i], xJava[i], uPy[i], uJava[i], marca);
        }
        System.out.println();
        System.out.println("  Candidatos idénticos: " + (identicos ? "SÍ ✔" : "NO ✘"));
    }

    /** Fila de la tabla de aceptación (n, aceptados, rechazados, eficiencia). */
    public record FilaTabla(int n, int na, int nr, double eficiencia) { }

    /** Fila del experimento por semillas. */
    public record FilaSemilla(long semilla, int n, int na, double eficiencia) { }
}
