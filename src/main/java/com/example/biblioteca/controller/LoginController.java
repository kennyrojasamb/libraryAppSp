package com.example.biblioteca.controller;

import com.example.biblioteca.model.Utente;
import com.example.biblioteca.service.AutoreService;
import com.example.biblioteca.service.LibroService;
import com.example.biblioteca.service.UtenteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class LoginController {

    private final UtenteService utenteService;
    private final LibroService libroService;
    private final AutoreService autoreService;

    public LoginController(
            UtenteService utenteService,
            LibroService libroService,
            AutoreService autoreService) { // ← aggiungi {
        this.utenteService = utenteService;
        this.libroService = libroService;
        this.autoreService = autoreService; // ← aggiungi
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/accesso-negato")
    public String accessoNegato() {
        return "accesso-negato";
    }

    @GetMapping("/registrati")
    public String registratiForm() {
        return "registrati";
    }

    @PostMapping("/registrati")
    public String registrati(@ModelAttribute Utente utente,
            RedirectAttributes redirectAttributes) {
        try {
            utenteService.registra(utente);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registrazione completata! Ora puoi accedere.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
            return "redirect:/registrati";
        }
    }

    // catalogo pubblico visibile senza login
    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("libri", libroService.findByTitoloOrIsbnOrAutore(keyword));
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("libri", libroService.findAll().stream().limit(10).toList());
        }
        return "catalogo";
    }



    @GetMapping("/catalogoAut")
    public String AutoreCatogo(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("autori", autoreService.findByNomeOrAll(keyword));
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("autori", autoreService.findAll().stream().limit(10).toList());
        }
        return "lista-autori";
    }
    

    @GetMapping("/lista-autori")
    public String listaAutori(Model model) {
        model.addAttribute("autori", autoreService.findAll());
        return "lista-autori";
    }
}