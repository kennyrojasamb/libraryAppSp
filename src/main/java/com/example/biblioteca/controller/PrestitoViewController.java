package com.example.biblioteca.controller;

import com.example.biblioteca.model.Prestito;
import com.example.biblioteca.service.LibroService;
import com.example.biblioteca.service.PrestitoService;
import com.example.biblioteca.service.UtenteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/prestiti")
public class PrestitoViewController {

    private final PrestitoService prestitoService;
    private final LibroService libroService;
    private final UtenteService utenteService;

    public PrestitoViewController(
            PrestitoService prestitoService,
            LibroService libroService,
            UtenteService utenteService) {
        this.prestitoService = prestitoService;
        this.libroService = libroService;
        this.utenteService = utenteService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("prestiti",prestitoService.findAll());
        return "prestiti/lista";
    }

    @GetMapping("/attivo")
    public String prestitoAttivo(Model model) {
        model.addAttribute("prestiti",prestitoService.findAttivi());
        return "prestiti/lista";
    }




    @GetMapping("/nuovo")
    public String nuovoForm(Model model) {
        model.addAttribute("prestito", new Prestito());
        model.addAttribute("libri",
                libroService.findAll());
        model.addAttribute("utenti",
                utenteService.findAll());
        return "prestiti/form";
    }

    @PostMapping("/salva")
    public String salva(
            @ModelAttribute Prestito prestito,
            RedirectAttributes redirectAttributes) {
        try {
            prestitoService.save(prestito);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Prestito creato con successo!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }
        return "redirect:/prestiti";
    }

    @GetMapping("/restituisci/{id}")
    public String restituisci(@PathVariable Long id,RedirectAttributes redirectAttributes) {
        try {
            prestitoService.restituisci(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Libro restituito con successo!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }
        return "redirect:/prestiti";
    }

    @GetMapping("/elimina/{id}")
    public String elimina(@PathVariable Long id,RedirectAttributes redirectAttributes) {
        prestitoService.delete(id);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Prestito eliminato con successo!");
        return "redirect:/prestiti";
    }
}