package com.tallerarte.service;

import com.tallerarte.domain.MaterialTaller;
import com.tallerarte.repository.MaterialTallerRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MaterialTallerService {

    private final MaterialTallerRepository materialTallerRepository;

    @Transactional(readOnly = true)
    public List<MaterialTaller> listarPorTaller(Integer idTaller) {
        return materialTallerRepository.findByTallerIdTallerOrderByNombreAsc(idTaller);
    }

    @Transactional(readOnly = true)
    public MaterialTaller obtenerPorId(Integer id) {
        return materialTallerRepository.findById(id).orElse(null);
    }

    @Transactional
    public MaterialTaller guardar(MaterialTaller material) {
        if (material.getNombre() != null) {
            material.setNombre(material.getNombre().trim());
        }
        if (material.getCantidad() != null) {
            material.setCantidad(material.getCantidad().trim());
        }
        return materialTallerRepository.save(material);
    }

    @Transactional
    public void eliminar(Integer id) {
        materialTallerRepository.deleteById(id);
    }
}