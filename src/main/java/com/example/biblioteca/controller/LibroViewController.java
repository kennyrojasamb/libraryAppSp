package com.example.biblioteca.controller;

import com.example.biblioteca.model.Libro;
import com.example.biblioteca.service.AutoreService;
import com.example.biblioteca.service.LibroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/libri")
public class LibroViewController {

    private final LibroService libroService;
    private final AutoreService autoreService;

    public LibroViewController(
            LibroService libroService,
            AutoreService autoreService) {
        this.libroService = libroService;
        this.autoreService = autoreService;
    }

    @GetMapping
    public String lista(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("libri", libroService.findByTitoloOrIsbnOrAutore(keyword));
        model.addAttribute("keyword", keyword);

        return "libri/lista";
    } 

    // modelo per cerca tutto
    // @GetMapping
    // public String lista(Model model) {
    // model.addAttribute("libri", libroService.findAll());
    // return "libri/lista";
    // }

    @GetMapping("/nuovo")
    public String nuovoForm(Model model) {
        model.addAttribute("libro", new Libro());
        model.addAttribute("autori", autoreService.findAll());
        return "libri/form";
    }

    @GetMapping("/modifica/{id}")
    public String modificaForm(@PathVariable Long id, Model model) {
        model.addAttribute("libro", libroService.findById(id));
        model.addAttribute("autori", autoreService.findAll());
        return "libri/form";
    }

    @PostMapping("/salva")
    public String salva(@ModelAttribute Libro libro, RedirectAttributes redirectAttributes) {
        try {
            libroService.save(libro);
            redirectAttributes.addFlashAttribute("successMessage", "Libro salvato con successo!");
            return "redirect:/libri";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/libri/nuovo";
        }

    }

    @GetMapping("/elimina/{id}")
    public String elimina(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        libroService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Libro eliminato con successo!");
        return "redirect:/libri";
    }
}