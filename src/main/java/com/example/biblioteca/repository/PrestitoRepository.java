package com.example.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.biblioteca.model.Prestito;

public interface PrestitoRepository extends JpaRepository<Prestito, Long> {

    List<Prestito> findByUtenteId(Long utenteId);

    List<Prestito> findByLibroId(Long libroId);

    // Prestiti attivi = data_restituzione_effettiva è null
    List<Prestito> findByDataRestituzioneEffettivaNull();


    // Controlla se un libro è attualmente in prestito
    boolean existsByLibroIdAndDataRestituzioneEffettivaIsNull(Long libroId);
    
    
}