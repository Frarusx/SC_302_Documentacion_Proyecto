package com.tallerarte.service;

import com.tallerarte.domain.Resena;
import com.tallerarte.domain.Reserva;
import com.tallerarte.repository.ResenaRepository;
import com.tallerarte.repository.ReservaRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final ReservaRepository reservaRepository;

    @Transactional(readOnly = true)
    public List<Resena> getResenasPorTaller(Integer idTaller) {
        return resenaRepository.findByTallerId(idTaller);
    }

    @Transactional(readOnly = true)
    public Double getPromedioTaller(Integer idTaller) {
        return resenaRepository.promedioCalificacionPorTaller(idTaller);
    }

    @Transactional(readOnly = true)
    public boolean tieneResena(Integer idReserva) {
        return resenaRepository.existsByReservaIdReserva(idReserva);
    }

    @Transactional
    public void guardarResena(Integer idReserva, String correoUsuario, Integer calificacion, String comentario) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new IllegalArgumentException("resena.error.noEncontrada"));

        if (!reserva.getUsuario().getCorreo().equals(correoUsuario)) {
            throw new IllegalStateException("resena.error.permiso");
        }
        if (!Reserva.ASISTIDA.equals(reserva.getEstado())) {
            throw new IllegalStateException("resena.error.estado");
        }
        if (resenaRepository.existsByReservaIdReserva(idReserva)) {
            throw new IllegalStateException("resena.error.duplicada");
        }

        Resena resena = new Resena();
        resena.setReserva(reserva);
        resena.setCalificacion(calificacion);
        resena.setComentario(comentario != null ? comentario.trim() : null);
        resena.setFechaCreacion(LocalDateTime.now());

        resenaRepository.save(resena);
    }
}