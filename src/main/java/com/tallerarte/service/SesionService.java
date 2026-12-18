package com.tallerarte.service;

import com.tallerarte.domain.Sesion;
import com.tallerarte.repository.SesionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SesionService {

    private final SesionRepository sesionRepository;

    @Transactional(readOnly = true)
    public List<Sesion> listarPorTaller(Integer idTaller) {
        return sesionRepository.findByTallerIdTallerOrderByFechaSesionAscHoraInicioAsc(idTaller);
    }

    @Transactional(readOnly = true)
    public Sesion obtenerPorId(Integer id) {
        return sesionRepository.findById(id).orElse(null);
    }

    @Transactional
    public Sesion guardar(Sesion sesion) {
        return sesionRepository.save(sesion);
    }

    @Transactional
    public void eliminar(Integer id) {
        sesionRepository.deleteById(id);
    }
}