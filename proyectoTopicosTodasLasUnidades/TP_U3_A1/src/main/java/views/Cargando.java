package views;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseAdapter;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Pantalla de carga: una capa semitransparente con un spinner y un mensaje que
 * cubre la ventana mientras se consulta o se guarda en Oracle.
 *
 * - La operación con la base corre en segundo plano (SwingWorker), así la
 *   ventana no se congela y el spinner puede girar.
 * - La capa bloquea clics y teclado desde el primer momento, para evitar, por
 *   ejemplo, presionar Guardar dos veces.
 * - Solo se dibuja si la operación tarda más de RETRASO_MS; si la base responde
 *   al instante, no hay parpadeo.
 */
final class Cargando
{

    private static final int RETRASO_MS = 300;

    private Cargando() { }

    /** Operación que se ejecuta fuera del hilo de Swing; puede lanzar AppException. */
    @FunctionalInterface
    interface Tarea<T>
    {
        T ejecutar() throws Exception;
    }

    /**
     * Ejecuta la tarea en segundo plano mostrando la capa de carga sobre la ventana.
     * alTerminar y alFallar se ejecutan después en el hilo de Swing (EDT), con la
     * capa ya oculta, por lo que pueden mostrar diálogos y actualizar controles.
     */
    static <T> void ejecutar(JFrame ventana, String mensaje, Tarea<T> tarea,
            Consumer<T> alTerminar, Consumer<Exception> alFallar)
    {
        mostrar(ventana, mensaje);
        new SwingWorker<T, Void>()
        {
            @Override
            protected T doInBackground() throws Exception
            {
                return tarea.ejecutar();
            }

            @Override
            protected void done()
            {
                ocultar(ventana);
                try
                {
                    T resultado = get();
                    if (alTerminar != null) alTerminar.accept(resultado);
                } catch (ExecutionException e)
                {
                    Throwable causa = e.getCause();
                    Exception error = causa instanceof Exception ? (Exception) causa : new Exception(causa);
                    if (alFallar != null) alFallar.accept(error);
                } catch (InterruptedException e)
                {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    /** Muestra la capa de carga (para usarse con un hilo propio). Llamar desde el EDT. */
    static void mostrar(JFrame ventana, String mensaje)
    {
        capa(ventana).activar(mensaje);
    }

    /** Oculta la capa de carga. Llamar desde el EDT. */
    static void ocultar(JFrame ventana)
    {
        capa(ventana).desactivar();
    }

    // Cada ventana usa su propio "glass pane" como capa de carga.
    private static Capa capa(JFrame ventana)
    {
        if (!(ventana.getGlassPane() instanceof Capa))
        {
            ventana.setGlassPane(new Capa());
        }
        return (Capa) ventana.getGlassPane();
    }

    // -------------------------------------------------------------------------
    //  La capa: bloquea la entrada y dibuja el fondo, el spinner y el mensaje.
    // -------------------------------------------------------------------------
    private static final class Capa extends JComponent
    {
        private static final Color AZUL = new Color(46, 108, 181);
        private final Timer giro;     // mueve el spinner
        private final Timer retraso;  // espera RETRASO_MS antes de dibujar
        private String mensaje = "";
        private int angulo;
        private int activas;          // operaciones en curso sobre esta ventana
        private boolean dibujar;

        Capa()
        {
            giro = new Timer(40, e -> { angulo = (angulo + 12) % 360; repaint(); });
            retraso = new Timer(RETRASO_MS, e -> { dibujar = true; giro.start(); repaint(); });
            setOpaque(false);
            retraso.setRepeats(false);
            // Consumen los eventos para que no lleguen a los controles de abajo
            addMouseListener(new MouseAdapter() { });
            addMouseMotionListener(new MouseAdapter() { });
            addMouseWheelListener(e -> { });
            addKeyListener(new KeyAdapter() { });
            setFocusTraversalKeysEnabled(false);
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        void activar(String texto)
        {
            mensaje = texto;
            activas++;
            if (activas == 1)
            {
                dibujar = false;
                setVisible(true);
                SwingUtilities.invokeLater(this::requestFocusInWindow);
                retraso.restart();
            }
            repaint();
        }

        void desactivar()
        {
            if (activas == 0) return;
            activas--;
            if (activas == 0)
            {
                retraso.stop();
                giro.stop();
                dibujar = false;
                setVisible(false);
            }
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            if (!dibujar) return;   // durante el retraso solo bloquea, no dibuja
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Fondo semitransparente sobre toda la ventana
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
            g2.setColor(EstiloVentanas.TEXTO);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setComposite(AlphaComposite.SrcOver);

            // Tarjeta blanca al centro
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            FontMetrics fm = g2.getFontMetrics();
            int ancho = Math.max(240, fm.stringWidth(mensaje) + 48);
            int alto = 130;
            int x = (getWidth() - ancho) / 2;
            int y = (getHeight() - alto) / 2;
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, ancho, alto, 18, 18);

            // Spinner: círculo gris y arco azul que gira
            int d = 42;
            int sx = x + (ancho - d) / 2;
            int sy = y + 22;
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(218, 226, 235));
            g2.drawOval(sx, sy, d, d);
            g2.setColor(AZUL);
            g2.drawArc(sx, sy, d, d, -angulo, 100);

            // Mensaje
            g2.setColor(EstiloVentanas.TEXTO);
            g2.drawString(mensaje, x + (ancho - fm.stringWidth(mensaje)) / 2, sy + d + 32);
            g2.dispose();
        }
    }
}
