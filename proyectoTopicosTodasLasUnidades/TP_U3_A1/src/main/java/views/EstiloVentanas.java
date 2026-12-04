package views;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.BaseMultiResolutionImage;
import javax.swing.*;

// Presentación común de las ventanas, sin modificar los eventos ni los datos.
final class EstiloVentanas
{
    static final Color TEXTO = new Color(35, 60, 96);
    private static final Color AZUL = new Color(46, 108, 181);
    static final Color FONDO = new Color(245, 247, 250);

    private EstiloVentanas() { }

    static void barra(JPanel panel)
    {
        panel.setBackground(TEXTO);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
    }

    static void primario(JButton boton)
    {
        boton.setBackground(AZUL);
        boton.setForeground(Color.WHITE);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setMargin(new Insets(8, 18, 8, 18));
    }

    static void secundario(JButton boton)
    {
        boton.setBackground(Color.WHITE);
        boton.setForeground(TEXTO);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setMargin(new Insets(8, 18, 8, 18));
    }

    // Limita el tamaño a la pantalla disponible; los layouts ajustan los componentes.
    static void ajustar(JFrame ventana, int ancho, int alto, int minimoAncho, int minimoAlto)
    {
        Rectangle pantalla = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int maxAncho = Math.max(1, pantalla.width - 24);
        int maxAlto = Math.max(1, pantalla.height - 24);
        ventana.setMinimumSize(new Dimension(Math.min(minimoAncho, maxAncho), Math.min(minimoAlto, maxAlto)));
        ventana.setSize(Math.min(ancho, maxAncho), Math.min(alto, maxAlto));
        ventana.setResizable(true);
        ventana.setLocationRelativeTo(null);
    }

    static void inicio(JFrame ventana, JPanel barra, JButton alta, JButton consulta)
    {
        barra(barra);
        ventana.getContentPane().setBackground(FONDO);
        primario(alta);
        secundario(consulta);
        ajustar(ventana, 960, 660, 720, 540);
    }

    static void formulario(JFrame ventana, JPanel barra, JScrollPane scroll, JPanel contenido,
            JPanel personales, JPanel academicos, JPanel domicilio, JButton guardar, JButton cancelar)
    {
        barra(barra);
        contenido.setBackground(FONDO);
        for (JPanel panel : new JPanel[]{personales, academicos, domicilio})
        {
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(218, 226, 235)),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        }
        primario(guardar);
        secundario(cancelar);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        // Si la pantalla es estrecha se conserva el ancho del formulario y se puede desplazar.
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(FONDO);
        ajustar(ventana, Math.max(820, contenido.getPreferredSize().width + 65), 760, 700, 500);
    }

    // Escala iconos sin deformarlos, usando interpolación de alta calidad.
    static ImageIcon icono(String nombre, int limite)
    {
        ImageIcon original = new ImageIcon(EstiloVentanas.class.getResource("/images/" + nombre));
        double escala = Math.min((double) limite / original.getIconWidth(),
                (double) limite / original.getIconHeight());
        int ancho = Math.max(1, (int) Math.round(original.getIconWidth() * escala));
        int alto = Math.max(1, (int) Math.round(original.getIconHeight() * escala));
        // Cada densidad usa su propio PNG; no se estira el icono de menor resolución.
        java.awt.Image[] variantes = new java.awt.Image[4];
        for (int factor = 1; factor <= 4; factor++)
        {
            String recurso = factor == 1 ? nombre : nombre.replace(".png", "@" + factor + "x.png");
            java.net.URL url = EstiloVentanas.class.getResource("/images/" + recurso);
            ImageIcon detalle = url == null ? original : new ImageIcon(url);
            variantes[factor - 1] = escalar(detalle, ancho * factor, alto * factor);
        }
        return new ImageIcon(new BaseMultiResolutionImage(variantes));
    }

    private static BufferedImage escalar(ImageIcon original, int ancho, int alto)
    {
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(original.getImage(), 0, 0, ancho, alto, null);
        g.dispose();
        return imagen;
    }
}
