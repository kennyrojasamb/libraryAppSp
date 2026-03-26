package com.example.biblioteca.controller;

import com.example.biblioteca.model.AdmUser;
import com.example.biblioteca.service.AdmUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdmUserViewController {

    private final AdmUserService admUserService;

    public AdmUserViewController(AdmUserService admUserService) {
        this.admUserService = admUserService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("admUsers",admUserService.findAll());
        return "admuser/lista";
    }

    @GetMapping("/nuovo")
    public String nuovoForm(Model model) {
        model.addAttribute("admUser", new AdmUser());
        return "admuser/form";
    }

    @PostMapping("/salva")
    public String salva(@ModelAttribute AdmUser admUser,RedirectAttributes redirectAttributes) {
        try {
            admUserService.save(admUser);
            redirectAttributes.addFlashAttribute("successMessage","Amministratore creato con successo!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin";
    }

    @GetMapping("/elimina/{id}")
    public String elimina(@PathVariable Long id,RedirectAttributes redirectAttributes) {
        try {
            admUserService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage","Amministratore eliminato con successo!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin";
    }
}