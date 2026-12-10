package vista;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Vista · Gráficas PNG con Java2D (sin librerías externas), igual que en
 * los APE-05 y APE-06.
 *
 * Genera (Algoritmos 1, 3 y 5 de la guía):
 *   · histograma_uniforme.png            → muestra U(0,1),
 *   · exponencial_histograma_teorica.png → histograma de X vs densidad teórica,
 *   · comparacion_lambda.png             → efecto de λ = 0.5, 1.0, 2.0.
 */
public final class Grafica {

    private static final java.awt.Color AZUL = new java.awt.Color(43, 123, 186);
    private static final java.awt.Color ROJO = new java.awt.Color(214, 39, 40);
    private static final java.awt.Color[] COLORES_LAMBDA = {
            new java.awt.Color(43, 123, 186),
            new java.awt.Color(44, 160, 44),
            new java.awt.Color(255, 127, 14)
    };

    private Grafica() { }

    private static Path carpetaImg() throws IOException {
        String env = System.getenv("APE8_IMG");
        Path base = (env != null && !env.isEmpty())
                ? Paths.get(env)
                : Paths.get("..", "..", "img").toAbsolutePath().normalize();
        Files.createDirectories(base);
        return base;
    }

    /** Resultado de cuantizar una muestra en k intervalos (densidad). */
    public static class Histograma {
        public final double[] densidad;   // frecuencia / (N · anchoBin)
        public final double xMin, xMax, anchoBin;
        public final int n;
        Histograma(double[] densidad, double xMin, double xMax, double anchoBin, int n) {
            this.densidad = densidad; this.xMin = xMin; this.xMax = xMax;
            this.anchoBin = anchoBin; this.n = n;
        }
    }

    /** Histograma de densidad de una muestra con k intervalos. */
    public static Histograma histograma(double[] datos, int k, double xMin, double xMax) {
        double[] conteo = new double[k];
        double ancho = (xMax - xMin) / k;
        for (double v : datos) {
            int b = (int) ((v - xMin) / ancho);
            if (b < 0) b = 0;
            if (b >= k) b = k - 1;
            conteo[b]++;
        }
        double[] dens = new double[k];
        for (int i = 0; i < k; i++) dens[i] = conteo[i] / (datos.length * ancho);
        return new Histograma(dens, xMin, xMax, ancho, datos.length);
    }

    /** Algoritmo 1: histograma de la muestra uniforme U(0,1). */
    public static String graficarUniforme(double[] secuencia, String titulo) throws IOException {
        int w = 900, h = 500;
        var img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var g2 = (java.awt.Graphics2D) img.createGraphics();
        configurar(g2, w, h, titulo, "u", "Densidad");

        Histograma hist = histograma(secuencia, 20, 0.0, 1.0);
        dibujarBarras(g2, w, h, hist, 1.0, AZUL, "");

        // densidad teórica f(u) = 1 (roja discontinua)
        trazoDiscontinuo(g2);
        int x0 = 80, y0 = h - 60, alto = h - 140, ancho = w - x0 - 40;
        int yTeo = y0 - (int) Math.round(1.0 / 1.0 * alto);
        g2.setColor(ROJO);
        g2.drawLine(x0, yTeo, x0 + ancho, yTeo);
        g2.setStroke(new java.awt.BasicStroke(1f));
        g2.drawString("f(u) = 1 (teórica)", w - 250, yTeo - 8);

        Path ruta = carpetaImg().resolve("histograma_uniforme.png");
        javax.imageio.ImageIO.write(img, "png", ruta.toFile());
        g2.dispose();
        return ruta.toString();
    }

    /** Algoritmo 3: histograma empírico de X contra f(x) = λ·e^(−λx). */
    public static String graficarExponencial(double[] muestra, double lam, String titulo)
            throws IOException {
        int w = 900, h = 500;
        var img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var g2 = (java.awt.Graphics2D) img.createGraphics();
        configurar(g2, w, h, titulo, "x = −ln(1 − U) / λ", "Densidad");

        double xMax = 0;
        for (double v : muestra) xMax = Math.max(xMax, v);
        Histograma hist = histograma(muestra, 40, 0.0, xMax);

        // máximo para la escala: mayor entre densidad empírica y teórica
        double fMax = hist.densidad[0];
        for (double d : hist.densidad) fMax = Math.max(fMax, d);
        fMax = Math.max(fMax, TransformadaMax(lam));
        dibujarBarras(g2, w, h, hist, fMax, AZUL, "");
        dibujarCurva(g2, w, h, lam, xMax, fMax, ROJO, String.format(
                java.util.Locale.ROOT, "f(x) = %.1f·e^(−%.1f·x)  (teórica)", lam, lam));

        Path ruta = carpetaImg().resolve("exponencial_histograma_teorica.png");
        javax.imageio.ImageIO.write(img, "png", ruta.toFile());
        g2.dispose();
        return ruta.toString();
    }

