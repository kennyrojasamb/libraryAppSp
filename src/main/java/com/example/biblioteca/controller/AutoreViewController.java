package com.example.biblioteca.controller;


import com.example.biblioteca.model.Autore;
import com.example.biblioteca.service.AutoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/autori")
public class AutoreViewController {

    private final AutoreService autoreService;

    public AutoreViewController(AutoreService autoreService) {
        this.autoreService = autoreService;
    }

    @GetMapping
    public String lista(@RequestParam(name = "keyword", required = false) String keyword,Model model) {
        model.addAttribute("autori",autoreService.findByNomeOrAll(keyword));
        model.addAttribute("keyword", keyword);
        return "autori/lista";
    }

    @GetMapping("/nuovo")
    public String nuovoForm(Model model) {
        model.addAttribute("autore",new Autore());
        return "autori/form";
    }

    @GetMapping("/modifica/{id}")
    public String modificaForm(@PathVariable Long id, Model model) {
        model.addAttribute("autore",autoreService.findById(id));
        return "autori/form";
    }

    @PostMapping("/salva")
    public String salva(@ModelAttribute Autore autore,RedirectAttributes redirectAttributes) {
        try{
            autoreService.save(autore);
        redirectAttributes.addFlashAttribute("successMessage", "Autore salvato con successo!");
        return "redirect:/autori";
        }catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/autori/nuovo";
        }       
        
    }


    @GetMapping("/elimina/{id}")
    public String elimina(@PathVariable Long id,RedirectAttributes redirectAttributes) {
        autoreService.delete(id);
        redirectAttributes.addFlashAttribute(
            "successMessage", "Autore eliminato con successo!");
        return "redirect:/autori";
    }
}