package com.tallerarte.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.tallerarte.domain.Reserva;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class ComprobantePdfService {

    public byte[] generarComprobanteReserva(Reserva reserva) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Color colorPrincipal = new Color(45, 52, 54);
            Color colorEncabezado = new Color(240, 242, 245);
            Color colorBorde = new Color(210, 214, 220);

            Font fuenteMarca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, colorPrincipal);
            Font fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font fuenteSeccion = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, colorPrincipal);
            Font fuenteEtiqueta = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, colorPrincipal);
            Font fuenteValor = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font fuentePie = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.GRAY);

            // Encabezado del comprobante
            PdfPTable tablaEncabezado = new PdfPTable(2);
            tablaEncabezado.setWidthPercentage(100);
            tablaEncabezado.setWidths(new float[]{70f, 30f});

            PdfPCell celdaIzq = new PdfPCell();
            celdaIzq.setBorder(Rectangle.NO_BORDER);
            celdaIzq.addElement(new Paragraph("TallerArte", fuenteMarca));
            celdaIzq.addElement(new Paragraph("Comprobante oficial de reserva", fuenteSubtitulo));
            tablaEncabezado.addCell(celdaIzq);

            PdfPCell celdaDer = new PdfPCell();
            celdaDer.setBorder(Rectangle.NO_BORDER);
            celdaDer.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph pNum = new Paragraph("Reserva #" + reserva.getIdReserva(), fuenteSeccion);
            pNum.setAlignment(Element.ALIGN_RIGHT);
            Paragraph pEst = new Paragraph("Estado: " + reserva.getEstado(), fuenteValor);
            pEst.setAlignment(Element.ALIGN_RIGHT);
            celdaDer.addElement(pNum);
            celdaDer.addElement(pEst);
            tablaEncabezado.addCell(celdaDer);

            tablaEncabezado.setSpacingAfter(14f);
            documento.add(tablaEncabezado);

            // Seccion 1: Datos de la reserva y cliente
            PdfPTable tablaReserva = crearTablaSeccion("Datos de la reserva y cliente", colorEncabezado, colorBorde, fuenteSeccion);

            if (reserva.getFechaReserva() != null) {
                DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                agregarFila(tablaReserva, "Fecha de reserva", reserva.getFechaReserva().format(formatoFecha), fuenteEtiqueta, fuenteValor, colorBorde);
            }
            if (reserva.getUsuario() != null) {
                agregarFila(tablaReserva, "Cliente", reserva.getUsuario().getNombre(), fuenteEtiqueta, fuenteValor, colorBorde);
                agregarFila(tablaReserva, "Correo", reserva.getUsuario().getCorreo(), fuenteEtiqueta, fuenteValor, colorBorde);
            }

            tablaReserva.setSpacingAfter(14f);
            documento.add(tablaReserva);

            // Seccion 2: Detalles del taller
            PdfPTable tablaTaller = crearTablaSeccion("Detalles del taller", colorEncabezado, colorBorde, fuenteSeccion);

            if (reserva.getTaller() != null) {
                agregarFila(tablaTaller, "Taller", reserva.getTaller().getNombre(), fuenteEtiqueta, fuenteValor, colorBorde);

                if (reserva.getTaller().getFechaHora() != null) {
                    DateTimeFormatter formatoTaller = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    agregarFila(tablaTaller, "Fecha y hora", reserva.getTaller().getFechaHora().format(formatoTaller), fuenteEtiqueta, fuenteValor, colorBorde);
                }
                if (reserva.getTaller().getLugar() != null) {
                    agregarFila(tablaTaller, "Lugar", reserva.getTaller().getLugar(), fuenteEtiqueta, fuenteValor, colorBorde);
                }
                if (reserva.getTaller().getPrecio() != null) {
                    NumberFormat formatoColones = NumberFormat.getNumberInstance(Locale.US);
                    formatoColones.setMinimumFractionDigits(2);
                    formatoColones.setMaximumFractionDigits(2);
                    String precioFormateado = "₡" + formatoColones.format(reserva.getTaller().getPrecio());
                    agregarFila(tablaTaller, "Precio", precioFormateado, fuenteEtiqueta, fuenteValor, colorBorde);
                }
            }

            tablaTaller.setSpacingAfter(18f);
            documento.add(tablaTaller);

            // Pie de comprobante
            Paragraph pie = new Paragraph("Presente este comprobante el dia del taller. Generado por TallerArte.", fuentePie);
            pie.setAlignment(Element.ALIGN_CENTER);
            documento.add(pie);

            documento.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Error al generar el comprobante PDF", e);
        }

        return salida.toByteArray();
    }

    private PdfPTable crearTablaSeccion(String titulo, Color fondo, Color borde, Font fuenteTitulo) throws DocumentException {
        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{35f, 65f});

        PdfPCell celdaTitulo = new PdfPCell(new Phrase(titulo, fuenteTitulo));
        celdaTitulo.setColspan(2);
        celdaTitulo.setBackgroundColor(fondo);
        celdaTitulo.setBorderColor(borde);
        celdaTitulo.setPadding(8f);
        tabla.addCell(celdaTitulo);

        return tabla;
    }

    private void agregarFila(PdfPTable tabla, String etiqueta, String valor, Font fuenteEtiqueta, Font fuenteValor, Color borde) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta != null ? etiqueta : "", fuenteEtiqueta));
        c1.setBorderColor(borde);
        c1.setPadding(7f);

        PdfPCell c2 = new PdfPCell(new Phrase(valor != null ? valor : "", fuenteValor));
        c2.setBorderColor(borde);
        c2.setPadding(7f);

        tabla.addCell(c1);
        tabla.addCell(c2);
    }
}