package com.example.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.biblioteca.model.Libro;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    List<Libro> findByTitoloContainingIgnoreCase(String titolo);

    Optional<Libro> findByIsbn(String isbn);

    // Nuovi metodi di ricerca

    List<Libro> findByTitoloContainingIgnoreCaseOrIsbnContainingOrAutoreNomeContainingIgnoreCase(String titolo, String isbn, String nomeAutore);

    List<Libro> findByAutoreId(Long autoreId);

    List<Libro> findByAutoreNomeContainingIgnoreCase(String nome);

    List<Libro> findByAnnoPubblicazione(int anno);

}