package com.example.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.biblioteca.model.Utente;

public interface UtenteRepository extends JpaRepository<Utente, Long> {

    Optional<Utente> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Utente> findByUsername(String username);

    boolean existsByUsername(String username);

    List<Utente> findByNomeContainingIgnoreCase(String nome);

    
}