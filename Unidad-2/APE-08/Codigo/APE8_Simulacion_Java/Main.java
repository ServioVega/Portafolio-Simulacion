import controlador.Controlador;

/**
 * APE-08 · Generación de variables aleatorias mediante el método de
 * Transformada Inversa (distribuciones uniforme y exponencial).
 * Asignatura: Simulación · Unidad 2 · Práctica Nro. 08
 *
 * Punto de entrada del programa (patrón MVC):
 *
 *     Modelo       → modelo/LCG.java          : generador congruencial lineal
 *                    modelo/Transformada.java : Transformada Inversa y estadísticas
 *     Vista        → vista/Grafica.java       : histogramas y comparación de λ
 *                    vista/Tabla.java         : tablas y mensajes en consola
 *     Controlador  → controlador/Controlador.java : coordinación y CSV
 *
 * Uso:
 *     ./ejecutar.sh                        # ejecución completa (guía)
 *     java Main --semilla 67890            # cambia la semilla del experimento
 *     java Main --sin-graficas             # omite las imágenes PNG
 */
public class Main {

    public static void main(String[] args) {
        long semilla = modelo.LCG.SEMILLA_GUIA;
        int n = modelo.Transformada.N_GUIA;
        boolean sinGraficas = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--semilla" -> semilla = Long.parseLong(args[++i]);
                case "--n" -> n = Integer.parseInt(args[++i]);
                case "--sin-graficas" -> sinGraficas = true;
                default -> {
                    System.out.println("Argumento no reconocido: " + args[i]);
                    System.out.println("Uso: java Main [--semilla X] [--n N] [--sin-graficas]");
                    return;
                }
            }
        }

        new Controlador(semilla, n).ejecutar(sinGraficas);
    }
}
