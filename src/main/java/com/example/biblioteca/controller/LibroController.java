package com.example.biblioteca.controller;

import com.example.biblioteca.model.Libro;
import com.example.biblioteca.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/libri")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    // GET /api/libri
    @GetMapping
    public ResponseEntity<List<Libro>> findAll() {
        return ResponseEntity.ok(libroService.findAll());
    }

    // GET /api/libri/1
    @GetMapping("/{id}")
    public ResponseEntity<Libro> findById(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.findById(id));
    }

    // GET /api/libri/cerca?titolo=harry
    @GetMapping("/cerca")
    public ResponseEntity<List<Libro>> findByTitolo(@RequestParam String titolo) {
        return ResponseEntity.ok(libroService.findByTitolo(titolo));
    }

    // GET /api/libri/isbn/978-123
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<Libro> findByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(libroService.findByIsbn(isbn));
    }

    // POST /api/libri
    @PostMapping
    public ResponseEntity<Libro> save(@Valid @RequestBody Libro libro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.save(libro));
    }

    // PUT /api/libri/1
    @PutMapping("/{id}")
    public ResponseEntity<Libro> update(@PathVariable Long id,@Valid @RequestBody Libro libro) {
        return ResponseEntity.ok(libroService.update(id, libro));
    }

    // DELETE /api/libri/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        libroService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
