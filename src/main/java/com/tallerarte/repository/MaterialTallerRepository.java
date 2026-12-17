package com.tallerarte.repository;

import com.tallerarte.domain.MaterialTaller;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialTallerRepository extends JpaRepository<MaterialTaller, Integer> {

    public List<MaterialTaller> findByTallerIdTallerOrderByIdMaterialAsc(Integer idTaller);
}
