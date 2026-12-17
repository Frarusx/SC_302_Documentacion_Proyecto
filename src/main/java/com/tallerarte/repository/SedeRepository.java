package com.tallerarte.repository;

import com.tallerarte.domain.Sede;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SedeRepository extends JpaRepository<Sede, Integer> {

    public boolean existsByNombreIgnoreCase(String nombre);

    public List<Sede> findByActivaTrueOrderByNombreAsc();
}