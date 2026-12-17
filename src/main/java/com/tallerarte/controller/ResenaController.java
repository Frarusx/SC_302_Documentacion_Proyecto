package com.tallerarte.controller;

import com.tallerarte.service.ResenaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/resena")
public class ResenaController {

    private final ResenaService resenaService;

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam Integer idReserva,
            @RequestParam Integer calificacion,
            @RequestParam(required = false) String comentario,
            Authentication auth,
            RedirectAttributes flash) {
        try {
            resenaService.guardarResena(idReserva, auth.getName(), calificacion, comentario);
            flash.addFlashAttribute("exito", "resena.guardada");
        } catch (IllegalArgumentException | IllegalStateException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reserva/mis-reservas";
    }
}