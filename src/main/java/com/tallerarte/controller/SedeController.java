package com.tallerarte.controller;

import com.tallerarte.domain.Sede;
import com.tallerarte.service.SedeService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/sedes")
@RequiredArgsConstructor
public class SedeController {

    private final SedeService sedeService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("sedes", sedeService.listarTodas());
        model.addAttribute("sede", new Sede());
        return "sede/listado";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Sede sede = sedeService.obtenerPorId(id);
        if (sede == null) {
            ra.addFlashAttribute("error", "Sede no encontrada.");
            return "redirect:/admin/sedes";
        }
        model.addAttribute("sedes", sedeService.listarTodas());
        model.addAttribute("sede", sede);
        return "sede/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Sede sede, RedirectAttributes ra) {
        String nombreLimpio = sede.getNombre() != null ? sede.getNombre().trim() : "";
        if (nombreLimpio.isEmpty()) {
            ra.addFlashAttribute("error", "El nombre de la sede es obligatorio.");
            return "redirect:/admin/sedes";
        }

        Sede existente = sede.getIdSede() != null ? sedeService.obtenerPorId(sede.getIdSede()) : null;
        boolean cambioNombre = existente == null || !nombreLimpio.equalsIgnoreCase(existente.getNombre());
        if (cambioNombre && sedeService.existeNombre(nombreLimpio)) {
            ra.addFlashAttribute("error", "Ya existe una sede con ese nombre.");
            return "redirect:/admin/sedes";
        }

        sedeService.guardar(sede);
        ra.addFlashAttribute("exito", "Sede guardada correctamente.");
        return "redirect:/admin/sedes";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            sedeService.eliminar(id);
            ra.addFlashAttribute("exito", "Sede eliminada correctamente.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "No se puede eliminar la sede porque tiene talleres o sesiones asociadas.");
        }
        return "redirect:/admin/sedes";
    }
}