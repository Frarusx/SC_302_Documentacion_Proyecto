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
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComprobantePdfService {

    // Textos del PDF salen de los .properties para que respeten el idioma elegido
    private final MessageSource messageSource;

    private String m(String clave, Locale locale, Object... args) {
        return messageSource.getMessage(clave, args, locale);
    }

    public byte[] generarComprobanteReserva(Reserva reserva, Locale locale) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern(m("formato.fecha", locale));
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
            celdaIzq.addElement(new Paragraph(m("pdf.subtitulo", locale), fuenteSubtitulo));
            tablaEncabezado.addCell(celdaIzq);

            PdfPCell celdaDer = new PdfPCell();
            celdaDer.setBorder(Rectangle.NO_BORDER);
            celdaDer.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph pNum = new Paragraph(m("pdf.reserva", locale, reserva.getIdReserva()), fuenteSeccion);
            pNum.setAlignment(Element.ALIGN_RIGHT);
            Paragraph pEst = new Paragraph(m("reserva.estado", locale) + ": "
                    + m("reserva.estado." + reserva.getEstado().toLowerCase(), locale), fuenteValor);
            pEst.setAlignment(Element.ALIGN_RIGHT);
            celdaDer.addElement(pNum);
            celdaDer.addElement(pEst);
            tablaEncabezado.addCell(celdaDer);

            tablaEncabezado.setSpacingAfter(14f);
            documento.add(tablaEncabezado);

            // Seccion 1: Datos de la reserva y cliente
            PdfPTable tablaReserva = crearTablaSeccion(m("pdf.seccion.reserva", locale), colorEncabezado, colorBorde, fuenteSeccion);

            if (reserva.getFechaReserva() != null) {
                agregarFila(tablaReserva, m("pdf.fecha.reserva", locale), reserva.getFechaReserva().format(formato), fuenteEtiqueta, fuenteValor, colorBorde);
            }
            if (reserva.getUsuario() != null) {
                agregarFila(tablaReserva, m("admin.reservas.cliente", locale), reserva.getUsuario().getNombre(), fuenteEtiqueta, fuenteValor, colorBorde);
                agregarFila(tablaReserva, m("registro.correo", locale), reserva.getUsuario().getCorreo(), fuenteEtiqueta, fuenteValor, colorBorde);
            }

            tablaReserva.setSpacingAfter(14f);
            documento.add(tablaReserva);

            // Seccion 2: Detalles del taller
            PdfPTable tablaTaller = crearTablaSeccion(m("pdf.seccion.taller", locale), colorEncabezado, colorBorde, fuenteSeccion);

            if (reserva.getTaller() != null) {
                agregarFila(tablaTaller, m("reserva.taller", locale), reserva.getTaller().getNombre(), fuenteEtiqueta, fuenteValor, colorBorde);

                if (reserva.getTaller().getFechaHora() != null) {
                    agregarFila(tablaTaller, m("taller.fecha", locale), reserva.getTaller().getFechaHora().format(formato), fuenteEtiqueta, fuenteValor, colorBorde);
                }
                if (reserva.getTaller().getLugar() != null) {
                    agregarFila(tablaTaller, m("taller.lugar", locale), reserva.getTaller().getLugar(), fuenteEtiqueta, fuenteValor, colorBorde);
                }
                if (reserva.getTaller().getPrecio() != null) {
                    NumberFormat formatoNumero = NumberFormat.getNumberInstance(locale);
                    formatoNumero.setMinimumFractionDigits(2);
                    formatoNumero.setMaximumFractionDigits(2);
                    String precioFormateado = m("formato.precio", locale, formatoNumero.format(reserva.getTaller().getPrecio()));
                    agregarFila(tablaTaller, m("taller.precio", locale), precioFormateado, fuenteEtiqueta, fuenteValor, colorBorde);
                }
            }

            tablaTaller.setSpacingAfter(18f);
            documento.add(tablaTaller);

            // Pie de comprobante
            Paragraph pie = new Paragraph(m("pdf.pie", locale), fuentePie);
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