    /** Algoritmo 5: histograma + densidad teórica para λ = 0.5, 1.0 y 2.0. */
    public static String graficarComparacionLambda(java.util.List<double[]> muestras,
                                                   double[] lambdas, String titulo)
            throws IOException {
        int w = 1380, h = 480;
        var img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var g2 = (java.awt.Graphics2D) img.createGraphics();
        g2.setColor(java.awt.Color.WHITE);
        g2.fillRect(0, 0, w, h);
        g2.setColor(java.awt.Color.BLACK);
        g2.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 18));
        g2.drawString(titulo, 60, 34);

        int panelW = w / muestras.size();
        for (int p = 0; p < muestras.size(); p++) {
            double lam = lambdas[p];
            double[] datos = muestras.get(p);
            double xMax = 0;
            for (double v : datos) xMax = Math.max(xMax, v);
            Histograma hist = histograma(datos, 40, 0.0, xMax);
            double fMax = TransformadaMax(lam);
            for (double d : hist.densidad) fMax = Math.max(fMax, d);

            // sub-imagen del panel con sus propios ejes
            var sub = img.getSubimage(p * panelW, 50, panelW, h - 50);
            var gs = (java.awt.Graphics2D) sub.createGraphics();
            configurar(gs, panelW, h - 50,
                    String.format(java.util.Locale.ROOT,
                            "λ = %.1f   (media 1/λ = %.2f)", lam, 1.0 / lam),
                    "x", "Densidad");
            dibujarBarras(gs, panelW, h - 50, hist, fMax, COLORES_LAMBDA[p], "Empírica");
            dibujarCurva(gs, panelW, h - 50, lam, xMax, fMax, ROJO, "Teórica");
            gs.dispose();
        }

        Path ruta = carpetaImg().resolve("comparacion_lambda.png");
        javax.imageio.ImageIO.write(img, "png", ruta.toFile());
        g2.dispose();
        return ruta.toString();
    }

    // ------------------------------------------------------------------
    /** Máximo teórico de la densidad exponencial en x = 0: f(0) = λ. */
    private static double TransformadaMax(double lam) { return lam; }

    /** Dibuja las barras del histograma dentro del área de trazado. */
    private static void dibujarBarras(java.awt.Graphics2D g2, int w, int h,
                                      Histograma hist, double escala, java.awt.Color color,
                                      String etiqueta) {
        int x0 = 80, y0 = h - 60, alto = h - 140, ancho = w - x0 - 40;
        int k = hist.densidad.length;
        double anchoBarra = ancho / (double) k;
        for (int i = 0; i < k; i++) {
            int altoBarra = (int) Math.round(hist.densidad[i] / escala * alto);
            g2.setColor(new java.awt.Color(color.getRed(), color.getGreen(), color.getBlue(), 165));
            g2.fillRect((int) (x0 + i * anchoBarra), y0 - altoBarra,
                    (int) Math.ceil(anchoBarra), altoBarra);
            g2.setColor(new java.awt.Color(60, 60, 60));
            g2.drawRect((int) (x0 + i * anchoBarra), y0 - altoBarra,
                    (int) Math.ceil(anchoBarra), altoBarra);
        }
        if (!etiqueta.isEmpty()) {
            g2.setColor(color);
            g2.drawString(etiqueta, x0 + 10, y0 - alto + 16);
        }
    }

    /** Dibuja la curva teórica f(x) = λ·e^(−λx) con trazo discontinuo. */
    private static void dibujarCurva(java.awt.Graphics2D g2, int w, int h,
                                     double lam, double xMax, double fMax,
                                     java.awt.Color color, String etiqueta) {
        int x0 = 80, y0 = h - 60, alto = h - 140, ancho = w - x0 - 40;
        trazoDiscontinuo(g2);
        g2.setColor(color);
        int xPrev = x0, yPrev = y0;
        for (int s = 1; s <= 300; s++) {
            double x = xMax * s / 300.0;
            double f = modelo.Transformada.densidadExponencial(x, lam);
            int px = x0 + (int) (x / xMax * ancho);
            int py = y0 - (int) (f / fMax * alto);
            g2.drawLine(xPrev, yPrev, px, py);
            xPrev = px; yPrev = py;
        }
        g2.setStroke(new java.awt.BasicStroke(1f));
        g2.drawString(etiqueta, x0 + ancho - 240, y0 - alto + 34);
    }

    private static void trazoDiscontinuo(java.awt.Graphics2D g2) {
        g2.setStroke(new java.awt.BasicStroke(2.5f, java.awt.BasicStroke.CAP_BUTT,
                java.awt.BasicStroke.JOIN_MITER, 10f, new float[]{10f}, 0f));
    }

    /** Marco, título y ejes comunes. */
    private static void configurar(java.awt.Graphics2D g2, int w, int h,
                                   String titulo, String ejeX, String ejeY) {
        g2.setColor(java.awt.Color.WHITE);
        g2.fillRect(0, 0, w, h);
        g2.setColor(java.awt.Color.BLACK);
        g2.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 15));
        g2.drawString(titulo, 60, 32);
        g2.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, 12));
        g2.drawLine(80, h - 60, w - 40, h - 60);
        g2.drawLine(80, 60, 80, h - 60);
        g2.drawString(ejeX, w / 2 - 10, h - 25);
        var orig = g2.getFontMetrics();
        var rot = g2.getTransform();
        g2.rotate(-Math.PI / 2, 30, h / 2);
        g2.drawString(ejeY, 30 - orig.stringWidth(ejeY) / 2, h / 2);
        g2.setTransform(rot);
    }
}
