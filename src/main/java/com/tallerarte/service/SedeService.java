package com.tallerarte.service;

import com.tallerarte.domain.Sede;
import com.tallerarte.repository.SedeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SedeService {

    private final SedeRepository sedeRepository;

    @Transactional(readOnly = true)
    public List<Sede> listarTodas() {
        return sedeRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Sede> listarActivas() {
        return sedeRepository.findByActivaTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Sede obtenerPorId(Integer id) {
        return sedeRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean existeNombre(String nombre) {
        return nombre != null && sedeRepository.existsByNombreIgnoreCase(nombre.trim());
    }

    @Transactional
    public Sede guardar(Sede sede) {
        if (sede.getNombre() != null) {
            sede.setNombre(sede.getNombre().trim());
        }
        return sedeRepository.save(sede);
    }

    @Transactional
    public void eliminar(Integer id) {
        sedeRepository.deleteById(id);
    }
}