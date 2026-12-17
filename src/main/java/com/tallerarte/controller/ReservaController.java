package com.tallerarte.controller;

import com.tallerarte.domain.Reserva;
import com.tallerarte.domain.Usuario;
import com.tallerarte.repository.UsuarioRepository;
import com.tallerarte.service.ResenaService;
import com.tallerarte.service.ReservaException;
import com.tallerarte.service.ReservaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reserva")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;
    private final UsuarioRepository usuarioRepository;
    private final ResenaService resenaService;

    private Usuario usuarioActual(Authentication auth) {
        return usuarioRepository.findByCorreo(auth.getName()).orElseThrow();
    }

    @PostMapping("/crear")
    public String crear(@RequestParam Integer tallerId, Authentication auth, RedirectAttributes ra) {
        try {
            Reserva r = reservaService.reservar(usuarioActual(auth).getIdUsuario(), tallerId);
            return "redirect:/reserva/" + r.getIdReserva() + "/resumen";
        } catch (ReservaException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/taller/detalle/" + tallerId;
        }
    }

    @GetMapping("/{id}/resumen")
    public String resumen(@PathVariable Integer id, Authentication auth, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("reserva", reservaService.obtenerDelUsuario(id, usuarioActual(auth).getIdUsuario()));
            return "reserva/resumen";
        } catch (ReservaException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/reserva/mis-reservas";
        }
    }

    @GetMapping("/mis-reservas")
    public String misReservas(Authentication auth, Model model) {
        Integer idUsuario = usuarioActual(auth).getIdUsuario();
        List<Reserva> asistidas = reservaService.listarPorUsuarioYEstado(idUsuario, Reserva.ASISTIDA);
        List<Integer> idsResenados = asistidas.stream()
                .map(Reserva::getIdReserva)
                .filter(resenaService::tieneResena)
                .toList();

        model.addAttribute("proximas", reservaService.listarPorUsuarioYEstado(idUsuario, Reserva.CONFIRMADA));
        model.addAttribute("asistidas", asistidas);
        model.addAttribute("canceladas", reservaService.listarPorUsuarioYEstado(idUsuario, Reserva.CANCELADA));
        model.addAttribute("total", reservaService.listarPorUsuario(idUsuario).size());
        model.addAttribute("idsResenados", idsResenados);
        return "reserva/mis-reservas";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Integer id, Authentication auth, RedirectAttributes ra) {
        try {
            reservaService.cancelarComoCliente(id, usuarioActual(auth).getIdUsuario());
            ra.addFlashAttribute("exito", "reserva.cancelada.exito");
        } catch (ReservaException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reserva/mis-reservas";
    }
}