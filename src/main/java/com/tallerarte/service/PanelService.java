package com.tallerarte.service;

import com.tallerarte.domain.Reserva;
import com.tallerarte.domain.Taller;
import com.tallerarte.repository.CategoriaRepository;
import com.tallerarte.repository.ReservaRepository;
import com.tallerarte.repository.TallerRepository;
import com.tallerarte.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Datos que se muestran en los paneles del administrador y del instructor
@Service
@RequiredArgsConstructor
public class PanelService {

    private final TallerRepository tallerRepository;
    private final CategoriaRepository categoriaRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;

    // ---- Panel del administrador ----
    @Transactional(readOnly = true)
    public long getTotalTalleres() {
        return tallerRepository.count();
    }

    @Transactional(readOnly = true)
    public long getTalleresActivos() {
        return tallerRepository.countByActivoTrue();
    }

    @Transactional(readOnly = true)
    public long getTotalCategorias() {
        return categoriaRepository.count();
    }

    @Transactional(readOnly = true)
    public long getTotalUsuarios() {
        return usuarioRepository.count();
    }

    @Transactional(readOnly = true)
    public long getReservasPorEstado(String estado) {
        return reservaRepository.countByEstado(estado);
    }

    // ---- Panel del instructor ----
    @Transactional(readOnly = true)
    public List<Taller> getTalleresDeInstructor(Integer idInstructor) {
        return tallerRepository.findByInstructorIdUsuarioOrderByFechaHoraAsc(idInstructor);
    }

    // Proximos talleres activos (los que todavia no se han realizado)
    @Transactional(readOnly = true)
    public List<Taller> getProximosTalleres(Integer idInstructor) {
        return getTalleresDeInstructor(idInstructor).stream()
                .filter(t -> t.isActivo() && t.getFechaHora().isAfter(LocalDateTime.now()))
                .limit(5)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getReservasConfirmadasInstructor(Integer idInstructor) {
        return reservaRepository.countByTallerInstructorIdUsuarioAndEstado(idInstructor, Reserva.CONFIRMADA);
    }
}