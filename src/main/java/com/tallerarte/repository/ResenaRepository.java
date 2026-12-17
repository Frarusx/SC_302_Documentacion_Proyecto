package com.tallerarte.repository;

import com.tallerarte.domain.Resena;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Integer> {

    public Optional<Resena> findByReservaIdReserva(Integer idReserva);

    public boolean existsByReservaIdReserva(Integer idReserva);

    @Query(value = "SELECT r FROM Resena r WHERE r.reserva.taller.idTaller = :idTaller ORDER BY r.fechaCreacion DESC")
    public List<Resena> findByTallerId(@Param("idTaller") Integer idTaller);

    @Query(value = "SELECT AVG(r.calificacion) FROM Resena r WHERE r.reserva.taller.idTaller = :idTaller")
    public Double promedioCalificacionPorTaller(@Param("idTaller") Integer idTaller);
}