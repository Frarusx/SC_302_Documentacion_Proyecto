package com.tallerarte.controller;

import com.tallerarte.domain.Reserva;
import com.tallerarte.repository.UsuarioRepository;
import com.tallerarte.service.ComprobantePdfService;
import com.tallerarte.service.ReservaException;
import com.tallerarte.service.ReservaService;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ReservaPdfController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ComprobantePdfService comprobantePdfService;

    // El cliente solo puede descargar el comprobante de SUS reservas
    @GetMapping("/reserva/{idReserva}/comprobante")
    public ResponseEntity<byte[]> descargarComprobante(@PathVariable Integer idReserva,
            Authentication auth, Locale locale) {
        Reserva reserva;
        try {
            Integer idUsuario = usuarioRepository.findByCorreo(auth.getName()).orElseThrow().getIdUsuario();
            reserva = reservaService.obtenerDelUsuario(idReserva, idUsuario);
        } catch (ReservaException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        byte[] pdf = comprobantePdfService.generarComprobanteReserva(reserva, locale);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "comprobante-reserva-" + idReserva + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}