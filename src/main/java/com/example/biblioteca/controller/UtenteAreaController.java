package com.example.biblioteca.controller;

import com.example.biblioteca.model.Prestito;
import com.example.biblioteca.model.Utente;
import com.example.biblioteca.service.LibroService;
import com.example.biblioteca.service.PrestitoService;
import com.example.biblioteca.service.UtenteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
public class UtenteAreaController {

        private final PrestitoService prestitoService;
        private final LibroService libroService;
        private final UtenteService utenteService;

        public UtenteAreaController(
                        PrestitoService prestitoService,
                        LibroService libroService,
                        UtenteService utenteService) {
                this.prestitoService = prestitoService;
                this.libroService = libroService;
                this.utenteService = utenteService;
        }

        // prenota un libro
        @GetMapping("/prenota/{libroId}")
        public String prenota(
                        @PathVariable Long libroId,
                        Authentication authentication,
                        RedirectAttributes redirectAttributes) {
                try {
                        // prende l'utente loggato
                        Utente utente = utenteService
                                        .findByUsername(authentication.getName());

                        // crea il prestito
                        Prestito prestito = new Prestito();
                        prestito.setLibro(
                                        libroService.findById(libroId));
                        prestito.setUtente(utente);
                        prestito.setDataFinePrevista(
                                        LocalDate.now().plusDays(30));

                        prestitoService.save(prestito);

                        redirectAttributes.addFlashAttribute(
                                        "successMessage",
                                        "Libro prenotato con successo! " +
                                                        "Hai 30 giorni per restituirlo.");
                } catch (RuntimeException e) {
                        redirectAttributes.addFlashAttribute(
                                        "errorMessage", e.getMessage());
                }
                return "redirect:/miei-prestiti";
        }

        // lista prestiti dell'utente loggato
        @GetMapping("/miei-prestiti")
        public String mieiPrestiti(
                        Authentication authentication,
                        Model model) {
                Utente utente = utenteService
                                .findByUsername(authentication.getName());
                model.addAttribute("prestiti",
                                prestitoService.findByUtente(utente.getId()));
                model.addAttribute("username",
                                authentication.getName());
                return "utenti/miei-prestiti";
        }

        @GetMapping("/miei-libri")
        public String lista(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
                model.addAttribute("libri", libroService.findByTitoloOrIsbnOrAutore(keyword));
                model.addAttribute("keyword", keyword);

                return "utenti/home-utenti";
        }
}