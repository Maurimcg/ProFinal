package views;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;

// Genera el reporte con OpenPDF, biblioteca que ya está declarada en el proyecto.
final class ReporteAlumnos
{
    private ReporteAlumnos() { }

    static void generar(JTable tabla, Path destino) throws IOException, DocumentException
    {
        if (tabla.getRowCount() == 0) throw new IllegalArgumentException("No hay registros para exportar.");
        List<Integer> columnas = new ArrayList<>();
        for (int c = 0; c < tabla.getColumnCount(); c++)
        {
            int modelo = tabla.convertColumnIndexToModel(c);
            // Más info., Editar y Eliminar son iconos de acción, no datos.
            if (modelo != 5 && modelo != 6 && modelo != 7) columnas.add(c);
        }
        if (columnas.isEmpty()) throw new IllegalArgumentException("No hay columnas para exportar.");
        Path archivo = destino.toAbsolutePath();
        // Primero se escribe en un temporal para no dejar un PDF incompleto si hay un error.
        Path temporal = Files.createTempFile(archivo.getParent(), "reporte-", ".tmp");
        try
        {
            escribir(tabla, columnas, temporal);
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } finally
        {
            Files.deleteIfExists(temporal);
        }
    }

    private static void escribir(JTable tabla, List<Integer> columnas, Path archivo)
            throws IOException, DocumentException
    {
        // A3 horizontal permite incluir las ocho columnas de datos sin cortar información.
        Document documento = new Document(PageSize.A3.rotate(), 30, 30, 30, 30);
        try (OutputStream salida = Files.newOutputStream(archivo))
        {
            PdfWriter.getInstance(documento, salida);
            documento.open();
            try
            {
                Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
                Font encabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
                Font texto = FontFactory.getFont(FontFactory.HELVETICA, 10);
                documento.add(new Paragraph("Reporte de alumnos", titulo));
                documento.add(new Paragraph("Registros de la consulta: " + tabla.getRowCount(), texto));
                PdfPTable datos = new PdfPTable(columnas.size());
                datos.setWidthPercentage(100);
                datos.setSpacingBefore(14);
                float[] anchos = new float[columnas.size()];
                for (int i = 0; i < columnas.size(); i++)
                {
                    int c = columnas.get(i);
                    anchos[i] = Math.max(65, tabla.getColumnModel().getColumn(c).getPreferredWidth());
                    PdfPCell celda = new PdfPCell(new Phrase(tabla.getColumnName(c), encabezado));
                    celda.setPadding(6);
                    celda.setGrayFill(0.88f);
                    datos.addCell(celda);
                }
                datos.setWidths(anchos);
                datos.setHeaderRows(1); // Repite los encabezados cuando hay varias páginas.
                datos.setSplitLate(false);
                for (int fila = 0; fila < tabla.getRowCount(); fila++)
                {
                    for (int c : columnas)
                    {
                        Object valor = tabla.getValueAt(fila, c);
                        PdfPCell celda = new PdfPCell(new Phrase(valor == null ? "" : valor.toString(), texto));
                        celda.setPadding(5);
                        datos.addCell(celda);
                    }
                }
                documento.add(datos);
            } finally
            {
                documento.close();
            }
        }
    }
}
