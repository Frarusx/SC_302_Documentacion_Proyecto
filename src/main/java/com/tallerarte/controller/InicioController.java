package com.tallerarte.controller;

import com.tallerarte.service.CategoriaService;
import com.tallerarte.service.TallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class InicioController {

    private final CategoriaService categoriaService;
    private final TallerService tallerService;

    // Pagina de inicio publica y para clientes
    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("categorias", categoriaService.getCategorias());
        model.addAttribute("talleresDestacados", tallerService.getCatalogo(null).stream()
                .limit(3)
                .toList());
        return "index";
    }
}