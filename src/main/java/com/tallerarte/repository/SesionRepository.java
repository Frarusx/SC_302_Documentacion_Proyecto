package com.tallerarte.repository;

import com.tallerarte.domain.Sesion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SesionRepository extends JpaRepository<Sesion, Integer> {

    public List<Sesion> findByTallerIdTallerOrderByFechaSesionAscHoraInicioAsc(Integer idTaller);

    public List<Sesion> findBySedeIdSedeOrderByFechaSesionAscHoraInicioAsc(Integer idSede);
}