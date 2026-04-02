package com.example.biblioteca.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.example.biblioteca.model.Libro;
import com.example.biblioteca.repository.LibroRepository;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    // CREATE



    public Libro save(Libro libro) {

        try {
            // save() gestisce sia INSERT che UPDATE automaticamente
            return libroRepository.save(libro);
        } catch (DataIntegrityViolationException e) {
            // Se il DB dice "Unique constraint violation", lanciamo il nostro errore
            throw new RuntimeException("L'ISBN " + libro.getIsbn() + " è già presente in archivio!");
        }

        //return libroRepository.save(libro);
    }

    // READ

    public List<Libro> findAll() {
        return libroRepository.findAll();
    }

    public Libro findById(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Libro non trovato con id: " + id));
    }

    public List<Libro> findByTitolo(String titolo) {
        return libroRepository.findByTitoloContainingIgnoreCase(titolo);
    }

    public Libro findByIsbn(String isbn) {
        return libroRepository.findByIsbn(isbn)
                .orElseThrow(() -> new RuntimeException("Libro non trovato con ISBN: " + isbn));
    }

    public List<Libro> findByAutore(Long autoreId) {
        return libroRepository.findByAutoreId(autoreId);
    }

    public List<Libro> findByTitoloOrIsbnOrAutore(String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return libroRepository.findByTitoloContainingIgnoreCaseOrIsbnContainingOrAutoreNomeContainingIgnoreCase(
                    keyword, keyword, keyword);
        }
        // Se la keyword è vuota, restituisci tutto
        return libroRepository.findAll();
    }

    // UPDATE

    public Libro update(Long id, Libro libroAggiornato) {
        Libro libro = findById(id);
        // controlla ISBN solo se è cambiato
        // if (libroAggiornato.getIsbn() != null &&
        // !libroAggiornato.getIsbn().equals(libro.getIsbn())) {
        // // ISBN diverso dal precedente
        // // controlla se il nuovo ISBN esiste già
        // if (libroRepository.findByIsbn(libroAggiornato.getIsbn()).isPresent()) {
        // throw new RuntimeException(
        // "ISBN già esistente: "
        // + libroAggiornato.getIsbn());
        // }
        // }
        libro.setTitolo(libroAggiornato.getTitolo());
        libro.setIsbn(libroAggiornato.getIsbn());
        libro.setAutore(libroAggiornato.getAutore());
        libro.setAnnoPubblicazione(libroAggiornato.getAnnoPubblicazione());
        return libroRepository.save(libro);

    }

    // DELETE

    public void delete(Long id) {
        Libro libro = findById(id);
        libroRepository.delete(libro);

    }

}
