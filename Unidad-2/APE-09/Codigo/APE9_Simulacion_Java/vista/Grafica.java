package vista;

import modelo.AceptacionRechazo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * Vista · Gráficas PNG con Java2D (sin librerías externas), igual que en el
 * APE-05 y el APE-06.
 *
 * Genera (mismos nombres que la versión Python; al ejecutarse ambos, prevalece
 * la última ejecución):
 *   · curva_aceptados_rechazados.png → curva f(x) con los candidatos,
 *   · histograma_N{1000,5000,10000}.png → histograma de los aceptados,
 *   · complementaria_curva.png / complementaria_histograma.png → ídem para
 *     la actividad complementaria f(x) = 3x².
 */
public final class Grafica {

    private Grafica() { }

    private static final Color AZUL = new Color(43, 123, 186);    // #2b7bba
    private static final Color ROJO = new Color(214, 39, 40);     // #d62728
    private static final Color GRIS = new Color(127, 127, 127);

    private static Path carpetaImg() throws IOException {
        String env = System.getenv("APE9_IMG");
        Path base = (env != null && !env.isEmpty())
                ? Paths.get(env)
                : Paths.get("..", "..", "img").toAbsolutePath().normalize();
        Files.createDirectories(base);
        return base;
    }

    /** Densidad objetivo según la actividad: f(x) = 2x o f(x) = 3x². */
    private static double f(double x, boolean cuadratica) {
        return cuadratica ? AceptacionRechazo.fComplementaria(x)
                          : AceptacionRechazo.fPrincipal(x);
    }

    /**
     * Gráfica del método: candidatos (X, M·U) frente a la curva f(x).
     * El punto queda bajo la curva f cuando U ≤ f(X)/M (aceptado) y sobre
     * ella cuando se rechaza; la envolvente M·g(x) = M delimita el muestreo.
     */
    public static String graficarCurva(AceptacionRechazo.Resultado res, double m,
                                       boolean cuadratica, String titulo,
                                       String archivo) throws IOException {
        int w = 900, h = 500;
        var img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        int x0 = 80, y0 = h - 60, alto = h - 140, ancho = w - x0 - 60;
        double yMax = m * 1.05;

        configurar(g2, w, h, titulo, "Candidato X", "M · U");
        ejes01(g2, x0, y0, alto, ancho, 10, yMax);

        // Envolvente M·g(x) = M (gris punteada)
        int yM = y0 - (int) Math.round(m / yMax * alto);
        g2.setColor(GRIS);
        g2.setStroke(punteada(1.6f, 6f));
        g2.drawLine(x0, yM, x0 + ancho, yM);
        g2.drawString(String.format("Envolvente M·g(x) = %.0f", m), x0 + ancho - 170, yM - 8);

        // Curva objetivo f(x) (roja)
        g2.setColor(ROJO);
        g2.setStroke(new BasicStroke(2.2f));
        int xPrev = x0, yPrev = y0;
        for (int i = 0; i <= 200; i++) {
            double xv = i / 200.0;
            int px = x0 + (int) Math.round(xv * ancho);
            int py = y0 - (int) Math.round(f(xv, cuadratica) / yMax * alto);
            if (i > 0) g2.drawLine(xPrev, yPrev, px, py);
            xPrev = px; yPrev = py;
        }

        // Candidatos: aceptados (puntos azules) y rechazados (equis rojas)
        for (int i = 0; i < res.x.length; i++) {
            int px = x0 + (int) Math.round(res.x[i] * ancho);
            int py = y0 - (int) Math.round(m * res.u[i] / yMax * alto);
            if (res.aceptado[i]) {
                g2.setColor(AZUL);
                g2.fillOval(px - 2, py - 2, 5, 5);
            } else {
                g2.setColor(ROJO);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawLine(px - 3, py - 3, px + 3, py + 3);
                g2.drawLine(px - 3, py + 3, px + 3, py - 3);
            }
        }
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g2.drawString(String.format("Aceptados: %,d (%.2f %%) · Rechazados: %,d · M = %.0f",
                res.na, res.eficiencia, res.nr, m), x0 + 10, y0 - alto + 20);

        Path ruta = carpetaImg().resolve(archivo);
        javax.imageio.ImageIO.write(img, "png", ruta.toFile());
        g2.dispose();
        return ruta.toString();
    }

