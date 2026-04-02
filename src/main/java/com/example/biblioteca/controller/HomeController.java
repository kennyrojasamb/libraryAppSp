package com.example.biblioteca.controller;

import com.example.biblioteca.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

        private final AutoreService autoreService;
        private final LibroService libroService;
        private final UtenteService utenteService;
        private final PrestitoService prestitoService;

        public HomeController(
                        AutoreService autoreService,
                        LibroService libroService,
                        UtenteService utenteService,
                        PrestitoService prestitoService) {
                this.autoreService = autoreService;
                this.libroService = libroService;
                this.utenteService = utenteService;
                this.prestitoService = prestitoService;
        }
 
        @GetMapping("/")
        public String home(Model model, Authentication authentication) {

                // se non loggato va al catalogo pubblico
                if (authentication == null ||
                                !authentication.isAuthenticated()) {
                        return "redirect:/catalogo";
                }

                boolean isUtente = authentication.getAuthorities()
                                .stream()
                                .anyMatch(a -> a.getAuthority()
                                                .equals("ROLE_UTENTE"));

                // se è un utente registrato va al catalogo
                if (isUtente) {
                        model.addAttribute("libri", libroService.findAll());
                        model.addAttribute("username", authentication.getName());
                        model.addAttribute("prestitiAttivi", prestitoService.findAttivi().size());
                        return "utenti/home-utenti";
                }

                // se è ADMIN o USER (bibliotecario)
                // va alla dashboard gestionale
                model.addAttribute("totaleAutori", autoreService.findAll().size());
                model.addAttribute("totaleLibri", libroService.findAll().size());
                model.addAttribute("totaleUtenti", utenteService.findAll().size());
                model.addAttribute("totalePrestitiAttivi", prestitoService.findAttivi().size());
                return "index";
        }

        // e un metodo per visualizzare la home page

        @GetMapping("/hom")
        public String visualizzaHome() {
                return "forward:/home.html";

        }
}