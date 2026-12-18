package com.tallerarte.repository;

import com.tallerarte.domain.Sesion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionRepository extends JpaRepository<Sesion, Integer> {

    List<Sesion> findByTaller_IdTallerOrderByFechaSesionAscHoraInicioAsc(Integer idTaller);

    List<Sesion> findByTaller_IdTallerAndEstadoOrderByFechaSesionAscHoraInicioAsc(
            Integer idTaller, String estado);
}