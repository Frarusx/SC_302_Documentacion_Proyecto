package com.tallerarte.controller;

import com.tallerarte.domain.Reserva;
import com.tallerarte.repository.ReservaRepository;
import com.tallerarte.service.ComprobantePdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ReservaPdfController {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ComprobantePdfService comprobantePdfService;

    @GetMapping("/reserva/{idReserva}/comprobante")
    public ResponseEntity<byte[]> descargarComprobante(@PathVariable Integer idReserva) {
        Reserva reserva = reservaRepository.findById(idReserva).orElse(null);
        if (reserva == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        byte[] pdf = comprobantePdfService.generarComprobanteReserva(reserva);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "comprobante-reserva-" + idReserva + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}