    /** Histograma (normalizado como densidad) de los aceptados frente a f(x). */
    public static String graficarHistograma(double[] aceptados, int nGenerados,
                                            boolean cuadratica, String titulo,
                                            String archivo) throws IOException {
        int w = 900, h = 500;
        var img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        int x0 = 80, y0 = h - 60, alto = h - 140, ancho = w - x0 - 60;

        int k = 20;                                   // intervalos en [0, 1]
        double anchoBin = 1.0 / k;
        int[] frec = new int[k];
        for (double v : aceptados) {
            int b = (int) Math.min(k - 1, v / anchoBin);
            frec[b]++;
        }
        // densidad del histograma: frec / (n · anchoBin)
        double maxDens = 0;
        double[] dens = new double[k];
        for (int i = 0; i < k; i++) {
            dens[i] = aceptados.length > 0 ? frec[i] / (aceptados.length * anchoBin) : 0;
            maxDens = Math.max(maxDens, dens[i]);
        }
        double yMax = Math.max(maxDens, cuadratica ? 3.3 : 2.2) * 1.10;

        configurar(g2, w, h, titulo, "x", "Densidad");
        ejes01(g2, x0, y0, alto, ancho, 10, yMax);

        // Barras (azules)
        double anchoBarra = ancho / (double) k;
        for (int i = 0; i < k; i++) {
            int altoBarra = (int) Math.round(dens[i] / yMax * alto);
            g2.setColor(AZUL);
            g2.fillRect((int) (x0 + i * anchoBarra + 1), y0 - altoBarra,
                    (int) anchoBarra - 2, altoBarra);
            g2.setColor(Color.BLACK);
            g2.drawRect((int) (x0 + i * anchoBarra + 1), y0 - altoBarra,
                    (int) anchoBarra - 2, altoBarra);
        }

        // Densidad teórica f(x) (roja)
        g2.setColor(ROJO);
        g2.setStroke(new BasicStroke(2.4f));
        int xPrev = x0, yPrev = y0;
        for (int i = 0; i <= 200; i++) {
            double xv = i / 200.0;
            int px = x0 + (int) Math.round(xv * ancho);
            int py = y0 - (int) Math.round(f(xv, cuadratica) / yMax * alto);
            if (i > 0) g2.drawLine(xPrev, yPrev, px, py);
            xPrev = px; yPrev = py;
        }
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g2.drawString(String.format(Locale.ROOT,
                "Aceptados: %,d de N = %,d · barras = densidad empírica · línea roja = f(x)",
                aceptados.length, nGenerados), x0 + 10, y0 - alto + 20);

        Path ruta = carpetaImg().resolve(archivo);
        javax.imageio.ImageIO.write(img, "png", ruta.toFile());
        g2.dispose();
        return ruta.toString();
    }

    /** Marco, título y ejes comunes (igual que en el APE-06). */
    private static void configurar(Graphics2D g2, int w, int h,
                                   String titulo, String ejeX, String ejeY) {
        g2.setColor(new Color(0, 0, 0, 0));
        g2.fillRect(0, 0, w, h);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g2.drawString(titulo, 60, 32);
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g2.drawLine(80, h - 60, w - 40, h - 60);
        g2.drawLine(80, 60, 80, h - 60);
        g2.drawString(ejeX, w / 2 - 10, h - 25);
        var orig = g2.getFontMetrics();
        var rot = g2.getTransform();
        g2.rotate(-Math.PI / 2, 30, h / 2);
        g2.drawString(ejeY, 30 - orig.stringWidth(ejeY) / 2, h / 2);
        g2.setTransform(rot);
    }

    /** Rejilla y marcas del eje x en [0, 1] y del eje y en [0, yMax]. */
    private static void ejes01(Graphics2D g2, int x0, int y0, int alto, int ancho,
                               int divisiones, double yMax) {
        for (int t = 0; t <= divisiones; t++) {
            int x = x0 + (int) (ancho * t / (double) divisiones);
            int y = y0 - (int) (alto * t / (double) divisiones);
            g2.setColor(new Color(230, 230, 230));
            g2.drawLine(x, y0, x, y0 - alto);
            g2.drawLine(x0, y, x0 + ancho, y);
            g2.setColor(Color.BLACK);
            g2.drawString(String.format(Locale.ROOT, "%.1f", t / (double) divisiones),
                    x - 12, y0 + 18);
            g2.drawString(String.format(Locale.ROOT, "%.1f", yMax * t / divisiones),
                    x0 - 40, y + 5);
        }
    }

    private static BasicStroke punteada(float grosor, float patron) {
        return new BasicStroke(grosor, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{patron}, 0f);
    }
}
