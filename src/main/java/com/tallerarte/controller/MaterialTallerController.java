package com.tallerarte.controller;

import com.tallerarte.domain.MaterialTaller;
import com.tallerarte.domain.Taller;
import com.tallerarte.domain.Usuario;
import com.tallerarte.service.MaterialTallerService;
import com.tallerarte.service.TallerService;
import com.tallerarte.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/taller/{idTaller}/materiales")
@RequiredArgsConstructor
public class MaterialTallerController {

    private final MaterialTallerService materialTallerService;
    private final TallerService tallerService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String listar(@PathVariable Integer idTaller, Model model, RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(idTaller);
        if (!puedeGestionarTaller(taller)) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/mis-talleres";
        }
        MaterialTaller nuevoMaterial = new MaterialTaller();
        nuevoMaterial.setTaller(taller);
        nuevoMaterial.setIncluido(true);

        model.addAttribute("taller", taller);
        model.addAttribute("materiales", materialTallerService.listarPorTaller(idTaller));
        model.addAttribute("material", nuevoMaterial);
        return "materiales/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@PathVariable Integer idTaller,
                          @ModelAttribute("material") MaterialTaller material,
                          RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(idTaller);
        if (!puedeGestionarTaller(taller)) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/mis-talleres";
        }
        if (material.getNombre() == null || material.getNombre().isBlank()
                || material.getCantidad() == null || material.getCantidad().isBlank()) {
            ra.addFlashAttribute("errorMsg", "Debes indicar el nombre y la cantidad del material.");
            return "redirect:/taller/" + idTaller + "/materiales";
        }
        material.setTaller(taller);
        materialTallerService.guardar(material);
        ra.addFlashAttribute("exitoMsg", "Material guardado correctamente.");
        return "redirect:/taller/" + idTaller + "/materiales";
    }

    @PostMapping("/eliminar/{idMaterial}")
    public String eliminar(@PathVariable Integer idTaller,
                           @PathVariable Integer idMaterial,
                           RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(idTaller);
        if (!puedeGestionarTaller(taller)) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/mis-talleres";
        }
        MaterialTaller existente = materialTallerService.obtenerPorId(idMaterial);
        if (existente != null && existente.getTaller() != null
                && existente.getTaller().getIdTaller().equals(idTaller)) {
            materialTallerService.eliminar(idMaterial);
            ra.addFlashAttribute("exitoMsg", "Material eliminado.");
        }
        return "redirect:/taller/" + idTaller + "/materiales";
    }

    private Usuario usuarioActual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            return null;
        }
        return usuarioService.getUsuarioPorCorreo(autenticacion.getName());
    }

    private boolean esAdministrador() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null) {
            return false;
        }
        for (GrantedAuthority auth : autenticacion.getAuthorities()) {
            if ("ROLE_ADMINISTRADOR".equals(auth.getAuthority()) || "ADMINISTRADOR".equals(auth.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private boolean puedeGestionarTaller(Taller taller) {
        if (taller == null) {
            return false;
        }
        if (esAdministrador()) {
            return true;
        }
        Usuario usuario = usuarioActual();
        return usuario != null
                && taller.getInstructor() != null
                && taller.getInstructor().getIdUsuario().equals(usuario.getIdUsuario());
    }
}