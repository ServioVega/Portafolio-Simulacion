import controlador.Controlador;

/**
 * APE-09 · Generación de variables aleatorias mediante el método de
 * aceptación-rechazo de Von Neumann.
 * Asignatura: Simulación · Unidad 2 · Práctica Nro. 09
 *
 * Punto de entrada del programa (patrón MVC):
 *
 *     Modelo       → modelo/LCG.java                  : generador congruencial lineal
 *                    modelo/AceptacionRechazo.java    : método de Von Neumann
 *     Vista        → vista/Tabla.java                 : tablas y mensajes en consola
 *                    vista/Grafica.java               : gráficas PNG (Java2D)
 *     Controlador  → controlador/Controlador.java
 *
 * Uso:
 *     ./ejecutar.sh                        # ejecución completa (guía)
 *     java Main --semilla 67890            # cambia la semilla
 *     java Main --sin-graficas             # no genera las imágenes PNG
 */
public class Main {

    public static void main(String[] args) {
        long semilla = modelo.LCG.SEMILLA_GUIA;
        boolean sinGraficas = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--semilla" -> semilla = Long.parseLong(args[++i]);
                case "--sin-graficas" -> sinGraficas = true;
                default -> {
                    System.out.println("Argumento no reconocido: " + args[i]);
                    System.out.println("Uso: java Main [--semilla X] [--sin-graficas]");
                    return;
                }
            }
        }

        new controlador.Controlador(semilla).ejecutar(sinGraficas);
    }
}
