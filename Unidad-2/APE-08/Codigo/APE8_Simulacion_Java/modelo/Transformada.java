package modelo;

/**
 * Modelo · Transformada Inversa y estadísticas de la Práctica Nro. 08.
 *
 * Método: generar U ~ U(0,1) y transformarla con la inversa de la
 * distribución acumulada deseada:
 *
 *     X = Fₓ⁻¹(U)
 *
 * Para la exponencial de tasa λ:  F(x) = 1 − e^(−λx)  →  X = −ln(1 − U) / λ
 *
 * Media teórica = 1/λ, Varianza teórica = 1/λ² (Algoritmo 4 de la guía).
 */
public final class Transformada {

    // Parámetros de la guía.
    public static final int N_GUIA = 10_000;          // tamaño de muestra
    public static final double LAMBDA_GUIA = 0.5;     // tasa principal
    public static final double[] TASAS_LAMBDA = {0.5, 1.0, 2.0};

    public static final double MEDIA_UNIFORME_TEO = 0.5;
    public static final double VARIANZA_UNIFORME_TEO = 1.0 / 12.0;

    private Transformada() { }

    /** Verificar que lambda > 0 (paso 2 del Algoritmo 2). */
    public static double validarLambda(double lam) {
        if (lam <= 0) throw new IllegalArgumentException("lambda debe ser mayor que 0");
        return lam;
    }

    /** Aplica X = −ln(1 − U) / λ a un valor uniforme u ∈ [0, 1). */
    public static double transformarInversa(double u, double lam) {
        return -Math.log(1.0 - u) / lam;
    }

    /** Genera n variables exponenciales con la Transformada Inversa. */
    public static double[] generarExponencial(LCG lcg, int n, double lam) {
        validarLambda(lam);
        double[] s = new double[n];
        for (int i = 0; i < n; i++) s[i] = transformarInversa(lcg.siguienteU(), lam);
        return s;
    }

    /** Media aritmética de la muestra. */
    public static double media(double[] v) {
        double s = 0;
        for (double x : v) s += x;
        return s / v.length;
    }

    /** Varianza poblacional (promedio de los cuadrados de las desviaciones). */
    public static double varianza(double[] v) {
        double m = media(v);
        double s = 0;
        for (double x : v) s += (x - m) * (x - m);
        return s / v.length;
    }

    /** |experimental − teórico| / teórico × 100 (Algoritmo 4). */
    public static double errorPorcentual(double experimental, double teorico) {
        return Math.abs(experimental - teorico) / Math.abs(teorico) * 100.0;
    }

    /** Densidad teórica f(x) = λ · e^(−λx), x ≥ 0 (Algoritmo 3). */
    public static double densidadExponencial(double x, double lam) {
        return lam * Math.exp(-lam * x);
    }
}
