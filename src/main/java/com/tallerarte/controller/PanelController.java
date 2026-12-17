package com.tallerarte.controller;

import com.tallerarte.domain.Reserva;
import com.tallerarte.domain.Taller;
import com.tallerarte.domain.Usuario;
import com.tallerarte.repository.UsuarioRepository;
import com.tallerarte.service.PanelService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Paneles de inicio de cada rol (rutas protegidas en ConfiguracionSeguridad)
@Controller
@RequiredArgsConstructor
public class PanelController {

    private final PanelService panelService;
    private final UsuarioRepository usuarioRepository;

    // Panel del instructor: resumen de sus talleres y accesos rapidos
    @GetMapping("/instructor/panel")
    public String instructor(Authentication auth, Model model) {
        Usuario instructor = usuarioRepository.findByCorreo(auth.getName()).orElseThrow();
        Integer idInstructor = instructor.getIdUsuario();
        List<Taller> talleres = panelService.getTalleresDeInstructor(idInstructor);

        model.addAttribute("totalTalleres", talleres.size());
        model.addAttribute("talleresActivos", talleres.stream().filter(Taller::isActivo).count());
        model.addAttribute("cuposLibres", talleres.stream().mapToInt(Taller::getCupos).sum());
        model.addAttribute("reservasConfirmadas", panelService.getReservasConfirmadasInstructor(idInstructor));
        model.addAttribute("proximos", panelService.getProximosTalleres(idInstructor));
        return "panel/instructor";
    }

    // Panel del administrador: totales del sistema y accesos rapidos
    @GetMapping("/admin/panel")
    public String administrador(Model model) {
        model.addAttribute("totalTalleres", panelService.getTotalTalleres());
        model.addAttribute("talleresActivos", panelService.getTalleresActivos());
        model.addAttribute("totalCategorias", panelService.getTotalCategorias());
        model.addAttribute("totalUsuarios", panelService.getTotalUsuarios());
        model.addAttribute("reservasConfirmadas", panelService.getReservasPorEstado(Reserva.CONFIRMADA));
        model.addAttribute("reservasAsistidas", panelService.getReservasPorEstado(Reserva.ASISTIDA));
        model.addAttribute("reservasCanceladas", panelService.getReservasPorEstado(Reserva.CANCELADA));
        return "panel/administrador";
    }
}