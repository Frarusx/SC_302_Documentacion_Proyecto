package com.tallerarte.service;

import com.tallerarte.domain.Sede;
import com.tallerarte.domain.Sesion;
import com.tallerarte.domain.Taller;
import com.tallerarte.repository.SesionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SesionService {

    private final SesionRepository sesionRepository;

    public List<Sesion> listarPorTaller(Integer idTaller) {
        return sesionRepository.findByTaller_IdTallerOrderByFechaSesionAscHoraInicioAsc(idTaller);
    }

    public List<Sesion> listarProgramadasPorTaller(Integer idTaller) {
        return sesionRepository.findByTaller_IdTallerAndEstadoOrderByFechaSesionAscHoraInicioAsc(
                idTaller, "Programada");
    }

    public Sesion obtenerPorId(Integer idSesion) {
        return sesionRepository.findById(idSesion).orElse(null);
    }

    @Transactional
    public Sesion guardar(Sesion sesion, Taller taller, Sede sede) {
        sesion.setTaller(taller);
        sesion.setSede(sede);

        if (sesion.getCuposTotales() == null || sesion.getCuposTotales() < 1) {
            sesion.setCuposTotales(1);
        }
        if (sesion.getIdSesion() == null && sesion.getCuposDisponibles() == null) {
            sesion.setCuposDisponibles(sesion.getCuposTotales());
        } else if (sesion.getCuposDisponibles() != null
                && sesion.getCuposDisponibles() > sesion.getCuposTotales()) {
            sesion.setCuposDisponibles(sesion.getCuposTotales());
        }
        if (sesion.getEstado() == null || sesion.getEstado().isBlank()) {
            sesion.setEstado("Programada");
        }
        return sesionRepository.save(sesion);
    }

    @Transactional
    public void eliminar(Integer idSesion) {
        sesionRepository.deleteById(idSesion);
    }
}