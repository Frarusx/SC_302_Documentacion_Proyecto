package com.tallerarte.controller;

import com.tallerarte.domain.Categoria;
import com.tallerarte.domain.Sede;
import com.tallerarte.domain.Sesion;
import com.tallerarte.domain.Taller;
import com.tallerarte.domain.Usuario;
import com.tallerarte.service.CategoriaService;
import com.tallerarte.service.MaterialTallerService;
import com.tallerarte.service.ResenaService;
import com.tallerarte.service.SedeService;
import com.tallerarte.service.SesionService;
import com.tallerarte.service.TallerService;
import com.tallerarte.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/taller")
@RequiredArgsConstructor
public class TallerController {

    private final TallerService tallerService;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;
    private final ResenaService resenaService;
    private final SedeService sedeService;
    private final MaterialTallerService materialTallerService;
    private final SesionService sesionService;

    // ---------- Catalogo publico (lo ve el Cliente) ----------

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(required = false) Integer categoria, Model model) {
        model.addAttribute("talleres", tallerService.getCatalogo(categoria));
        model.addAttribute("categorias", categoriaService.getCategorias());
        model.addAttribute("categoriaSeleccionada", categoria);
        return "taller/catalogo";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(id);
        if (taller == null || !taller.isActivo()) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/catalogo";
        }
        model.addAttribute("taller", taller);
        model.addAttribute("resenas", resenaService.getResenasPorTaller(id));
        model.addAttribute("promedioResenas", resenaService.getPromedioTaller(id));
        model.addAttribute("materiales", materialTallerService.listarPorTaller(id));
        model.addAttribute("sesiones", sesionService.listarProgramadasPorTaller(id));
        model.addAttribute("todasLasSesiones", sesionService.listarPorTaller(id));

        return "taller/detalle";
    }

    // ---------- Gestion del Instructor / Administrador ----------

    @GetMapping("/mis-talleres")
    public String misTalleres(Model model, RedirectAttributes ra) {
        Usuario usuario = usuarioActual();
        if (usuario == null) {
            ra.addFlashAttribute("error", "taller.error.sininstructor");
            return "redirect:/";
        }
        if (esAdministrador()) {
            model.addAttribute("talleres", tallerService.getCatalogo(null));
        } else {
            model.addAttribute("talleres", tallerService.getTalleresDeInstructor(usuario.getIdUsuario()));
        }
        return "taller/mis-talleres";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Taller taller = new Taller();
        model.addAttribute("taller", taller);
        cargarCatalogosFormulario(model);
        return "taller/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(id);
        if (!puedeGestionarTaller(taller)) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/mis-talleres";
        }
        model.addAttribute("taller", taller);
        model.addAttribute("sesiones", sesionService.listarPorTaller(id));
        cargarCatalogosFormulario(model);
        return "taller/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("taller") Taller taller, BindingResult result,
                          @RequestParam(required = false) Integer idCategoria,
                          @RequestParam(required = false) Integer idSede,
                          Model model, RedirectAttributes ra) {

        Categoria categoria = (idCategoria == null) ? null : categoriaService.getCategoria(idCategoria);
        if (categoria == null) {
            result.rejectValue("categoria", "taller.seleccione");
        }
        taller.setCategoria(categoria);

        Sede sede = (idSede == null) ? null : sedeService.obtenerPorId(idSede);
        taller.setSede(sede);

        if (result.hasErrors()) {
            if (taller.getIdTaller() != null) {
                model.addAttribute("sesiones", sesionService.listarPorTaller(taller.getIdTaller()));
            }
            cargarCatalogosFormulario(model);
            return "taller/form";
        }

        Usuario actual = usuarioActual();
        if (actual == null) {
            ra.addFlashAttribute("error", "taller.error.sininstructor");
            return "redirect:/";
        }

        if (taller.getIdTaller() != null) {
            Taller existente = tallerService.getTaller(taller.getIdTaller());
            if (!puedeGestionarTaller(existente)) {
                ra.addFlashAttribute("error", "taller.error.noexiste");
                return "redirect:/taller/mis-talleres";
            }
            taller.setInstructor(existente.getInstructor() != null ? existente.getInstructor() : actual);
        } else {
            taller.setInstructor(actual);
        }

        tallerService.save(taller);
        ra.addFlashAttribute("exito", "taller.mensaje.guardado");
        return esAdministrador() ? "redirect:/taller/catalogo" : "redirect:/taller/mis-talleres";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(id);
        if (!puedeGestionarTaller(taller)) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/mis-talleres";
        }
        try {
            tallerService.delete(id);
            ra.addFlashAttribute("exito", "taller.mensaje.eliminado");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "taller.error.conreservas");
        }
        return esAdministrador() ? "redirect:/taller/catalogo" : "redirect:/taller/mis-talleres";
    }

    // ---------- Sesiones del taller ----------

    @PostMapping("/{idTaller}/sesiones/guardar")
    public String guardarSesion(@PathVariable Integer idTaller,
                                @ModelAttribute Sesion sesion,
                                @RequestParam Integer idSede,
                                RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(idTaller);
        if (!puedeGestionarTaller(taller)) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/mis-talleres";
        }
        Sede sede = sedeService.obtenerPorId(idSede);
        if (sede == null) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/editar/" + idTaller;
        }
        sesion.setIdSesion(null);
        sesionService.guardar(sesion, taller, sede);
        ra.addFlashAttribute("exito", "taller.mensaje.guardado");
        return "redirect:/taller/editar/" + idTaller;
    }

    @PostMapping("/{idTaller}/sesiones/eliminar/{idSesion}")
    public String eliminarSesion(@PathVariable Integer idTaller,
                                 @PathVariable Integer idSesion,
                                 RedirectAttributes ra) {
        Taller taller = tallerService.getTaller(idTaller);
        if (!puedeGestionarTaller(taller)) {
            ra.addFlashAttribute("error", "taller.error.noexiste");
            return "redirect:/taller/mis-talleres";
        }
        sesionService.eliminar(idSesion);
        ra.addFlashAttribute("exito", "taller.mensaje.eliminado");
        return "redirect:/taller/editar/" + idTaller;
    }

    // ---------- Apoyo ----------

    private void cargarCatalogosFormulario(Model model) {
        model.addAttribute("categorias", categoriaService.getCategorias());
        model.addAttribute("sedes", sedeService.listarActivas());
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