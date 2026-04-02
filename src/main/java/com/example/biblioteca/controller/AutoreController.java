package com.example.biblioteca.controller;

import com.example.biblioteca.model.Autore;
import com.example.biblioteca.service.AutoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/autori")
@Tag(name = "Autori", description = "Gestione degli autori")
public class AutoreController {

    private final AutoreService autoreService;

    public AutoreController(AutoreService autoreService) {
        this.autoreService = autoreService;
    }

    // operation serve solo per mappare con endpoint swagger 

    // GET /api/autori
    @GetMapping
    @Operation(summary = "Lista tutti gli autori" ,description = "fa una lista dei autore - --esempio")
    public ResponseEntity<List<Autore>> findAll() {
        return ResponseEntity.ok(autoreService.findAll());
    }

    // GET /api/autori/1
    @GetMapping("/{id}")
    @Operation(summary = "Trova autore per ID")
    public ResponseEntity<Autore> findById(@PathVariable Long id) {
        return ResponseEntity.ok(autoreService.findById(id));
    }

    // GET /api/autori/cerca?nome=dante
    @GetMapping("/cerca")
    @Operation(summary = "Cerca autore per nome")
    public ResponseEntity<List<Autore>> findByNome(@RequestParam String nome) {
        return ResponseEntity.ok(autoreService.findByNome(nome));
    }

    // POST /api/autori
    @PostMapping
    @Operation(summary = "Crea nuovo autore")
    public ResponseEntity<Autore> save(@Valid @RequestBody Autore autore) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autoreService.save(autore));
    }

    // PUT /api/autori/1
    @PutMapping("/{id}")
    @Operation(summary = "Modifica autore esistente")
    public ResponseEntity<Autore> update(@PathVariable Long id,@Valid @RequestBody Autore autore) {
        return ResponseEntity.ok(autoreService.update(id, autore));
    }

    // DELETE /api/autori/1
    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina autore")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        autoreService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
