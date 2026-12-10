package modelo;

/**
 * Modelo · Método de aceptación-rechazo de Von Neumann (Práctica Nro. 09).
 *
 * Actividad principal:
 *     Distribución objetivo:    f(x) = 2x,   0 ≤ x ≤ 1
 *     Distribución propuesta:    g(x) = 1,    0 ≤ x ≤ 1  (uniforme)
 *     Constante de aceptación:  M = max f(x)/g(x) = 2
 *     Criterio de aceptación:   U ≤ R = f(X)/(M·g(X))  (equivalente a U ≤ X)
 *     Eficiencia:               E  = (NA/NG)·100
 *     Eficiencia teórica:       ET = (1/M)·100 = 50 %
 *
 * Actividad complementaria:
 *     f(x) = 3x²,  M = 3,  criterio U ≤ X²,  ET = 33.33 %
 *
 * Implementación idéntica (paso a paso) a la versión Python para que ambas
 * produzcan exactamente los mismos candidatos con los mismos parámetros.
 */
public final class AceptacionRechazo {

    private AceptacionRechazo() { }

    /** Constante de la actividad principal: M = max f(x)/g(x) = 2. */
    public static final double M_PRINCIPAL = 2.0;
    /** Constante de la actividad complementaria: M = max f(x)/g(x) = 3. */
    public static final double M_COMPLEMENTARIA = 3.0;

    /** Densidad objetivo de la actividad principal: f(x) = 2x, 0 ≤ x ≤ 1. */
    public static double fPrincipal(double x) {
        return 2.0 * x;
    }

    /** Densidad objetivo de la actividad complementaria: f(x) = 3x², 0 ≤ x ≤ 1. */
    public static double fComplementaria(double x) {
        return 3.0 * x * x;
    }

    /** Densidad propuesta (uniforme en [0, 1]): g(x) = 1. */
    public static double g(double x) {
        return 1.0;
    }

    /**
     * Algoritmo ACEPTACION_RECHAZO de la guía (pasos 5.1 a 5.6).
     *
     * Repite n veces (n = NG, número de candidatos generados):
     *   5.1  genera X aleatorio entre 0 y 1 (candidato con densidad g),
     *   5.2  genera U aleatorio entre 0 y 1,
     *   5.3  calcula f(X) = 2·X (o 3·X² en la actividad complementaria),
     *   5.4  calcula g(X) = 1,
     *   5.5  calcula R = f(X)/(M·g(X)),
     *   5.6  si U ≤ R acepta X (NA+1); en caso contrario lo rechaza (NR+1).
     */
    public static Resultado generar(LCG lcg, int n, double m, boolean cuadratica) {
        double[] x = new double[n];
        double[] u = new double[n];
        double[] r = new double[n];
        boolean[] aceptado = new boolean[n];
        int na = 0;
        for (int i = 0; i < n; i++) {
            x[i] = lcg.siguienteU();                                    // 5.1
            u[i] = lcg.siguienteU();                                    // 5.2
            double fx = cuadratica ? fComplementaria(x[i]) : fPrincipal(x[i]);  // 5.3
            r[i] = fx / (m * g(x[i]));                                   // 5.5
            aceptado[i] = u[i] <= r[i];                                   // 5.6
            if (aceptado[i]) na++;
        }
        double eficiencia = n > 0 ? 100.0 * na / n : 0.0;
        return new Resultado(x, u, r, aceptado, na, n - na, eficiencia, 100.0 / m);
    }

    /** Resultado del experimento: candidatos, contadores y eficiencias. */
    public static final class Resultado {
        public final double[] x, u, r;
        public final boolean[] aceptado;
        public final int na, nr;
        public final double eficiencia, eficienciaTeorica;

        Resultado(double[] x, double[] u, double[] r, boolean[] aceptado,
                  int na, int nr, double eficiencia, double eficienciaTeorica) {
            this.x = x; this.u = u; this.r = r; this.aceptado = aceptado;
            this.na = na; this.nr = nr;
            this.eficiencia = eficiencia; this.eficienciaTeorica = eficienciaTeorica;
        }
    }
}
