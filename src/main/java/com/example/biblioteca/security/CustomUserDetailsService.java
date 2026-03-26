package com.example.biblioteca.security;

import com.example.biblioteca.model.AdmUser;
import com.example.biblioteca.model.Utente;
import com.example.biblioteca.repository.AdmUserRepository;
import com.example.biblioteca.repository.UtenteRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService
                implements UserDetailsService {

        private final AdmUserRepository admUserRepository;
        private final UtenteRepository utenteRepository;

        public CustomUserDetailsService(
                        AdmUserRepository admUserRepository,
                        UtenteRepository utenteRepository) {
                this.admUserRepository = admUserRepository;
                this.utenteRepository = utenteRepository;
        }

        @Override
        public UserDetails loadUserByUsername(String username)
                        throws UsernameNotFoundException {

                // cerca prima in adm_users
                // (ADMIN e bibliotecari USER)
                if (admUserRepository.existsByUsername(username)) {
                        AdmUser admUser = admUserRepository
                                        .findByUsername(username).get();
                        return User.builder()
                                        .username(admUser.getUsername())
                                        .password(admUser.getPassword())
                                        .roles(admUser.getRoles())
                                        .build();
                }

                // cerca poi in utenti
                // (utenti registrati sul web)
                Utente utente = utenteRepository
                                .findByUsername(username)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "Utente non trovato: " + username));

                return User.builder()
                                .username(utente.getUsername())
                                .password(utente.getPassword())
                                .roles("UTENTE")
                                .build();
        }
}