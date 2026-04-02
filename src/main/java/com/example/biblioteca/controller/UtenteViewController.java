package com.example.biblioteca.controller;

import com.example.biblioteca.model.Utente;
import com.example.biblioteca.service.UtenteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/utenti")
public class UtenteViewController {

    private final UtenteService utenteService;

    public UtenteViewController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("utenti", utenteService.findAll());
        return "utenti/lista";
    }

    @GetMapping("/nuovo")
    public String nuovoForm(Model model) {
        model.addAttribute("utente", new Utente());
        return "utenti/form";
    }

    @GetMapping("/modifica/{id}")
    public String modificaForm(@PathVariable Long id, Model model) {
        model.addAttribute("utente", utenteService.findById(id));
        return "utenti/form";
    }

    @PostMapping("/salva")
    public String salva(
            @ModelAttribute Utente utente,
            RedirectAttributes redirectAttributes) {
        try {
            utenteService.save(utente);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Utente salvato!");
            return "redirect:/utenti";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
            return "redirect:/utenti/nuovo";
        }
    }

    @GetMapping("/elimina/{id}")
    public String elimina(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        utenteService.delete(id);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Utente eliminato con successo!");
        return "redirect:/utenti";
    }

}